package com.rendra.nexocustomplantx.gui;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.gem.GemRecipe;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive Gem Fusion Altar GUI.
 * Combines harvested botanical crops with gems into powerful botanical artifacts.
 * 
 * @author Rendra
 */
public class GemFusionGui {

    private final NexoCustomPlantX plugin;
    private final Map<Integer, GemRecipe> slotRecipeMap = new HashMap<>();

    public GemFusionGui(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        slotRecipeMap.clear();
        String title = TextUtil.colorize(plugin.getConfig().getString("gem-fusion-gui.title", "&8» &5Botanical Gem Fusion Altar"));
        Inventory inv = Bukkit.createInventory(null, 45, title);

        ItemStack border = createItem(Material.PURPLE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 45; i++) {
            inv.setItem(i, border);
        }

        int[] slots = {10, 12, 14, 16, 28, 32};
        int idx = 0;

        for (GemRecipe recipe : plugin.getGemFusionManager().getAllRecipes()) {
            if (idx >= slots.length) break;
            int slot = slots[idx];
            slotRecipeMap.put(slot, recipe);

            List<String> lore = new ArrayList<>();
            lore.add("&7Required Catalyst &amp; Gems:");
            lore.add("&f • &e" + recipe.getRequiredCropAmount() + "x " + recipe.getRequiredCropId());
            lore.add("&f • &b" + recipe.getBaseGemAmount() + "x " + recipe.getBaseGemMaterial().name());
            lore.add("");
            lore.add("&fAffinity Bonus: &a" + recipe.getGrantedBuffName() + " (Tier " + recipe.getBuffLevel() + ")");
            lore.add("");
            lore.add("&e► Click to Fuse this Gem");

            inv.setItem(slot, createItem(recipe.getBaseGemMaterial(), recipe.getResultName(), lore));
            idx++;
        }

        inv.setItem(40, createItem(Material.ARROW, "&c« Back to Main Menu", List.of("&7Return to Botany Sanctuary Hub.")));

        player.openInventory(inv);
    }

    public void handleClick(Player player, int slot) {
        if (slot == 40) {
            plugin.getGuiManager().getHubGui().open(player);
            return;
        }

        GemRecipe recipe = slotRecipeMap.get(slot);
        if (recipe != null) {
            plugin.getGemFusionManager().fuseGem(player, recipe);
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
