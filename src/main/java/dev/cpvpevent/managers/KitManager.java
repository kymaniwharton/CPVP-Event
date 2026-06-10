package dev.cpvpevent.managers;

import dev.cpvpevent.CPVPEventPlugin;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class KitManager {

    private final CPVPEventPlugin plugin;

    public KitManager(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Give the player their Crystal PvP kit.
     * If a kit room is configured, teleport them there to pick up items.
     * Otherwise give the default hardcoded CPVP kit.
     */
    public void giveKit(Player player) {
        player.getInventory().clear();
        giveDefaultCPVPKit(player);
        player.updateInventory();
    }

    /**
     * Crystal PvP Kit — exactly as shown in screenshots:
     *
     * ARMOR:
     *   Helmet:     Prot IV, Respiration III, Aqua Affinity, Unbreaking III, Mending
     *   Chestplate: Prot IV, Unbreaking III, Mending
     *   Leggings:   Blast Protection IV, Unbreaking III, Mending
     *   Boots:      Prot IV, Feather Falling IV, Unbreaking III, Mending
     *
     * HOTBAR (slots 0–8):
     *   0: Netherite Sword  — Sharp V, Knockback I, Unbreaking III
     *   1: Netherite Pickaxe — Efficiency V, Unbreaking III
     *   2: End Crystals x16
     *   3: End Crystals x16
     *   4: End Crystals x16
     *   5: Totem of Undying
     *   6: Totem of Undying
     *   7: Totem of Undying
     *   8: Ender Pearls x16
     *
     * INVENTORY (slots 9–35):
     *   9–11:  End Crystals x16 (more stacks)
     *   12–17: Totems (replacing axe/crossbow/shield/windcharge slots)
     *   18–20: Obsidian x64
     *   21–23: Obsidian x64
     *   24–26: Golden Apples x64
     *   27:    Flint and Steel
     *   28–35: Totems (filling remaining space)
     */
    private void giveDefaultCPVPKit(Player player) {

        // ── Armor ────────────────────────────────────────────────────────────
        player.getInventory().setHelmet(enchant(new ItemStack(Material.NETHERITE_HELMET),
                Enchantment.PROTECTION, 4,
                Enchantment.RESPIRATION, 3,
                Enchantment.AQUA_AFFINITY, 1,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1));

        player.getInventory().setChestplate(enchant(new ItemStack(Material.NETHERITE_CHESTPLATE),
                Enchantment.PROTECTION, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1));

        player.getInventory().setLeggings(enchant(new ItemStack(Material.NETHERITE_LEGGINGS),
                Enchantment.BLAST_PROTECTION, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1));

        player.getInventory().setBoots(enchant(new ItemStack(Material.NETHERITE_BOOTS),
                Enchantment.PROTECTION, 4,
                Enchantment.FEATHER_FALLING, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1));

        // ── Hotbar ───────────────────────────────────────────────────────────
        // Slot 0: Sword — Sharp V, KB I, Unbreaking III (NO mending, not in screenshot)
        player.getInventory().setItem(0, enchant(new ItemStack(Material.NETHERITE_SWORD),
                Enchantment.SHARPNESS, 5,
                Enchantment.KNOCKBACK, 1,
                Enchantment.UNBREAKING, 3));

        // Slot 1: Pickaxe — Efficiency V, Unbreaking III
        player.getInventory().setItem(1, enchant(new ItemStack(Material.NETHERITE_PICKAXE),
                Enchantment.EFFICIENCY, 5,
                Enchantment.UNBREAKING, 3));

        // Slots 2–4: End Crystals
        player.getInventory().setItem(2, new ItemStack(Material.END_CRYSTAL, 16));
        player.getInventory().setItem(3, new ItemStack(Material.END_CRYSTAL, 16));
        player.getInventory().setItem(4, new ItemStack(Material.END_CRYSTAL, 16));

        // Slots 5–7: Totems (replacing axe/crossbow/shield/windcharge)
        player.getInventory().setItem(5, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(6, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(7, new ItemStack(Material.TOTEM_OF_UNDYING, 1));

        // Slot 8: Ender Pearls
        player.getInventory().setItem(8, new ItemStack(Material.ENDER_PEARL, 16));

        // ── Inventory rows ───────────────────────────────────────────────────
        // Row 1 (slots 9–17): more crystals + totems
        player.getInventory().setItem(9,  new ItemStack(Material.END_CRYSTAL, 16));
        player.getInventory().setItem(10, new ItemStack(Material.END_CRYSTAL, 16));
        player.getInventory().setItem(11, new ItemStack(Material.END_CRYSTAL, 16));
        player.getInventory().setItem(12, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(13, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(14, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(15, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(16, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(17, new ItemStack(Material.TOTEM_OF_UNDYING, 1));

        // Row 2 (slots 18–26): obsidian + gapples
        player.getInventory().setItem(18, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(19, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(20, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(21, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(22, new ItemStack(Material.GOLDEN_APPLE, 64));
        player.getInventory().setItem(23, new ItemStack(Material.GOLDEN_APPLE, 64));
        player.getInventory().setItem(24, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(25, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(26, new ItemStack(Material.TOTEM_OF_UNDYING, 1));

        // Row 3 (slots 27–35): flint & steel + more totems
        player.getInventory().setItem(27, new ItemStack(Material.FLINT_AND_STEEL, 1));
        player.getInventory().setItem(28, new ItemStack(Material.ENDER_PEARL, 16));
        player.getInventory().setItem(29, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(30, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(31, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(32, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(33, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(34, new ItemStack(Material.TOTEM_OF_UNDYING, 1));
        player.getInventory().setItem(35, new ItemStack(Material.TOTEM_OF_UNDYING, 1));

        // ── Offhand: Totem ───────────────────────────────────────────────────
        player.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING, 1));

        // ── Effects ──────────────────────────────────────────────────────────
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, Integer.MAX_VALUE, 0, false, false));

        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setSaturation(20f);
    }

    private ItemStack enchant(ItemStack item, Object... enchantLevelPairs) {
        ItemMeta meta = item.getItemMeta();
        for (int i = 0; i + 1 < enchantLevelPairs.length; i += 2) {
            Enchantment ench = (Enchantment) enchantLevelPairs[i];
            int level = (int) enchantLevelPairs[i + 1];
            meta.addEnchant(ench, level, true);
        }
        item.setItemMeta(meta);
        return item;
    }

    public boolean canRekit(Player player) {
        long cooldownMs = plugin.getConfig().getLong("event.rekit-cooldown-seconds", 30) * 1000L;
        // Cooldown is checked in EventManager
        return true;
    }
}
