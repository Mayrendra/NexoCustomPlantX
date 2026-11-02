package com.rendra.nexocustomplantx.gui;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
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
 * Main Interactive Navigation Hub for NexoCustomPlantX.
 * 
 * @author Rendra
 */
public class BotanyHubGui {

    private final NexoCustomPlantX plugin;

    public BotanyHubGui(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = TextUtil.colorize(plugin.getConfig().getString("hub-gui.title", "&8» &2Botanical Sanctuary Hub"));
        int size = plugin.getConfig().getInt("hub-gui.size", 36);
        Inventory inv = Bukkit.createInventory(null, size, title);

        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < size; i++) {
            inv.setItem(i, filler);
        }

        // 1. Worlds Selector
        inv.setItem(11, createItem(Material.GRASS_BLOCK, "&a&lBotanical Realms &7(5 Worlds)", List.of(
            "&7Explore the 5 distinct natural worlds",
            "&7filled with vanilla trees, flora, and",
            "&7exclusive native custom crops.",
            "",
            "&e► Click to Open Realms Menu"
        )));

        // 2. Interactive Guide
        inv.setItem(13, createItem(Material.ENCHANTED_BOOK, "&b&lBotanist Encyclopedia &7(Interactive Guide)", List.of(
            "&7Discover seed sources, growth stages,",
            "&7cooking dishes, and 5-minute buffs.",
            "",
            "&e► Click to Open Guide"
        )));

        // 3. Gem Fusion
        inv.setItem(15, createItem(Material.EMERALD, "&d&lGem Fusion Altar", List.of(
            "&7Combine harvested botanical crops with gems",
            "&7to synthesize powerful permanent artifacts.",
            "",
            "&e► Click to Open Fusion Altar"
        )));

        player.openInventory(inv);
    }

    public void handleClick(Player player, int slot) {
        if (slot == 11) {
            plugin.getGuiManager().getWorldsGui().open(player);
        } else if (slot == 13) {
            plugin.getGuiManager().getGuideGui().open(player, 1);
        } else if (slot == 15) {
            plugin.getGuiManager().getGemFusionGui().open(player);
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
