package com.rendra.nexocustomplantx.hooks;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

/**
 * Enterprise hook for Nexo 1.29.1+ mechanics and custom items.
 * Uses resilient reflection & class checking so it never throws ClassNotFoundExceptions
 * if Nexo is updated, missing, or installed in different versions.
 * 
 * @author Rendra
 */
public class NexoHook {

    private final NexoCustomPlantX plugin;
    private boolean enabled = false;
    private Method itemFromIdMethod;
    private Method idFromItemMethod;

    public NexoHook(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        setupNexo();
    }

    private void setupNexo() {
        if (!plugin.getConfig().getBoolean("settings.enable-nexo-hook", true)) {
            return;
        }

        Plugin nexoPlugin = Bukkit.getPluginManager().getPlugin("Nexo");
        if (nexoPlugin != null && nexoPlugin.isEnabled()) {
            try {
                Class<?> nexoItemsClass = Class.forName("com.nexomc.nexo.api.NexoItems");
                for (Method m : nexoItemsClass.getMethods()) {
                    if (m.getName().equals("itemFromId") && m.getParameterCount() == 1) {
                        itemFromIdMethod = m;
                    }
                    if (m.getName().equals("idFromItem") && m.getParameterCount() == 1) {
                        idFromItemMethod = m;
                    }
                }
                enabled = true;
                plugin.getLogger().info("[NexoHook] Successfully hooked into Nexo " + nexoPlugin.getDescription().getVersion() + "!");
            } catch (Exception e) {
                plugin.getLogger().warning("[NexoHook] Nexo plugin detected, but API classes could not be loaded: " + e.getMessage());
                enabled = false;
            }
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public ItemStack getItem(String nexoId) {
        if (!enabled || itemFromIdMethod == null || nexoId == null) return null;
        try {
            Object itemObj = itemFromIdMethod.invoke(null, nexoId);
            if (itemObj instanceof ItemStack) {
                return (ItemStack) itemObj;
            } else if (itemObj != null) {
                // In some Nexo versions, itemFromId returns an ItemBuilder
                Method buildMethod = itemObj.getClass().getMethod("build");
                Object built = buildMethod.invoke(itemObj);
                if (built instanceof ItemStack) {
                    return (ItemStack) built;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    public String getItemId(ItemStack item) {
        if (!enabled || idFromItemMethod == null || item == null) return null;
        try {
            Object res = idFromItemMethod.invoke(null, item);
            return res != null ? res.toString() : null;
        } catch (Exception ignored) {}
        return null;
    }
}
