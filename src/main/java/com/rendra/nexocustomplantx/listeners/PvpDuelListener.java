package com.rendra.nexocustomplantx.listeners;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Enforces the rule:
 * "Buff makanan mati saat duel" - Botanical food buffs are immediately terminated
 * upon entering player combat, PvP, or death to maintain balanced combat.
 * 
 * @author Rendra
 */
public class PvpDuelListener implements Listener {

    private final NexoCustomPlantX plugin;

    public PvpDuelListener(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerCombat(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player victim = (Player) event.getEntity();

        Player attacker = null;
        if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile) {
            Projectile proj = (Projectile) event.getDamager();
            if (proj.getShooter() instanceof Player) {
                attacker = (Player) proj.getShooter();
            }
        }

        // If PvP occurred, wipe food buffs from both participants
        if (attacker != null && !attacker.getUniqueId().equals(victim.getUniqueId())) {
            plugin.getBuffManager().cancelBuffOnCombat(victim);
            plugin.getBuffManager().cancelBuffOnCombat(attacker);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        plugin.getBuffManager().removeBuff(player, true, "death");
    }
}
