package dev.cpvpevent.gui;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import dev.cpvpevent.models.EventState;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class EventGUI implements Listener {

    private static final String GUI_TITLE = "§8[§b§lCPVP§f§lEvent§8] §7Control Panel";
    private final CPVPEventPlugin plugin;

    public EventGUI(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void openFor(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, LegacyComponentSerializer.legacySection().deserialize(GUI_TITLE));

        EventState state = plugin.getEventManager().getState();
        boolean running = state != EventState.IDLE;
        int alive = plugin.getEventManager().getAliveCount();
        int specs = plugin.getEventManager().getSpectatorCount();

        // ── Row 1: Main Controls ──────────────────────────────────────
        // Slot 10: Start Event
        inv.setItem(10, makeItem(
                running ? Material.RED_STAINED_GLASS_PANE : Material.LIME_STAINED_GLASS_PANE,
                running ? "§c§lEvent Running" : "§a§lStart Event",
                running
                        ? Arrays.asList("§7Click to §cSTOP §7the event")
                        : Arrays.asList("§7Click to §aSTART §7the event", "§7Countdown: §e" + plugin.getConfig().getInt("event.countdown-seconds") + "s")
        ));

        // Slot 13: Players
        inv.setItem(13, makeItem(Material.PLAYER_HEAD,
                "§f§lPlayers",
                Arrays.asList(
                        "§7Alive: §a" + alive,
                        "§7Spectators: §7" + specs,
                        "§7Total: §e" + (alive + specs)
                )
        ));

        // Slot 16: Status
        inv.setItem(16, makeItem(
                state == EventState.RUNNING ? Material.GREEN_WOOL :
                        state == EventState.COUNTDOWN ? Material.YELLOW_WOOL : Material.RED_WOOL,
                "§f§lEvent Status",
                Arrays.asList("§7State: §e" + state.name())
        ));

        // ── Row 2: Tools ─────────────────────────────────────────────
        // Slot 28: Rekit All
        inv.setItem(28, makeItem(Material.CHEST,
                "§b§lRekit All",
                Arrays.asList("§7Give the Crystal PvP kit", "§7to all active players.")
        ));

        // Slot 30: Auto-Assign Teams
        inv.setItem(30, makeItem(Material.WHITE_BANNER,
                "§e§lAuto Assign Teams",
                Arrays.asList("§7Randomly assigns all players", "§7to teams.")
        ));

        // Slot 32: Reset Teams
        inv.setItem(32, makeItem(Material.BARRIER,
                "§c§lReset Teams",
                Arrays.asList("§7Clears all team assignments.")
        ));

        // Slot 34: Teleport All to Arena
        inv.setItem(34, makeItem(Material.ENDER_PEARL,
                "§d§lTeleport All to Arena",
                Arrays.asList("§7Teleports all event players", "§7to the arena spawn(s).")
        ));

        // ── Row 3: Info ───────────────────────────────────────────────
        // Slot 46: Arena Status
        boolean hasArena = plugin.getArenaManager().hasArenas();
        inv.setItem(46, makeItem(
                hasArena ? Material.DIAMOND_SWORD : Material.WOODEN_SWORD,
                "§f§lArena",
                Arrays.asList(
                        hasArena ? "§aArena set (" + plugin.getArenaManager().getArenaSpawnCount() + " spawns)" : "§cNo arena set",
                        "§7Use §e/event setarena <id> §7in-game"
                )
        ));

        // Slot 48: Kit Room Status
        boolean hasKit = plugin.getArenaManager().hasKitRoom();
        inv.setItem(48, makeItem(
                hasKit ? Material.CHEST : Material.BARRIER,
                "§f§lKit Room",
                Arrays.asList(
                        hasKit ? "§aKit room set" : "§cNo kit room set",
                        "§7Use §e/event setkitroom §7in-game"
                )
        ));

        // Slot 49: Close
        inv.setItem(49, makeItem(Material.DARK_OAK_DOOR,
                "§c§lClose",
                Arrays.asList("§7Close this menu.")
        ));

        // Fill borders with glass
        ItemStack filler = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 9; i++) if (inv.getItem(i) == null) inv.setItem(i, filler);
        for (int i = 45; i < 54; i++) if (inv.getItem(i) == null) inv.setItem(i, filler);

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getView().title().equals(LegacyComponentSerializer.legacySection().deserialize(GUI_TITLE)) == false) {
            // Check by title string
            String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title());
            if (!title.equals(GUI_TITLE)) return;
        }

        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;

        String itemName = LegacyComponentSerializer.legacySection()
                .serialize(event.getCurrentItem().getItemMeta().displayName());

        switch (event.getSlot()) {
            case 10 -> { // Start/Stop
                if (plugin.getEventManager().getState() == EventState.IDLE) {
                    plugin.getEventManager().startEvent(player);
                } else {
                    plugin.getEventManager().stopEvent(player);
                }
                openFor(player); // refresh
            }
            case 28 -> { // Rekit All
                plugin.getEventManager().getEventPlayers().forEach((uuid, ep) -> {
                    if (!ep.isSpectator()) {
                        Player p = Bukkit.getPlayer(uuid);
                        if (p != null) plugin.getKitManager().giveKit(p);
                    }
                });
                player.sendMessage(plugin.getMessageUtil().formatMessage("kit-given"));
            }
            case 30 -> { // Auto Assign Teams
                plugin.getTeamManager().autoAssignTeams(plugin.getEventManager().getEventPlayers().values());
                player.sendMessage(plugin.getMessageUtil().formatMessage("teams-reset"));
                openFor(player);
            }
            case 32 -> { // Reset Teams
                plugin.getTeamManager().clearTeams();
                player.sendMessage(plugin.getMessageUtil().formatMessage("teams-reset"));
                openFor(player);
            }
            case 34 -> { // Teleport All
                List<org.bukkit.Location> spawns = plugin.getArenaManager().getAllArenaSpawns();
                if (spawns.isEmpty()) {
                    player.sendMessage(plugin.getMessageUtil().formatMessage("no-arena"));
                    return;
                }
                int[] idx = {0};
                plugin.getEventManager().getEventPlayers().forEach((uuid, ep) -> {
                    if (!ep.isSpectator()) {
                        Player p = Bukkit.getPlayer(uuid);
                        if (p != null) {
                            p.teleport(spawns.get(idx[0]++ % spawns.size()));
                            p.setNoDamageTicks(60);
                        }
                    }
                });
                player.sendMessage(plugin.getMessageUtil().format("§aAll players teleported to arena!"));
            }
            case 49 -> player.closeInventory();
        }
    }

    private ItemStack makeItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(name));
        if (lore != null) {
            meta.lore(lore.stream()
                    .map(l -> LegacyComponentSerializer.legacySection().deserialize(l))
                    .toList());
        }
        item.setItemMeta(meta);
        return item;
    }
}
