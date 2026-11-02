package com.rendra.nexocustomplantx.buff;

import java.util.UUID;

/**
 * Represents an active food buff instance on a player.
 * 
 * @author Rendra
 */
public class FoodBuff {

    private final UUID playerUuid;
    private final BuffType buffType;
    private final long startTimestamp;
    private final int durationSeconds;

    public FoodBuff(UUID playerUuid, BuffType buffType, int durationSeconds) {
        this.playerUuid = playerUuid;
        this.buffType = buffType;
        this.startTimestamp = System.currentTimeMillis();
        this.durationSeconds = durationSeconds;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public BuffType getBuffType() {
        return buffType;
    }

    public long getStartTimestamp() {
        return startTimestamp;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public long getRemainingSeconds() {
        long elapsedSeconds = (System.currentTimeMillis() - startTimestamp) / 1000L;
        long remaining = durationSeconds - elapsedSeconds;
        return Math.max(0, remaining);
    }

    public boolean isExpired() {
        return getRemainingSeconds() <= 0;
    }
}
