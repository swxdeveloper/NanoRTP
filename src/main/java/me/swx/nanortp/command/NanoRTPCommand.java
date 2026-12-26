package me.swx.nanortp.command;

import me.swx.nanortp.config.ConfigManager;
import me.swx.nanortp.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class NanoRTPCommand implements CommandExecutor {

    private final ConfigManager configManager;

    public NanoRTPCommand(ConfigManager configManager) {
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("nanortp.admin")) {
            sender.sendMessage(MessageUtil.color(configManager.getMessage("no-permission")));
            return true;
        }

        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(MessageUtil.color("&7Использование: &f/nanortp reload"));
            return true;
        }

        configManager.reload();
        sender.sendMessage(MessageUtil.color(configManager.getMessage("reload")));
        return true;
    }
}
