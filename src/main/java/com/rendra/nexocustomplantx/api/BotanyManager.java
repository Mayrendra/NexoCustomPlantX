package com.rendra.nexocustomplantx.api;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.buff.BuffType;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * Core registry and item builder for the 6 custom plants from the specification.
 * 
 * 1. Golden Wheat (Plains Grass -> Golden Bread / Haste II)
 * 2. Sunberry (Desert Bushes -> Sunberry Pie / Regen II)
 * 3. Glowmelon (Lush Caves Flora -> Glowmelon Slice / Night Vision)
 * 4. Ember Pepper (Hot Biome Monsters -> Ember Stew / Fire Resistance)
 * 5. Frostmint (Tundra Snow/Plants -> Frostmint Tea / Speed II)
 * 6. Crystal Corn (Rare Nether Monsters -> Crystal Popcorn / Coin Surge)
 * 
 * @author Rendra
 */
public class BotanyManager {

    private final NexoCustomPlantX plugin;
    private final Map<String, CropData> cropRegistry = new LinkedHashMap<>();
    private final NamespacedKey cropKey;
    private final NamespacedKey itemTypeKey; // "seed", "dish", "crop"

    public BotanyManager(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        this.cropKey = new NamespacedKey(plugin, "botany_crop_id");
        this.itemTypeKey = new NamespacedKey(plugin, "botany_item_type");
        registerCrops();
    }

    private void registerCrops() {
        // 1. Golden Wheat
        cropRegistry.put("golden_wheat", new CropData(
            "golden_wheat", "&6Golden Wheat",
            "golden_wheat_seeds", "&eGolden Wheat Seeds",
            "golden_bread", "&6Golden Bread",
            Material.WHEAT_SEEDS, Material.BREAD,
            11001, 11002,
            BuffType.HASTE,
            "Foraged from plains grass.",
            "Mining speed boost (Haste II - 5m)",
            "plantx_plains"
        ));

        // 2. Sunberry
        cropRegistry.put("sunberry", new CropData(
            "sunberry", "&eSunberry",
            "sunberry_seeds", "&6Sunberry Bush Cuttings",
            "sunberry_pie", "&eSunberry Pie",
            Material.SWEET_BERRIES, Material.PUMPKIN_PIE,
            11003, 11004,
            BuffType.REGENERATION,
            "Foraged from dead bushes in deserts.",
            "Vitality restoration (Regen II - 5m)",
            "plantx_desert"
        ));

        // 3. Glowmelon
        cropRegistry.put("glowmelon", new CropData(
            "glowmelon", "&aGlowmelon",
            "glowmelon_seeds", "&2Glowmelon Seeds",
            "glowmelon_slice", "&aGlowmelon Slice",
            Material.MELON_SEEDS, Material.MELON_SLICE,
            11005, 11006,
            BuffType.NIGHT_VISION,
            "Foraged from moss and vegetation in lush caves.",
            "Visual clarity in darkness (Night Vision - 5m)",
            "plantx_lush"
        ));

        // 4. Ember Pepper
        cropRegistry.put("ember_pepper", new CropData(
            "ember_pepper", "&cEmber Pepper",
            "ember_pepper_seeds", "&4Ember Pepper Seeds",
            "ember_stew", "&cEmber Stew",
            Material.BEETROOT_SEEDS, Material.BEETROOT_SOUP,
            11007, 11008,
            BuffType.FIRE_RESISTANCE,
            "Dropped by hostile monsters in hot biomes (Husk, Blaze).",
            "Volcanic fire resistance (5m)",
            "plantx_ember"
        ));

        // 5. Frostmint
        cropRegistry.put("frostmint", new CropData(
            "frostmint", "&bFrostmint",
            "frostmint_seeds", "&3Frostmint Seeds",
            "frostmint_tea", "&bFrostmint Tea",
            Material.WHEAT_SEEDS, Material.POTION,
            11009, 11010,
            BuffType.SPEED,
            "Foraged from snow and flora in icy tundra.",
            "Glacial agility and swift step (Speed II - 5m)",
            "plantx_tundra"
        ));

        // 6. Crystal Corn
        cropRegistry.put("crystal_corn", new CropData(
            "crystal_corn", "&dCrystal Corn",
            "crystal_corn_seeds", "&5Crystal Corn Kernel",
            "crystal_popcorn", "&dCrystal Popcorn",
            Material.PUMPKIN_SEEDS, Material.COOKIE,
            11011, 11012,
            BuffType.CRYSTAL_BOOST,
            "Rare drop from Nether monsters (Piglin, Wither Skeleton).",
            "Nether greed: Boosts monster coin rewards (+50% Vault coins).",
            "plantx_ember"
        ));
    }

