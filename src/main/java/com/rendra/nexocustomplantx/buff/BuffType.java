package com.rendra.nexocustomplantx.buff;

import org.bukkit.potion.PotionEffectType;

/**
 * Enumeration of custom botanical dish buffs based on the original image specification.
 * 
 * @author Rendra
 */
public enum BuffType {
    HASTE("Golden Bread", PotionEffectType.HASTE, 1, "Mining Faster", "&6"),
    REGENERATION("Sunberry Pie", PotionEffectType.REGENERATION, 1, "Health Recovery", "&e"),
    NIGHT_VISION("Glowmelon Slice", PotionEffectType.NIGHT_VISION, 0, "Night Vision", "&a"),
    FIRE_RESISTANCE("Ember Stew", PotionEffectType.FIRE_RESISTANCE, 0, "Fire Immunity", "&c"),
    SPEED("Frostmint Tea", PotionEffectType.SPEED, 1, "Swift Movement", "&b"),
    CRYSTAL_BOOST("Crystal Popcorn", null, 0, "Monster Coin & Loot Surge", "&d");

    private final String dishName;
    private final PotionEffectType potionEffectType;
    private final int amplifier;
    private final String shortDescription;
    private final String colorCode;

    BuffType(String dishName, PotionEffectType potionEffectType, int amplifier, String shortDescription, String colorCode) {
        this.dishName = dishName;
        this.potionEffectType = potionEffectType;
        this.amplifier = amplifier;
        this.shortDescription = shortDescription;
        this.colorCode = colorCode;
    }

    public String getDishName() {
        return dishName;
    }

    public PotionEffectType getPotionEffectType() {
        return potionEffectType;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public String getColorCode() {
        return colorCode;
    }

    public static BuffType fromDishId(String id) {
        if (id == null) return null;
        switch (id.toLowerCase()) {
            case "golden_bread": return HASTE;
            case "sunberry_pie": return REGENERATION;
            case "glowmelon_slice": return NIGHT_VISION;
            case "ember_stew": return FIRE_RESISTANCE;
            case "frostmint_tea": return SPEED;
            case "crystal_popcorn": return CRYSTAL_BOOST;
            default: return null;
        }
    }
}
