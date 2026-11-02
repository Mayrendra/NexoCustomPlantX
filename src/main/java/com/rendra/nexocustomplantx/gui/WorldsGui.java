package com.rendra.nexocustomplantx.gui;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.util.TextUtil;
import com.rendra.nexocustomplantx.world.BotanyWorldType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive 5 Botanical Realms selector GUI.
 * 
 * @author Rendra
 */
public class WorldsGui {

    private final NexoCustomPlantX plugin;

    public WorldsGui(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = TextUtil.colorize(plugin.getConfig().getString("worlds-gui.title", "&8» &2Select Botanical Realm"));
        int size = plugin.getConfig().getInt("worlds-gui.size", 45);
        Inventory inv = Bukkit.createInventory(null, size, title);

        ItemStack filler = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < size; i++) {
            inv.setItem(i, filler);
        }

        // 1. Plains
        inv.setItem(11, createItem(Material.WHEAT, "&6&lGolden Plains Realm", List.of(
            "&7Endless lush meadows with oak and birch trees.",
            "",
            "&fNative Crop: &6Golden Wheat",
            "&fSeed Source: &ePlains Grass",
            "&fCooked Dish: &6Golden Bread &7(Haste II - 5m)",
            "",
            "&a► Left-Click to Teleport"
        )));

        // 2. Desert
        inv.setItem(13, createItem(Material.SWEET_BERRIES, "&e&lSun Oasis Desert", List.of(
            "&7Arid sand dunes surrounded by oasis palm flora.",
            "",
            "&fNative Crop: &eSunberry",
            "&fSeed Source: &eDesert Dead Bushes",
            "&fCooked Dish: &eSunberry Pie &7(Regen II - 5m)",
            "",
            "&a► Left-Click to Teleport"
        )));

        // 3. Lush
        inv.setItem(15, createItem(Material.MELON_SLICE, "&a&lVerdant Glow Caverns", List.of(
            "&7Vibrant underground biome with moss & azalea.",
            "",
            "&fNative Crop: &aGlowmelon",
            "&fSeed Source: &aLush Cave Flora",
            "&fCooked Dish: &aGlowmelon Slice &7(Night Vision - 5m)",
            "",
            "&a► Left-Click to Teleport"
        )));

        // 4. Tundra
        inv.setItem(29, createItem(Material.SNOWBALL, "&b&lGlacial Frost Tundra", List.of(
            "&7Crisp snowy taiga with towering pines and ice.",
            "",
            "&fNative Crop: &bFrostmint",
            "&fSeed Source: &bTundra Snow / Ferns",
            "&fCooked Dish: &bFrostmint Tea &7(Speed II - 5m)",
            "",
            "&a► Left-Click to Teleport"
        )));

        // 5. Ember
        inv.setItem(33, createItem(Material.BLAZE_POWDER, "&c&lEmber Caldera &amp; Spire", List.of(
            "&7Scorched magma crags with intense geothermal heat.",
            "",
            "&fNative Crops: &cEmber Pepper &7&amp; &dCrystal Corn",
            "&fSeed Sources: &cHot Monsters &7&amp; &dNether Mob Drop",
            "&fCooked Dishes: &cEmber Stew &7/ &dCrystal Popcorn",
            "",
            "&a► Left-Click to Teleport"
        )));

        // Back Button
        inv.setItem(40, createItem(Material.ARROW, "&c« Back to Main Menu", List.of("&7Return to Botany Sanctuary Hub.")));

        player.openInventory(inv);
    }

    public void handleClick(Player player, int slot) {
        if (slot == 11) {
            plugin.getWorldManager().teleportPlayer(player, BotanyWorldType.PLAINS);
            player.closeInventory();
        } else if (slot == 13) {
            plugin.getWorldManager().teleportPlayer(player, BotanyWorldType.DESERT);
            player.closeInventory();
        } else if (slot == 15) {
            plugin.getWorldManager().teleportPlayer(player, BotanyWorldType.LUSH);
            player.closeInventory();
        } else if (slot == 29) {
            plugin.getWorldManager().teleportPlayer(player, BotanyWorldType.TUNDRA);
            player.closeInventory();
        } else if (slot == 33) {
            plugin.getWorldManager().teleportPlayer(player, BotanyWorldType.EMBER);
            player.closeInventory();
        } else if (slot == 40) {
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
