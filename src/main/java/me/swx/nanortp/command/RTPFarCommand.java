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

public class RTPFarCommand implements CommandExecutor {

    private final NanoRTP plugin;
    private final ConfigManager configManager;
    private final CooldownManager cooldownManager;
    private final TeleportManager teleportManager;

    public RTPFarCommand(NanoRTP plugin, ConfigManager configManager,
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

        if (!player.hasPermission("nanortp.rtp.far")) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("no-permission")));
            return true;
        }

        if (!player.hasPermission("nanortp.bypass.cooldown")
                && cooldownManager.isOnCooldown(player.getUniqueId(), CooldownManager.Type.FAR)) {
            long remaining = cooldownManager.getRemainingSeconds(player.getUniqueId(), CooldownManager.Type.FAR);
            player.sendMessage(MessageUtil.format(configManager.getMessage("cooldown"),
                    Map.of("time", String.valueOf(remaining))));
            return true;
        }

        World world = plugin.getServer().getWorld("world");
        if (world == null) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("invalid-world")));
            return true;
        }

        player.sendMessage(MessageUtil.color(configManager.getMessage("teleporting")));

        Location target = teleportManager.findRandomSafeLocation(
                world,
                world.getSpawnLocation().getX(),
                world.getSpawnLocation().getZ(),
                configManager.getFarMinRadius(),
                configManager.getFarMaxRadius(),
                configManager.getMaxAttempts()
        );

        if (target == null) {
            player.sendMessage(MessageUtil.color(configManager.getMessage("no-safe-location")));
            return true;
        }

        player.teleport(target);
        cooldownManager.applyCooldown(player.getUniqueId(), CooldownManager.Type.FAR, configManager.getCooldownSeconds());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("x", String.valueOf(target.getBlockX()));
        placeholders.put("y", String.valueOf(target.getBlockY()));
        placeholders.put("z", String.valueOf(target.getBlockZ()));
        placeholders.put("world", target.getWorld().getName());

        player.sendMessage(MessageUtil.format(configManager.getMessage("teleported"), placeholders));
        return true;
    }
}