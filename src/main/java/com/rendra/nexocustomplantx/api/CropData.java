package com.rendra.nexocustomplantx.api;

import com.rendra.nexocustomplantx.buff.BuffType;
import org.bukkit.Material;

/**
 * Metadata definition for custom botanical crops, seeds, and dishes.
 * 
 * @author Rendra
 */
public class CropData {

    private final String id;
    private final String displayName;
    private final String seedId;
    private final String seedDisplayName;
    private final String dishId;
    private final String dishDisplayName;
    private final Material fallbackSeedMaterial;
    private final Material fallbackDishMaterial;
    private final int seedCustomModelData;
    private final int dishCustomModelData;
    private final BuffType buffType;
    private final String seedSourceDescription;
    private final String dishBuffDescription;
    private final String nativeWorld;

    public CropData(String id, String displayName, String seedId, String seedDisplayName,
                    String dishId, String dishDisplayName,
                    Material fallbackSeedMaterial, Material fallbackDishMaterial,
                    int seedCustomModelData, int dishCustomModelData,
                    BuffType buffType, String seedSourceDescription,
                    String dishBuffDescription, String nativeWorld) {
        this.id = id;
        this.displayName = displayName;
        this.seedId = seedId;
        this.seedDisplayName = seedDisplayName;
        this.dishId = dishId;
        this.dishDisplayName = dishDisplayName;
        this.fallbackSeedMaterial = fallbackSeedMaterial;
        this.fallbackDishMaterial = fallbackDishMaterial;
        this.seedCustomModelData = seedCustomModelData;
        this.dishCustomModelData = dishCustomModelData;
        this.buffType = buffType;
        this.seedSourceDescription = seedSourceDescription;
        this.dishBuffDescription = dishBuffDescription;
        this.nativeWorld = nativeWorld;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getSeedId() { return seedId; }
    public String getSeedDisplayName() { return seedDisplayName; }
    public String getDishId() { return dishId; }
    public String getDishDisplayName() { return dishDisplayName; }
    public Material getFallbackSeedMaterial() { return fallbackSeedMaterial; }
    public Material getFallbackDishMaterial() { return fallbackDishMaterial; }
    public int getSeedCustomModelData() { return seedCustomModelData; }
    public int getDishCustomModelData() { return dishCustomModelData; }
    public BuffType getBuffType() { return buffType; }
    public String getSeedSourceDescription() { return seedSourceDescription; }
    public String getDishBuffDescription() { return dishBuffDescription; }
    public String getNativeWorld() { return nativeWorld; }
}
