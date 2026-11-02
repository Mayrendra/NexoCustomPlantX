package com.rendra.nexocustomplantx.hooks;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Vault integration for monetary rewards from Crystal Popcorn.
 * 
 * @author Rendra
 */
public class VaultHook {

    private final NexoCustomPlantX plugin;
    private Economy economy = null;

    public VaultHook(NexoCustomPlantX plugin) {
        this.plugin = plugin;
        setupVault();
    }

    private void setupVault() {
        if (!plugin.getConfig().getBoolean("settings.enable-vault-hook", true)) {
            return;
        }

        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return;
        }

        try {
            RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                economy = rsp.getProvider();
                plugin.getLogger().info("[VaultHook] Successfully hooked into Vault Economy: " + economy.getName());
            }
        } catch (Throwable ignored) {}
    }

    public boolean isEnabled() {
        return economy != null;
    }

    public void deposit(Player player, double amount) {
        if (economy != null && player != null && amount > 0) {
            try {
                economy.depositPlayer(player, amount);
            } catch (Throwable ignored) {}
        }
    }
}
