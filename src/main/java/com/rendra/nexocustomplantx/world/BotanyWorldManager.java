package com.rendra.nexocustomplantx.world;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.util.TextUtil;
import com.rendra.nexocustomplantx.world.generator.CustomWorldGenerator;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages loading, creation, and player teleportation for the 5 botanical custom worlds.
 * Zero-lag architecture prevents server startup delays or TPS freezing.
 * 
 * @author Rendra
 */
public class BotanyWorldManager {

    private final NexoCustomPlantX plugin;
    private final Map<BotanyWorldType, World> loadedWorlds = new HashMap<>();

    public BotanyWorldManager(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    /**
     * Initializes and verifies the 5 botanical worlds.
     */
    public void initializeWorlds() {
        for (BotanyWorldType type : BotanyWorldType.values()) {
            World existing = Bukkit.getWorld(type.getWorldName());
            if (existing != null) {
                loadedWorlds.put(type, existing);
            }
        }
    }

    /**
     * Creates or loads a botanical realm world safely.
     */
    public World loadOrCreateWorld(BotanyWorldType type) {
        World world = Bukkit.getWorld(type.getWorldName());
        if (world != null) {
            loadedWorlds.put(type, world);
            return world;
        }

        plugin.getLogger().info("[WorldManager] Generating custom realm: " + type.getWorldName() + " (" + type.getDisplayName() + ")");
        WorldCreator creator = new WorldCreator(type.getWorldName());
        creator.environment(type.getEnvironment());
        creator.generator(new CustomWorldGenerator(type));

        world = creator.createWorld();
        if (world != null) {
            world.setKeepSpawnInMemory(false); // Optimize memory and TPS
            loadedWorlds.put(type, world);
        }
        return world;
    }

    /**
     * Teleports a player to the designated botanical world spawn safely.
     */
    public boolean teleportPlayer(Player player, BotanyWorldType type) {
        if (player == null || type == null) return false;

        World world = loadOrCreateWorld(type);
        if (world == null) {
            player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("worlds.world-not-found",
                "&cThe world &e{world} &cdoes not exist or is currently unloaded.").replace("{world}", type.getWorldName())));
            return false;
        }

        Location target = world.getSpawnLocation().clone().add(0.5, 1.0, 0.5);
        player.teleportAsync(target).thenAccept(success -> {
            if (success) {
                player.sendMessage(TextUtil.colorize(plugin.getPrefix() + plugin.getLanguageString("worlds.teleported",
                    "&aTeleporting to the realm &e{world}&a... Welcome!").replace("{world}", type.getDisplayName())));
            }
        });
        return true;
    }

    public World getWorld(BotanyWorldType type) {
        return loadedWorlds.get(type);
    }
}
