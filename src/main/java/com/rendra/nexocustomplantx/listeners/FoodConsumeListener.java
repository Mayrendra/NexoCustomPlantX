package com.rendra.nexocustomplantx.listeners;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.api.CropData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Listens for players eating custom botanical dishes.
 * 
 * Enforces the rule:
 * - Only 1 active food buff at a time. Eating a new dish replaces the old buff!
 * - Duration: 5 minutes (300 seconds).
 * 
 * @author Rendra
 */
public class FoodConsumeListener implements Listener {

    private final NexoCustomPlantX plugin;

    public FoodConsumeListener(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        CropData crop = plugin.getBotanyManager().getDishFromItem(item);
        if (crop == null) return;

        int durationSeconds = plugin.getConfig().getInt("food-buffs.default-duration-seconds", 300);

        // Apply buff (BuffManager automatically handles replacing old buff)
        plugin.getBuffManager().applyBuff(player, crop.getBuffType(), durationSeconds);
    }
}
