package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/**
 * During an active event, overrides block drops so the terrain (deepslate layer
 * down to bedrock) gives Crystal PvP–relevant loot instead of normal blocks.
 *
 * Drop table (configurable in config.yml under block-drops):
 *
 *   Deepslate variants  → End Crystal, Obsidian
 *   Stone / Cobblestone → Obsidian
 *   Dirt / Grass        → Golden Apple
 *   Gravel              → Ender Pearl
 *   Bedrock             → nothing (indestructible in survival anyway)
 */
public class BlockDropManager implements Listener {

    private final CPVPEventPlugin plugin;

    // Tag → list of (material, weight) pairs for weighted random drops
    private final Map<Set<Material>, List<WeightedDrop>> dropTable = new LinkedHashMap<>();

    public BlockDropManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
        Bukkit_register();
        buildDropTable();
    }

    private void Bukkit_register() {
        org.bukkit.Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private void buildDropTable() {
        // Deepslate layer → crystal / obsidian loot
        Set<Material> deepslate = new HashSet<>(Arrays.asList(
                Material.DEEPSLATE,
                Material.COBBLED_DEEPSLATE,
                Material.DEEPSLATE_BRICKS,
                Material.CRACKED_DEEPSLATE_BRICKS,
                Material.DEEPSLATE_TILES,
                Material.CRACKED_DEEPSLATE_TILES,
                Material.CHISELED_DEEPSLATE,
                Material.POLISHED_DEEPSLATE,
                Material.DEEPSLATE_COAL_ORE,
                Material.DEEPSLATE_IRON_ORE,
                Material.DEEPSLATE_COPPER_ORE,
                Material.DEEPSLATE_GOLD_ORE,
                Material.DEEPSLATE_DIAMOND_ORE,
                Material.DEEPSLATE_EMERALD_ORE,
                Material.DEEPSLATE_LAPIS_ORE,
                Material.DEEPSLATE_REDSTONE_ORE
        ));
        dropTable.put(deepslate, Arrays.asList(
                new WeightedDrop(new ItemStack(Material.END_CRYSTAL, 1), 40),
                new WeightedDrop(new ItemStack(Material.OBSIDIAN, 4), 35),
                new WeightedDrop(new ItemStack(Material.OBSIDIAN, 8), 15),
                new WeightedDrop(new ItemStack(Material.GOLDEN_APPLE, 1), 8),
                new WeightedDrop(new ItemStack(Material.TOTEM_OF_UNDYING, 1), 2)
        ));

        // Stone layer → obsidian
        Set<Material> stone = new HashSet<>(Arrays.asList(
                Material.STONE,
                Material.COBBLESTONE,
                Material.SMOOTH_STONE,
                Material.STONE_BRICKS,
                Material.MOSSY_STONE_BRICKS,
                Material.CRACKED_STONE_BRICKS,
                Material.CHISELED_STONE_BRICKS,
                Material.ANDESITE,
                Material.DIORITE,
                Material.GRANITE,
                Material.POLISHED_ANDESITE,
                Material.POLISHED_DIORITE,
                Material.POLISHED_GRANITE,
                Material.COAL_ORE,
                Material.IRON_ORE,
                Material.COPPER_ORE,
                Material.GOLD_ORE,
                Material.DIAMOND_ORE,
                Material.EMERALD_ORE,
                Material.LAPIS_ORE,
                Material.REDSTONE_ORE
        ));
        dropTable.put(stone, Arrays.asList(
                new WeightedDrop(new ItemStack(Material.OBSIDIAN, 2), 50),
                new WeightedDrop(new ItemStack(Material.OBSIDIAN, 4), 30),
                new WeightedDrop(new ItemStack(Material.END_CRYSTAL, 1), 15),
                new WeightedDrop(new ItemStack(Material.GOLDEN_APPLE, 1), 5)
        ));

        // Dirt / grass → golden apple
        Set<Material> dirt = new HashSet<>(Arrays.asList(
                Material.DIRT,
                Material.GRASS_BLOCK,
                Material.PODZOL,
                Material.COARSE_DIRT,
                Material.ROOTED_DIRT,
                Material.MUD,
                Material.GRAVEL
        ));
        dropTable.put(dirt, Arrays.asList(
                new WeightedDrop(new ItemStack(Material.GOLDEN_APPLE, 1), 60),
                new WeightedDrop(new ItemStack(Material.ENDER_PEARL, 2), 30),
                new WeightedDrop(new ItemStack(Material.GOLDEN_APPLE, 2), 10)
        ));

        // Sand variants → ender pearls
        Set<Material> sand = new HashSet<>(Arrays.asList(
                Material.SAND,
                Material.RED_SAND,
                Material.SANDSTONE,
                Material.RED_SANDSTONE
        ));
        dropTable.put(sand, Arrays.asList(
                new WeightedDrop(new ItemStack(Material.ENDER_PEARL, 2), 60),
                new WeightedDrop(new ItemStack(Material.ENDER_PEARL, 4), 30),
                new WeightedDrop(new ItemStack(Material.GOLDEN_APPLE, 1), 10)
        ));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getEventManager().isEventRunning()) return;
        // Only override drops if player is an active (non-spectator) event participant
        var ep = plugin.getEventManager().getEventPlayers().get(event.getPlayer().getUniqueId());
        if (ep == null || ep.isSpectator()) return;

        Block block = event.getBlock();
        Material mat = block.getType();

        for (Map.Entry<Set<Material>, List<WeightedDrop>> entry : dropTable.entrySet()) {
            if (entry.getKey().contains(mat)) {
                event.setDropItems(false); // suppress normal drops
                // Roll weighted random drop
                ItemStack drop = rollDrop(entry.getValue());
                if (drop != null) {
                    block.getWorld().dropItemNaturally(block.getLocation(), drop);
                }
                return;
            }
        }
    }

    private ItemStack rollDrop(List<WeightedDrop> drops) {
        int totalWeight = drops.stream().mapToInt(d -> d.weight).sum();
        int roll = new Random().nextInt(totalWeight);
        int cumulative = 0;
        for (WeightedDrop drop : drops) {
            cumulative += drop.weight;
            if (roll < cumulative) return drop.item.clone();
        }
        return null;
    }

    private static class WeightedDrop {
        final ItemStack item;
        final int weight;
        WeightedDrop(ItemStack item, int weight) {
            this.item = item;
            this.weight = weight;
        }
    }
}
