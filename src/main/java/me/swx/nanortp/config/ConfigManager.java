package me.swx.nanortp.config;

import me.swx.nanortp.NanoRTP;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final NanoRTP plugin;
    private FileConfiguration config;

    private long cooldownSeconds;
    private int maxAttempts;

    private int nearMinRadius;
    private int nearMaxRadius;
    private List<String> nearWorlds;

    private int farMinRadius;
    private int farMaxRadius;
    private List<String> farWorlds;

    private int regionRadius;
    private int regionMinDistance;
    private List<String> regionWorlds;

    public ConfigManager(NanoRTP plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        this.cooldownSeconds = config.getLong("settings.cooldown-seconds", 30);
        this.maxAttempts = config.getInt("settings.max-attempts", 20);

        this.nearMinRadius = config.getInt("near.min-radius", 300);
        this.nearMaxRadius = Math.max(nearMinRadius + 1, config.getInt("near.max-radius", 1500));
        this.nearWorlds = config.getStringList("near.enabled-worlds");

        this.farMinRadius = config.getInt("far.min-radius", 5000);
        this.farMaxRadius = Math.max(farMinRadius + 1, config.getInt("far.max-radius", 20000));
        this.farWorlds = config.getStringList("far.enabled-worlds");

        this.regionMinDistance = config.getInt("region.min-distance", 20);
        this.regionRadius = Math.max(regionMinDistance + 1, config.getInt("region.radius", 200));
        this.regionWorlds = config.getStringList("region.enabled-worlds");
    }

    public void reload() {
        load();
    }

    public String getMessage(String path) {
        String prefix = config.getString("messages.prefix", "");
        String message = config.getString("messages." + path, "");
        return prefix + message;
    }

    public long getCooldownSeconds() {
        return cooldownSeconds;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public int getNearMinRadius() {
        return nearMinRadius;
    }

    public int getNearMaxRadius() {
        return nearMaxRadius;
    }

    public List<String> getNearWorlds() {
        return nearWorlds;
    }

    public int getFarMinRadius() {
        return farMinRadius;
    }

    public int getFarMaxRadius() {
        return farMaxRadius;
    }

    public List<String> getFarWorlds() {
        return farWorlds;
    }

    public int getRegionRadius() {
        return regionRadius;
    }

    public int getRegionMinDistance() {
        return regionMinDistance;
    }

    public List<String> getRegionWorlds() {
        return regionWorlds;
    }

    public List<String> getAllEnabledWorlds() {
        List<String> all = new ArrayList<>(nearWorlds);
        for (String world : farWorlds) {
            if (!all.contains(world)) {
                all.add(world);
            }
        }
        for (String world : regionWorlds) {
            if (!all.contains(world)) {
                all.add(world);
            }
        }
        return all;
    }
}