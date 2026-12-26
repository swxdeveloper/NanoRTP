package me.swx.nanortp.teleport;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CooldownManager {

    public enum Type {
        NEAR, FAR, REGION
    }

    private final Map<Type, Map<UUID, Long>> expiryTimestamps = new EnumMap<>(Type.class);

    public CooldownManager() {
        for (Type type : Type.values()) {
            expiryTimestamps.put(type, new ConcurrentHashMap<>());
        }
    }

    public boolean isOnCooldown(UUID uuid, Type type) {
        return getRemainingSeconds(uuid, type) > 0;
    }

    public long getRemainingSeconds(UUID uuid, Type type) {
        Long expiresAt = expiryTimestamps.get(type).get(uuid);
        if (expiresAt == null) {
            return 0;
        }
        long remainingMillis = expiresAt - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            return 0;
        }
        return (remainingMillis / 1000L) + 1;
    }

    public void applyCooldown(UUID uuid, Type type, long seconds) {
        if (seconds <= 0) {
            return;
        }
        expiryTimestamps.get(type).put(uuid, System.currentTimeMillis() + (seconds * 1000L));
    }

    public void clear() {
        for (Map<UUID, Long> map : expiryTimestamps.values()) {
            map.clear();
        }
    }
}