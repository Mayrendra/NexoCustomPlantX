package com.rendra.nexocustomplantx.listeners;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.api.CropData;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

/**
 * Listens for block breaking in specific biomes to drop botanical seeds.
 * 
 * - Golden Wheat: Plains grass
 * - Sunberry: Desert bushes
 * - Glowmelon: Lush cave flora
 * - Frostmint: Tundra snow / flora
 * 
 * @author Rendra
 */
public class CropHarvestListener implements Listener {

    private final NexoCustomPlantX plugin;
    private final Random random = new Random();

    public CropHarvestListener(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        // Check WorldGuard protection
        if (!plugin.getWorldGuardHook().canHarvest(player, block)) {
            return;
        }

        Biome biome = block.getBiome();
        Material mat = block.getType();

        // 1. Golden Wheat: Plains Grass
        if (mat == Material.SHORT_GRASS || mat == Material.TALL_GRASS) {
            if (isPlainsBiome(biome) && checkChance("golden_wheat", 8.0)) {
                dropSeed(player, block, "golden_wheat", biome.name());
            }
        }
        // 2. Sunberry: Desert Dead Bushes
        else if (mat == Material.DEAD_BUSH) {
            if (isDesertBiome(biome) && checkChance("sunberry", 12.0)) {
                dropSeed(player, block, "sunberry", biome.name());
            }
        }
        // 3. Glowmelon: Lush Caves Flora
        else if (mat == Material.MOSS_BLOCK || mat == Material.MOSS_CARPET || mat == Material.SPORE_BLOSSOM || mat == Material.AZALEA) {
            if (biome == Biome.LUSH_CAVES && checkChance("glowmelon", 10.0)) {
                dropSeed(player, block, "glowmelon", biome.name());
            }
        }
        // 5. Frostmint: Tundra Snow / Ferns
        else if (mat == Material.SNOW || mat == Material.FERN || mat == Material.LARGE_FERN) {
            if (isTundraBiome(biome) && checkChance("frostmint", 10.0)) {
                dropSeed(player, block, "frostmint", biome.name());
            }
        }
    }

    private boolean checkChance(String cropKey, double defaultChance) {
        double chance = plugin.getConfig().getDouble("seed-drops." + cropKey + ".chance-percent", defaultChance);
        return (random.nextDouble() * 100.0) < chance;
    }

    private void dropSeed(Player player, Block block, String cropId, String biomeName) {
        CropData crop = plugin.getBotanyManager().getCrop(cropId);
        if (crop == null) return;

        ItemStack seed = plugin.getBotanyManager().createSeedItem(crop, 1);
        block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), seed);

        String msg = plugin.getLanguageString("seeds.found", "&aYou discovered &e{seed} &awhile foraging in &b{biome}&a!")
            .replace("{seed}", crop.getSeedDisplayName())
            .replace("{biome}", formatBiome(biomeName));
        player.sendMessage(TextUtil.colorize(plugin.getPrefix() + msg));
    }

    private boolean isPlainsBiome(Biome b) {
        return b == Biome.PLAINS || b == Biome.SUNFLOWER_PLAINS || b == Biome.MEADOW;
    }

    private boolean isDesertBiome(Biome b) {
        return b == Biome.DESERT || b == Biome.BADLANDS || b == Biome.ERODED_BADLANDS;
    }

    private boolean isTundraBiome(Biome b) {
        return b == Biome.SNOWY_PLAINS || b == Biome.SNOWY_SLOPES || b == Biome.FROZEN_PEAKS ||
               b == Biome.ICE_SPIKES || b == Biome.SNOWY_TAIGA;
    }

    private String formatBiome(String name) {
        return name.toLowerCase().replace('_', ' ');
    }
}
