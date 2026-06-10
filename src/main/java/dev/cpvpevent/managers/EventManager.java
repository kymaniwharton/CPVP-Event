package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import dev.cpvpevent.models.EventState;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class EventManager {

    private final CPVPEventPlugin plugin;
    private EventState state = EventState.IDLE;
    private final Map<UUID, EventPlayer> eventPlayers = new HashMap<>();
    private CommandSender host;
    private BukkitTask countdownTask;
    private int countdownSeconds;
    private int spawnIndex = 0;

    public EventManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    // ─── Start / Stop ────────────────────────────────────────────────────────

    public boolean startEvent(CommandSender host) {
        if (state != EventState.IDLE) return false;

        ArenaManager arena = plugin.getArenaManager();
        if (!arena.hasArenas()) {
            host.sendMessage(plugin.getMessageUtil().formatMessage("no-arena"));
            return false;
        }

        this.host = host;
        state = EventState.COUNTDOWN;
        countdownSeconds = plugin.getConfig().getInt("event.countdown-seconds", 10);

        // Setup scoreboard
        plugin.getScoreboardManager().setupScoreboard();

        // Announce to server
        if (plugin.getConfig().getBoolean("event.announce-in-chat", true)) {
            plugin.getMessageUtil().broadcast("event-started");
        }

        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (countdownSeconds <= 0) {
                countdownTask.cancel();
                beginEvent();
                return;
            }
            String msg = plugin.getConfig().getString("messages.event-countdown", "&eEvent starting in &b{time} &eseconds...")
                    .replace("{time}", String.valueOf(countdownSeconds));
            // Broadcast countdown
            for (EventPlayer ep : eventPlayers.values()) {
                Player p = Bukkit.getPlayer(ep.getUuid());
                if (p != null) {
                    plugin.getMessageUtil().sendActionBar(p, msg);
                    if (countdownSeconds <= 5) {
                        plugin.getMessageUtil().sendTitle(p, "&e" + countdownSeconds, "&7Event starts...", 5, 15, 5);
                    }
                }
            }
            countdownSeconds--;
        }, 0L, 20L);

        return true;
    }

    private void beginEvent() {
        state = EventState.RUNNING;
        spawnIndex = 0;

        List<Location> spawns = plugin.getArenaManager().getAllArenaSpawns();

        // Determine event world from first spawn
        org.bukkit.World eventWorld = spawns.isEmpty() ? null : spawns.get(0).getWorld();

        for (EventPlayer ep : eventPlayers.values()) {
            Player p = Bukkit.getPlayer(ep.getUuid());
            if (p == null) continue;

            // Teleport to arena spawn
            Location spawn = spawns.get(spawnIndex % spawns.size());
            spawnIndex++;
            p.teleport(spawn);

            // Give kit
            plugin.getKitManager().giveKit(p);

            // Set gamemode
            p.setGameMode(GameMode.SURVIVAL);

            // Set invincible briefly
            p.setNoDamageTicks(60);

            plugin.getMessageUtil().sendTitle(p, "&b&lEVENT", "&fFight!", 5, 30, 10);
        }

        // Start world border shrink
        if (eventWorld != null) {
            plugin.getWorldBorderManager().startBorder(eventWorld);
        }

        // Start scoreboard updates
        plugin.getScoreboardManager().startUpdating(plugin);
    }

    public void stopEvent(CommandSender sender) {
        if (state == EventState.IDLE) {
            if (sender != null) sender.sendMessage(plugin.getMessageUtil().formatMessage("no-event-running"));
            return;
        }

        if (countdownTask != null) countdownTask.cancel();

        state = EventState.ENDED;

        // Restore all players
        for (EventPlayer ep : new ArrayList<>(eventPlayers.values())) {
            Player p = Bukkit.getPlayer(ep.getUuid());
            if (p != null) {
                removePlayerFromEvent(p, ep, false);
            }
        }

        eventPlayers.clear();
        plugin.getTeamManager().clearTeams();
        plugin.getScoreboardManager().destroy();

        // Reset world border
        org.bukkit.World borderWorld = plugin.getWorldBorderManager().getEventWorld();
        if (borderWorld != null) plugin.getWorldBorderManager().resetBorder(borderWorld);

        state = EventState.IDLE;

        if (plugin.getConfig().getBoolean("event.announce-in-chat", true)) {
            plugin.getMessageUtil().broadcast("event-stopped");
        }
    }

    // ─── Join / Leave ────────────────────────────────────────────────────────

    public boolean joinEvent(Player player) {
        if (state == EventState.IDLE) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("no-event-running"));
            return false;
        }
        if (eventPlayers.containsKey(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("already-joined"));
            return false;
        }

        EventPlayer ep = new EventPlayer(player);

        if (plugin.getConfig().getBoolean("event.restore-inventory-on-leave", true)) {
            ep.saveInventory(player);
        }

        eventPlayers.put(player.getUniqueId(), ep);

        // If event is running, teleport and kit immediately
        if (state == EventState.RUNNING) {
            List<Location> spawns = plugin.getArenaManager().getAllArenaSpawns();
            if (!spawns.isEmpty()) {
                player.teleport(spawns.get(spawnIndex % spawns.size()));
                spawnIndex++;
            }
            plugin.getKitManager().giveKit(player);
            player.setNoDamageTicks(60);
        }

        plugin.getScoreboardManager().showToPlayer(player);
        player.sendMessage(plugin.getMessageUtil().formatMessage("joined-event"));
        return true;
    }

    public boolean leaveEvent(Player player) {
        EventPlayer ep = eventPlayers.get(player.getUniqueId());
        if (ep == null) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("not-in-event"));
            return false;
        }
        removePlayerFromEvent(player, ep, true);
        eventPlayers.remove(player.getUniqueId());
        plugin.getTeamManager().removePlayerFromTeams(player);
        return true;
    }

    private void removePlayerFromEvent(Player player, EventPlayer ep, boolean sendMessage) {
        // Restore inventory
        if (plugin.getConfig().getBoolean("event.restore-inventory-on-leave", true)) {
            ep.restoreInventory(player);
        } else {
            player.getInventory().clear();
        }

        // Remove potion effects
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        // Restore gamemode
        player.setGameMode(GameMode.SURVIVAL);

        // Teleport to lobby if set
        Location lobby = plugin.getArenaManager().getLobbyLocation();
        if (lobby != null) player.teleport(lobby);

        // Remove scoreboard
        plugin.getScoreboardManager().removeFromPlayer(player);

        if (sendMessage) player.sendMessage(plugin.getMessageUtil().formatMessage("left-event"));
    }

    // ─── Spectate ────────────────────────────────────────────────────────────

    public boolean spectateEvent(Player player) {
        if (state == EventState.IDLE) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("no-event-running"));
            return false;
        }
        if (!plugin.getConfig().getBoolean("event.allow-spectators", true)) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("no-permission"));
            return false;
        }

        // If already in event as participant, convert to spectator
        EventPlayer ep = eventPlayers.get(player.getUniqueId());
        if (ep == null) {
            ep = new EventPlayer(player);
            ep.saveInventory(player);
            eventPlayers.put(player.getUniqueId(), ep);
        }
        ep.setSpectator(true);
        player.setGameMode(GameMode.SPECTATOR);
        plugin.getScoreboardManager().showToPlayer(player);
        player.sendMessage(plugin.getMessageUtil().formatMessage("spectate-joined"));
        return true;
    }

    public boolean leaveSpectate(Player player) {
        EventPlayer ep = eventPlayers.get(player.getUniqueId());
        if (ep == null || !ep.isSpectator()) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("not-in-event"));
            return false;
        }
        ep.restoreInventory(player);
        player.setGameMode(GameMode.SURVIVAL);
        eventPlayers.remove(player.getUniqueId());
        plugin.getScoreboardManager().removeFromPlayer(player);
        Location lobby = plugin.getArenaManager().getLobbyLocation();
        if (lobby != null) player.teleport(lobby);
        player.sendMessage(plugin.getMessageUtil().formatMessage("spectate-left"));
        return true;
    }

    // ─── Rekit ───────────────────────────────────────────────────────────────

    public boolean rekit(Player player) {
        if (state != EventState.RUNNING) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("no-event-running"));
            return false;
        }

        EventPlayer ep = eventPlayers.get(player.getUniqueId());
        if (ep == null || ep.isSpectator()) {
            player.sendMessage(plugin.getMessageUtil().formatMessage("not-in-event"));
            return false;
        }

        long cooldownMs = plugin.getConfig().getLong("event.rekit-cooldown-seconds", 30) * 1000L;
        long now = System.currentTimeMillis();
        long diff = now - ep.getLastRekitTime();

        if (ep.getLastRekitTime() > 0 && diff < cooldownMs) {
            long remaining = (cooldownMs - diff) / 1000;
            player.sendMessage(plugin.getMessageUtil().formatMessage("rekit-cooldown",
                    "{time}", String.valueOf(remaining)));
            return false;
        }

        ep.setLastRekitTime(now);
        plugin.getKitManager().giveKit(player);
        player.sendMessage(plugin.getMessageUtil().formatMessage("rekitted"));
        return true;
    }

    // ─── Kill Handling ───────────────────────────────────────────────────────

    public void handleKill(Player killer, Player victim) {
        EventPlayer killerEp = eventPlayers.get(killer.getUniqueId());
        EventPlayer victimEp = eventPlayers.get(victim.getUniqueId());

        if (killerEp != null && !killerEp.isSpectator()) {
            killerEp.addKill();
        }

        // Announce kill
        if (plugin.getConfig().getBoolean("event.announce-kills", true)) {
            plugin.getMessageUtil().broadcast("player-killed",
                    "{killer}", killer.getName(),
                    "{victim}", victim.getName());
        }

        // Convert victim to spectator
        if (victimEp != null) {
            victimEp.setSpectator(true);
            victim.setGameMode(GameMode.SPECTATOR);

            long alive = eventPlayers.values().stream().filter(ep -> !ep.isSpectator()).count();
            plugin.getMessageUtil().broadcast("player-eliminated",
                    "{player}", victim.getName(),
                    "{alive}", String.valueOf(alive));

            // Check for winner
            checkWinCondition();
        }

        plugin.getScoreboardManager().update();
    }

    private void checkWinCondition() {
        List<EventPlayer> alive = eventPlayers.values().stream()
                .filter(ep -> !ep.isSpectator())
                .toList();

        if (alive.size() <= 1) {
            if (alive.size() == 1) {
                EventPlayer winner = alive.get(0);
                plugin.getMessageUtil().broadcast("winner",
                        "{player}", winner.getName(),
                        "{kills}", String.valueOf(winner.getKills()));

                Player winnerPlayer = Bukkit.getPlayer(winner.getUuid());
                if (winnerPlayer != null) {
                    plugin.getMessageUtil().sendTitle(winnerPlayer,
                            "&6&lVICTORY!", "&eYou won the event!", 10, 60, 20);
                }
            }
            // Delay stop by 5 seconds
            Bukkit.getScheduler().runTaskLater(plugin, () -> stopEvent(null), 100L);
        }
    }

    // ─── Getters ─────────────────────────────────────────────────────────────

    public boolean isEventRunning() {
        return state != EventState.IDLE;
    }

    public EventState getState() { return state; }

    public Map<UUID, EventPlayer> getEventPlayers() { return eventPlayers; }

    public int getAliveCount() {
        return (int) eventPlayers.values().stream().filter(ep -> !ep.isSpectator()).count();
    }

    public int getSpectatorCount() {
        return (int) eventPlayers.values().stream().filter(EventPlayer::isSpectator).count();
    }

    public CommandSender getHost() { return host; }
}
