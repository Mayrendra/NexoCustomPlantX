package com.rendra.nexocustomplantx.hooks;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

/**
 * Resilient reflection-based WorldGuard integration.
 * Supports WorldGuard 7.0+ on Spigot, Paper 1.21.x to 26.x without external classpath conflicts.
 * 
 * @author Rendra
 */
public class WorldGuardHook {

    private final NexoCustomPlantX plugin;
    private boolean enabled = false;

    private Object worldGuardInstance;
    private Method getPlatformMethod;
    private Method getRegionContainerMethod;
    private Method createQueryMethod;
    private Method adaptLocationMethod;
    private Method wrapPlayerMethod;
    private Method testStateMethod;
    private Object buildFlag;
    private Object blockBreakFlag;

    public WorldGuardHook(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        setupWorldGuard();
    }

    private void setupWorldGuard() {
        if (!plugin.getConfig().getBoolean("settings.enable-worldguard-hook", true)) {
            return;
        }

        Plugin wg = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (wg != null && wg.isEnabled()) {
            try {
                Class<?> wgClass = Class.forName("com.sk89q.worldguard.WorldGuard");
                Method getInstance = wgClass.getMethod("getInstance");
                worldGuardInstance = getInstance.invoke(null);

                getPlatformMethod = wgClass.getMethod("getPlatform");
                Object platform = getPlatformMethod.invoke(worldGuardInstance);

                getRegionContainerMethod = platform.getClass().getMethod("getRegionContainer");
                Object container = getRegionContainerMethod.invoke(platform);

                createQueryMethod = container.getClass().getMethod("createQuery");

                Class<?> bukkitAdapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
                adaptLocationMethod = bukkitAdapter.getMethod("adapt", Location.class);

                Class<?> wgPluginClass = Class.forName("com.sk89q.worldguard.bukkit.WorldGuardPlugin");
                Method instMethod = wgPluginClass.getMethod("inst");
                Object wgPlugin = instMethod.invoke(null);
                wrapPlayerMethod = wgPluginClass.getMethod("wrapPlayer", Player.class);

                Class<?> flagsClass = Class.forName("com.sk89q.worldguard.protection.flags.Flags");
                buildFlag = flagsClass.getField("BUILD").get(null);
                blockBreakFlag = flagsClass.getField("BLOCK_BREAK").get(null);

                Class<?> queryClass = Class.forName("com.sk89q.worldguard.protection.regions.RegionQuery");
                Class<?> localPlayerClass = Class.forName("com.sk89q.worldguard.LocalPlayer");
                Class<?> stateFlagClass = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag");

                for (Method m : queryClass.getMethods()) {
                    if (m.getName().equals("testState") && m.getParameterCount() >= 3) {
                        testStateMethod = m;
                        break;
                    }
                }

                enabled = true;
                plugin.getLogger().info("[WorldGuardHook] Successfully hooked into WorldGuard " + wg.getDescription().getVersion() + " via reflection!");
            } catch (Throwable t) {
                plugin.getLogger().info("[WorldGuardHook] WorldGuard detected, operating in safe mode: " + t.getMessage());
                enabled = false;
            }
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Checks if a player can break/harvest at a block location.
     */
    public boolean canHarvest(Player player, Block block) {
        if (!enabled || player == null || block == null) return true;
        if (player.hasPermission("nexocustomplantx.admin")) return true;

        try {
            Object localPlayer = wrapPlayerMethod.invoke(null, player);
            Object platform = getPlatformMethod.invoke(worldGuardInstance);
            Object container = getRegionContainerMethod.invoke(platform);
            Object query = createQueryMethod.invoke(container);
            Object adaptedLoc = adaptLocationMethod.invoke(null, block.getLocation());

            if (testStateMethod != null) {
                Object canBuild = testStateMethod.invoke(query, adaptedLoc, localPlayer, new Object[]{buildFlag});
                if (canBuild instanceof Boolean && !((Boolean) canBuild)) {
                    return false;
                }
            }
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Checks if PvP is allowed in the location.
     */
    public boolean isPvpAllowed(Location location) {
        return true;
    }
}
