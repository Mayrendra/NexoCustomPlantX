package com.rendra.nexocustomplantx.buff;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages active botanical food buffs.
 * 
 * Enforces image rules:
 * - Rule 1: Only 1 active food buff at a time. Eating a new food removes and replaces the old buff.
 * - Rule 2: Food buffs are instantly canceled when the player enters combat/duel.
 * 
 * @author Rendra
 */
public class BuffManager {

    private final NexoCustomPlantX plugin;
    private final Map<UUID, FoodBuff> activeBuffs = new ConcurrentHashMap<>();
    private BukkitTask tickerTask;

    public BuffManager(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        startExpiryTicker();
    }

    /**
     * Applies a new botanical food buff to a player.
     * Enforces the single-active-buff rule by canceling any previous buff first.
     */
    public void applyBuff(Player player, BuffType buffType, int durationSeconds) {
        if (player == null || buffType == null) return;

        // Rule: Only 1 buff active at a time. If an old buff exists, cancel and clear it.
        if (hasActiveBuff(player.getUniqueId())) {
            removeBuff(player, false, "replaced");
        }

        // Apply potion effect if applicable
        if (buffType.getPotionEffectType() != null) {
            player.removePotionEffect(buffType.getPotionEffectType());
            player.addPotionEffect(new PotionEffect(
                buffType.getPotionEffectType(),
                durationSeconds * 20, // ticks
                buffType.getAmplifier(),
                false,
                true,
                true
            ));
        }

        // Store new active buff
        FoodBuff buff = new FoodBuff(player.getUniqueId(), buffType, durationSeconds);
        activeBuffs.put(player.getUniqueId(), buff);

        String appliedMsg = plugin.getLanguageString("buffs.applied",
            "&aYou consumed &e{food}&a! Buff active for &e5 minutes&a: &b{effect}&a.")
            .replace("{food}", buffType.getColorCode() + buffType.getDishName())
            .replace("{effect}", buffType.getShortDescription());
        player.sendMessage(TextUtil.colorize(plugin.getPrefix() + appliedMsg));
    }

    /**
     * Checks if a player has an active botanical buff.
     */
    public boolean hasActiveBuff(UUID playerUuid) {
        FoodBuff buff = activeBuffs.get(playerUuid);
        return buff != null && !buff.isExpired();
    }

    /**
     * Gets the active buff for a player, or null if none.
     */
    public FoodBuff getActiveBuff(UUID playerUuid) {
        FoodBuff buff = activeBuffs.get(playerUuid);
        if (buff != null && buff.isExpired()) {
            activeBuffs.remove(playerUuid);
            return null;
        }
        return buff;
    }

    /**
     * Removes an active buff from a player with reason.
     */
    public void removeBuff(Player player, boolean silent, String reason) {
        if (player == null) return;
        FoodBuff buff = activeBuffs.remove(player.getUniqueId());
        if (buff == null) return;

        // Remove potion effects
        if (buff.getBuffType().getPotionEffectType() != null) {
            player.removePotionEffect(buff.getBuffType().getPotionEffectType());
        }

        if (silent) return;

        String msgKey = "buffs.expired";
        if ("pvp".equalsIgnoreCase(reason) || "duel".equalsIgnoreCase(reason)) {
            msgKey = "buffs.canceled-pvp";
        } else if ("replaced".equalsIgnoreCase(reason)) {
            msgKey = "buffs.replaced";
        }

        String message = plugin.getLanguageString(msgKey, "&cYour active food buff has ended.")
            .replace("{food}", buff.getBuffType().getColorCode() + buff.getBuffType().getDishName());
        player.sendMessage(TextUtil.colorize(plugin.getPrefix() + message));
    }

    /**
     * Canceled by combat / duel event.
     */
    public void cancelBuffOnCombat(Player player) {
        if (hasActiveBuff(player.getUniqueId())) {
            removeBuff(player, false, "pvp");
        }
    }

    /**
     * Lightweight asynchronous/sync ticker to safely clean up expired buffs without server lag.
     */
    private void startExpiryTicker() {
        int intervalSeconds = plugin.getConfig().getInt("settings.buff-check-interval-seconds", 1);
        tickerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Map.Entry<UUID, FoodBuff> entry : activeBuffs.entrySet()) {
                if (entry.getValue().isExpired()) {
                    Player player = Bukkit.getPlayer(entry.getKey());
                    if (player != null && player.isOnline()) {
                        removeBuff(player, false, "expired");
                    } else {
                        activeBuffs.remove(entry.getKey());
                    }
                }
            }
        }, 20L * intervalSeconds, 20L * intervalSeconds);
    }

    public void shutdown() {
        if (tickerTask != null && !tickerTask.isCancelled()) {
            tickerTask.cancel();
        }
        activeBuffs.clear();
    }
}
