package me.swx.nanortp.command;

import me.swx.nanortp.NanoRTP;
import me.swx.nanortp.config.ConfigManager;
import me.swx.nanortp.teleport.CooldownManager;
import me.swx.nanortp.teleport.TeleportManager;
import me.swx.nanortp.util.MessageUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class RTPRegionCommand implements CommandExecutor {

    private final NanoRTP plugin;
    private final ConfigManager configManager;
    private final CooldownManager cooldownManager;
    private final TeleportManager teleportManager;

    public RTPRegionCommand(NanoRTP plugin, ConfigManager configManager,
                             CooldownManager cooldownManager, TeleportManager teleportManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.cooldownManager = cooldownManager;
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(MessageUtil.color(configManager.getMessage("player-only")));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("nanortp.rtp.region")) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("no-permission")));
            return true;
        }

        if (!player.hasPermission("nanortp.bypass.cooldown")
                && cooldownManager.isOnCooldown(player.getUniqueId(), CooldownManager.Type.REGION)) {
            long remaining = cooldownManager.getRemainingSeconds(player.getUniqueId(), CooldownManager.Type.REGION);
            player.sendMessage(MessageUtil.format(configManager.getMessage("cooldown"),
                    Map.of("time", String.valueOf(remaining))));
            return true;
        }

        Player target = teleportManager.pickRandomOnlinePlayer(player, configManager.getRegionWorlds());
        if (target == null) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("no-players-online")));
            return true;
        }

        Location anchor = target.getLocation();
        World world = anchor.getWorld();

        player.sendMessage(MessageUtil.color(configManager.getMessage("teleporting")));

        Location safe = teleportManager.findRandomSafeLocation(
                world,
                anchor.getX(),
                anchor.getZ(),
                configManager.getRegionMinDistance(),
                configManager.getRegionRadius(),
                configManager.getMaxAttempts()
        );

        if (safe == null) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("no-safe-location")));
            return true;
        }

        player.teleport(safe);
        cooldownManager.applyCooldown(player.getUniqueId(), CooldownManager.Type.REGION, configManager.getCooldownSeconds());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("x", String.valueOf(safe.getBlockX()));
        placeholders.put("y", String.valueOf(safe.getBlockY()));
        placeholders.put("z", String.valueOf(safe.getBlockZ()));
        placeholders.put("world", safe.getWorld().getName());
        placeholders.put("player", target.getName());

        player.sendMessage(MessageUtil.format(configManager.getMessage("teleported-region"), placeholders));
        return true;
    }
}