    public Collection<CropData> getAllCrops() {
        return Collections.unmodifiableCollection(cropRegistry.values());
    }

    public CropData getCrop(String id) {
        if (id == null) return null;
        return cropRegistry.get(id.toLowerCase());
    }

    public CropData getCropByDish(String dishId) {
        if (dishId == null) return null;
        for (CropData crop : cropRegistry.values()) {
            if (crop.getDishId().equalsIgnoreCase(dishId)) {
                return crop;
            }
        }
        return null;
    }

    /**
     * Builds a Seed ItemStack. Hooks into Nexo if active, else creates tagged Bukkit item.
     */
    public ItemStack createSeedItem(CropData crop, int amount) {
        if (plugin.getNexoHook().isEnabled()) {
            ItemStack nexoItem = plugin.getNexoHook().getItem(crop.getSeedId());
            if (nexoItem != null) {
                nexoItem.setAmount(amount);
                return nexoItem;
            }
        }

        ItemStack item = new ItemStack(crop.getFallbackSeedMaterial(), amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(TextUtil.colorize(crop.getSeedDisplayName()));
            List<String> lore = new ArrayList<>();
            lore.add(TextUtil.colorize("&7" + crop.getSeedSourceDescription()));
            lore.add(TextUtil.colorize("&8Plant this on farmland to cultivate."));
            meta.setLore(lore);
            meta.setCustomModelData(crop.getSeedCustomModelData());

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(cropKey, PersistentDataType.STRING, crop.getId());
            pdc.set(itemTypeKey, PersistentDataType.STRING, "seed");
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Builds a Dish (Food) ItemStack. Hooks into Nexo if active, else creates tagged Bukkit item.
     */
    public ItemStack createDishItem(CropData crop, int amount) {
        if (plugin.getNexoHook().isEnabled()) {
            ItemStack nexoItem = plugin.getNexoHook().getItem(crop.getDishId());
            if (nexoItem != null) {
                nexoItem.setAmount(amount);
                return nexoItem;
            }
        }

        ItemStack item = new ItemStack(crop.getFallbackDishMaterial(), amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(TextUtil.colorize(crop.getDishDisplayName()));
            List<String> lore = new ArrayList<>();
            lore.add(TextUtil.colorize("&eBuff &7(5 minutes): " + crop.getBuffType().getColorCode() + crop.getDishBuffDescription()));
            lore.add(TextUtil.colorize("&8Only 1 botanical buff can be active at once."));
            lore.add(TextUtil.colorize("&cInactive during PvP & Duels."));
            meta.setLore(lore);
            meta.setCustomModelData(crop.getDishCustomModelData());

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(cropKey, PersistentDataType.STRING, crop.getId());
            pdc.set(itemTypeKey, PersistentDataType.STRING, "dish");
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Identifies if an item is a custom botanical dish.
     */
    public CropData getDishFromItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;

        if (plugin.getNexoHook().isEnabled()) {
            String nexoId = plugin.getNexoHook().getItemId(item);
            if (nexoId != null) {
                return getCropByDish(nexoId);
            }
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if ("dish".equals(pdc.get(itemTypeKey, PersistentDataType.STRING))) {
                String cropId = pdc.get(cropKey, PersistentDataType.STRING);
                return getCrop(cropId);
            }
        }
        return null;
    }
}
