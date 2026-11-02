package com.rendra.nexocustomplantx.listeners;

import com.rendra.nexocustomplantx.NexoCustomPlantX;
import com.rendra.nexocustomplantx.api.CropData;
import com.rendra.nexocustomplantx.buff.BuffType;
import com.rendra.nexocustomplantx.buff.FoodBuff;
import com.rendra.nexocustomplantx.util.TextUtil;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

/**
 * Handles monster kill events for:
 * 1. Ember Pepper seeds (Hot biome monsters: Husk, Blaze, Magma Cube, Wither Skeleton)
 * 2. Crystal Corn seeds (Nether monsters: Piglin, Wither Skeleton, etc.)
 * 3. Crystal Popcorn food buff (Extra Vault coins & bonus mob drops!)
 * 
 * @author Rendra
 */
public class MobKillListener implements Listener {

    private final NexoCustomPlantX plugin;
    private final Random random = new Random();

    public MobKillListener(NexoCustomPlantX plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();

        // 1. Crystal Popcorn Buff effect on monster kills
        if (killer != null && entity instanceof Monster) {
            FoodBuff activeBuff = plugin.getBuffManager().getActiveBuff(killer.getUniqueId());
            if (activeBuff != null && activeBuff.getBuffType() == BuffType.CRYSTAL_BOOST) {
                // Vault coin reward
                if (plugin.getVaultHook().isEnabled()) {
                    double baseReward = 10.0;
                    double multiplier = plugin.getConfig().getDouble("food-buffs.effects.crystal_popcorn.vault-money-multiplier", 1.5);
                    plugin.getVaultHook().deposit(killer, baseReward * multiplier);
                }

                // Chance to drop bonus mob loot
                double bonusChance = plugin.getConfig().getDouble("food-buffs.effects.crystal_popcorn.extra-mob-drop-chance", 0.25);
                if (random.nextDouble() < bonusChance && !event.getDrops().isEmpty()) {
                    ItemStack duplicate = event.getDrops().get(random.nextInt(event.getDrops().size())).clone();
                    event.getDrops().add(duplicate);
                }
            }
        }

        // 2. Botanical Seed drops from monsters
        EntityType type = entity.getType();
        World.Environment env = entity.getWorld().getEnvironment();
        Biome biome = entity.getLocation().getBlock().getBiome();

        // 4. Ember Pepper: Monsters in hot biomes
        if (isHotMonster(type, env, biome)) {
            double chance = plugin.getConfig().getDouble("seed-drops.ember_pepper.chance-percent", 14.0);
            if ((random.nextDouble() * 100.0) < chance) {
                dropSeed(entity, "ember_pepper", killer);
            }
        }

        // 6. Crystal Corn: Rare Nether monsters
        if (env == World.Environment.NETHER && isNetherMonster(type)) {
            double chance = plugin.getConfig().getDouble("seed-drops.crystal_corn.chance-percent", 5.0);
            if ((random.nextDouble() * 100.0) < chance) {
                dropSeed(entity, "crystal_corn", killer);
            }
        }
    }

    private boolean isHotMonster(EntityType type, World.Environment env, Biome biome) {
        if (type == EntityType.HUSK || type == EntityType.BLAZE || type == EntityType.MAGMA_CUBE) {
            return true;
        }
        return (env == World.Environment.NETHER || biome == Biome.DESERT || biome == Biome.BADLANDS) &&
               (type == EntityType.WITHER_SKELETON || type == EntityType.ZOMBIE || type == EntityType.SKELETON);
    }

    private boolean isNetherMonster(EntityType type) {
        return type == EntityType.PIGLIN || type == EntityType.ZOMBIFIED_PIGLIN ||
               type == EntityType.WITHER_SKELETON || type == EntityType.PIGLIN_BRUTE;
    }

    private void dropSeed(LivingEntity entity, String cropId, Player killer) {
        CropData crop = plugin.getBotanyManager().getCrop(cropId);
        if (crop == null) return;

        ItemStack seed = plugin.getBotanyManager().createSeedItem(crop, 1);
        entity.getWorld().dropItemNaturally(entity.getLocation(), seed);

        if (killer != null) {
            String msg = plugin.getLanguageString("seeds.found", "&aYou discovered &e{seed} &awhile defeating monsters!")
                .replace("{seed}", crop.getSeedDisplayName())
                .replace("{biome}", "combat");
            killer.sendMessage(TextUtil.colorize(plugin.getPrefix() + msg));
        }
    }
}
