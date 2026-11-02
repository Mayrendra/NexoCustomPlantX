package com.rendra.nexocustomplantx.world.generator;

import com.rendra.nexocustomplantx.world.BotanyWorldType;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Lightweight, optimized custom terrain generator for the 5 botanical realms.
 * 
 * @author Rendra
 */
public class CustomWorldGenerator extends ChunkGenerator {

    private final BotanyWorldType worldType;

    public CustomWorldGenerator(BotanyWorldType worldType) {
        this.worldType = worldType;
    }

    @Override
    public void generateNoise(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData chunkData) {
        int surfaceHeight = 64;

        Material topMat = Material.GRASS_BLOCK;
        Material subMat = Material.DIRT;

        switch (worldType) {
            case DESERT:
                topMat = Material.SAND;
                subMat = Material.SANDSTONE;
                break;
            case LUSH:
                topMat = Material.MOSS_BLOCK;
                subMat = Material.CLAY;
                break;
            case TUNDRA:
                topMat = Material.SNOW_BLOCK;
                subMat = Material.DIRT;
                break;
            case EMBER:
                topMat = Material.BASALT;
                subMat = Material.BLACKSTONE;
                break;
            case PLAINS:
            default:
                topMat = Material.GRASS_BLOCK;
                subMat = Material.DIRT;
                break;
        }

        // Generate baseline terrain with bedrock at floor
        chunkData.setBlock(0, chunkData.getMinHeight(), 0, Material.BEDROCK);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                chunkData.setBlock(x, chunkData.getMinHeight(), z, Material.BEDROCK);
                for (int y = chunkData.getMinHeight() + 1; y < surfaceHeight - 3; y++) {
                    chunkData.setBlock(x, y, z, Material.STONE);
                }
                for (int y = surfaceHeight - 3; y < surfaceHeight; y++) {
                    chunkData.setBlock(x, y, z, subMat);
                }
                chunkData.setBlock(x, surfaceHeight, z, topMat);
            }
        }
    }

    @NotNull
    @Override
    public List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        return Collections.singletonList(new BlockPopulator() {
            @Override
            public void populate(@NotNull World world, @NotNull Random random, @NotNull org.bukkit.Chunk chunk) {
                switch (worldType) {
                    case PLAINS:
                        PopulatorUtil.populatePlainsChunk(world, random, chunk.getX(), chunk.getZ());
                        break;
                    case TUNDRA:
                        PopulatorUtil.populateTundraChunk(world, random, chunk.getX(), chunk.getZ());
                        break;
                    case LUSH:
                        PopulatorUtil.populateLushChunk(world, random, chunk.getX(), chunk.getZ());
                        break;
                    default:
                        break;
                }
            }
        });
    }

    @Override
    public boolean shouldGenerateCaves(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ) {
        return worldType == BotanyWorldType.LUSH;
    }

    @Override
    public boolean shouldGenerateDecorations(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ) {
        return true;
    }
}
