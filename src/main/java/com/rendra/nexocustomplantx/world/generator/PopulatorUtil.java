package com.rendra.nexocustomplantx.world.generator;

import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Random;

/**
 * High-performance decorator populator for vanilla trees, custom vegetation, and wild crops.
 * Zero-lag implementation that respects chunk bounds.
 * 
 * @author Rendra
 */
public final class PopulatorUtil {

    private PopulatorUtil() {}

    public static void populatePlainsChunk(World world, Random random, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        // Populate 1-3 Vanilla Oak & Birch Trees
        int treeCount = 1 + random.nextInt(3);
        for (int i = 0; i < treeCount; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int y = world.getHighestBlockYAt(x, z);
            Block soil = world.getBlockAt(x, y - 1, z);
            if (soil.getType() == Material.GRASS_BLOCK) {
                TreeType type = random.nextBoolean() ? TreeType.TREE : TreeType.BIRCH;
                world.generateTree(world.getBlockAt(x, y, z).getLocation(), type);
            }
        }
    }

    public static void populateTundraChunk(World world, Random random, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        // Populate 2-4 Vanilla Spruce & Pine Trees
        int treeCount = 2 + random.nextInt(3);
        for (int i = 0; i < treeCount; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int y = world.getHighestBlockYAt(x, z);
            Block soil = world.getBlockAt(x, y - 1, z);
            if (soil.getType() == Material.GRASS_BLOCK || soil.getType() == Material.SNOW_BLOCK || soil.getType() == Material.DIRT) {
                TreeType type = random.nextBoolean() ? TreeType.REDWOOD : TreeType.TALL_REDWOOD;
                world.generateTree(world.getBlockAt(x, y, z).getLocation(), type);
            }
        }
    }

    public static void populateLushChunk(World world, Random random, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        // Populate Azalea Trees & Moss
        int treeCount = 1 + random.nextInt(2);
        for (int i = 0; i < treeCount; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int y = world.getHighestBlockYAt(x, z);
            Block soil = world.getBlockAt(x, y - 1, z);
            if (soil.getType() == Material.MOSS_BLOCK || soil.getType() == Material.GRASS_BLOCK) {
                world.generateTree(world.getBlockAt(x, y, z).getLocation(), TreeType.AZALEA);
            }
        }
    }
}
