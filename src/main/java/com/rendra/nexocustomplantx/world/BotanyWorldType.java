package com.rendra.nexocustomplantx.world;

import org.bukkit.World;

/**
 * Enumeration of the 5 custom botanical realms.
 * 
 * @author Rendra
 */
public enum BotanyWorldType {
    PLAINS("plantx_plains", "Golden Plains Realm", World.Environment.NORMAL, "golden_wheat"),
    DESERT("plantx_desert", "Sun Oasis Desert", World.Environment.NORMAL, "sunberry"),
    LUSH("plantx_lush", "Verdant Glow Caverns", World.Environment.NORMAL, "glowmelon"),
    TUNDRA("plantx_tundra", "Glacial Frost Tundra", World.Environment.NORMAL, "frostmint"),
    EMBER("plantx_ember", "Ember Caldera & Spire", World.Environment.NETHER, "ember_pepper");

    private final String worldName;
    private final String displayName;
    private final World.Environment environment;
    private final String primaryCrop;

    BotanyWorldType(String worldName, String displayName, World.Environment environment, String primaryCrop) {
        this.worldName = worldName;
        this.displayName = displayName;
        this.environment = environment;
        this.primaryCrop = primaryCrop;
    }

    public String getWorldName() { return worldName; }
    public String getDisplayName() { return displayName; }
    public World.Environment getEnvironment() { return environment; }
    public String getPrimaryCrop() { return primaryCrop; }

    public static BotanyWorldType fromName(String name) {
        if (name == null) return null;
        for (BotanyWorldType type : values()) {
            if (type.getWorldName().equalsIgnoreCase(name) || type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
