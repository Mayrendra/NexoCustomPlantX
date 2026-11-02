package com.rendra.nexocustomplantx.gui;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.api.CropData;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Botanist Encyclopedia GUI (Modern alternative to Guide Books).
 * Provides clear interactive visual instructions for foraging, farming, cooking, and gem fusion.
 * 
 * @author Rendra
 */
public class GuideGui {

    private final NexoCustomPlantX plugin;

    public GuideGui(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        String title = TextUtil.colorize(plugin.getConfig().getString("guide-gui.title", "&8» &3Botanist Encyclopedia"));
        Inventory inv = Bukkit.createInventory(null, 54, title);

        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 9; i++) inv.setItem(i, border);
        for (int i = 45; i < 54; i++) inv.setItem(i, border);
        inv.setItem(9, border); inv.setItem(17, border);
        inv.setItem(18, border); inv.setItem(26, border);
        inv.setItem(27, border); inv.setItem(35, border);
        inv.setItem(36, border); inv.setItem(44, border);

        // Core Rules Banner Book
        inv.setItem(4, createItem(Material.BOOK, "&e&lBotanical Laws &amp; Mechanics", List.of(
            "&7Crucial rules from the ancient botanists:",
            "",
            "&f• &eOnly 1 active food buff at a time! &7(Eating a new dish replaces the old).",
            "&f• &cBuffs vanish in Duels &amp; PvP! &7(Ensures fair combat).",
            "&f• &dAll crops fuse into Gems! &7(Altar transforms crops + gems into relics)."
        )));

        int[] cropSlots = {20, 21, 22, 29, 30, 31};
        int index = 0;
        for (CropData crop : plugin.getBotanyManager().getAllCrops()) {
            if (index >= cropSlots.length) break;

            List<String> lore = new ArrayList<>();
            lore.add("&7─────────────────────────────");
            lore.add("&fSeed Origin: &e" + crop.getSeedSourceDescription());
            lore.add("&fNative Realm: &b" + crop.getNativeWorld());
            lore.add("&fCooked Dish: " + crop.getBuffType().getColorCode() + crop.getDishDisplayName());
            lore.add("&fBuff Effect: &a" + crop.getDishBuffDescription());
            lore.add("&fGem Affinity: &d" + crop.getBuffType().name() + " Gem");
            lore.add("&7─────────────────────────────");
            lore.add("&e► Click to preview Seed &amp; Dish items");

            inv.setItem(cropSlots[index], createItem(crop.getFallbackSeedMaterial(), crop.getDisplayName(), lore));
            index++;
        }

        // Back Button
        inv.setItem(49, createItem(Material.ARROW, "&c« Back to Main Menu", List.of("&7Return to Botany Sanctuary Hub.")));

        player.openInventory(inv);
    }

    public void handleClick(Player player, int slot) {
        if (slot == 49) {
            plugin.getGuiManager().getHubGui().open(player);
        }
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(TextUtil.colorize(name));
            if (lore != null) {
                List<String> colored = new ArrayList<>();
                for (String line : lore) {
                    colored.add(TextUtil.colorize(line));
                }
                meta.setLore(colored);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}
