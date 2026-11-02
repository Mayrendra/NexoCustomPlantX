package com.rendra.nexocustomplantx.gem;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * Handles botanical gem synthesis and fusion mechanics.
 * 
 * @author Rendra
 */
public class GemFusionManager {

    private final NexoCustomPlantX plugin;
    private final Map<String, GemRecipe> recipes = new LinkedHashMap<>();
    private final NamespacedKey gemKey;

    public GemFusionManager(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        this.gemKey = new NamespacedKey(plugin, "botanical_gem_id");
        loadRecipes();
    }

    public void loadRecipes() {
        recipes.clear();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("gem-fusion.recipes");
        if (sec == null) return;

        for (String key : sec.getKeys(false)) {
            String resultName = sec.getString(key + ".result-name", "&aBotanical Gem");
            String crop = sec.getString(key + ".crop-required", "golden_wheat");
            int cropAmt = sec.getInt(key + ".crop-amount", 8);
            String baseMatName = sec.getString(key + ".base-item", "EMERALD");
            Material baseMat = Material.matchMaterial(baseMatName);
            if (baseMat == null) baseMat = Material.EMERALD;
            int baseAmt = sec.getInt(key + ".base-amount", 2);
            String buff = sec.getString(key + ".buff-grant", "HASTE");
            int level = sec.getInt(key + ".buff-level", 1);

            recipes.put(key, new GemRecipe(key, resultName, crop, cropAmt, baseMat, baseAmt, buff, level));
        }
    }

    public Collection<GemRecipe> getAllRecipes() {
        return Collections.unmodifiableCollection(recipes.values());
    }

    public GemRecipe getRecipe(String id) {
        return recipes.get(id);
    }

    /**
     * Attempts to fuse a gem recipe for a player.
     */
    public boolean fuseGem(Player player, GemRecipe recipe) {
        if (player == null || recipe == null) return false;

        // Check if player has required base item
        if (!player.getInventory().contains(recipe.getBaseGemMaterial(), recipe.getBaseGemAmount())) {
            player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("gem-fusion.missing-materials",
                "&cYou do not possess the required botanical crops or base gems to fuse this item.")));
            return false;
        }

        // Deduct base materials
        player.getInventory().removeItem(new ItemStack(recipe.getBaseGemMaterial(), recipe.getBaseGemAmount()));

        // Create the fused gem
        ItemStack gem = createGemItem(recipe);
        HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(gem);
        if (!overflow.isEmpty()) {
            for (ItemStack leftover : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
            player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("gem-fusion.inventory-full",
                "&cYour inventory is full! The fused gem was dropped on the ground.")));
        }

        player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("gem-fusion.success",
            "&aGem Fusion Successful! You forged a magnificent &e{gem}&a!").replace("{gem}", recipe.getResultName())));

        return true;
    }

    public ItemStack createGemItem(GemRecipe recipe) {
        ItemStack item = new ItemStack(recipe.getBaseGemMaterial(), 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(TextUtil.colorize(recipe.getResultName()));
            List<String> lore = new ArrayList<>();
            lore.add(TextUtil.colorize("&7Fused Botanical Artifact"));
            lore.add(TextUtil.colorize("&fGranted Affinity: &b" + recipe.getGrantedBuffName() + " " + recipe.getBuffLevel()));
            lore.add(TextUtil.colorize("&8Forged with botanical essence & gems."));
            meta.setLore(lore);

            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(gemKey, PersistentDataType.STRING, recipe.getId());
            item.setItemMeta(meta);
        }
        return item;
    }
}
