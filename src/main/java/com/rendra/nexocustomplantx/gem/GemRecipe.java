package com.rendra.nexocustomplantx.gem;

import org.bukkit.Material;

/**
 * Represents a botanical gem fusion recipe.
 * 
 * @author Rendra
 */
public class GemRecipe {

    private final String id;
    private final String resultName;
    private final String requiredCropId;
    private final int requiredCropAmount;
    private final Material baseGemMaterial;
    private final int baseGemAmount;
    private final String grantedBuffName;
    private final int buffLevel;

    public GemRecipe(String id, String resultName, String requiredCropId, int requiredCropAmount,
                     Material baseGemMaterial, int baseGemAmount, String grantedBuffName, int buffLevel) {
        this.id = id;
        this.resultName = resultName;
        this.requiredCropId = requiredCropId;
        this.requiredCropAmount = requiredCropAmount;
        this.baseGemMaterial = baseGemMaterial;
        this.baseGemAmount = baseGemAmount;
        this.grantedBuffName = grantedBuffName;
        this.buffLevel = buffLevel;
    }

    public String getId() { return id; }
    public String getResultName() { return resultName; }
    public String getRequiredCropId() { return requiredCropId; }
    public int getRequiredCropAmount() { return requiredCropAmount; }
    public Material getBaseGemMaterial() { return baseGemMaterial; }
    public int getBaseGemAmount() { return baseGemAmount; }
    public String getGrantedBuffName() { return grantedBuffName; }
    public int getBuffLevel() { return buffLevel; }
}
