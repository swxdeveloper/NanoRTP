package me.swx.nanortp;

import me.swx.nanortp.command.NanoRTPCommand;
import me.swx.nanortp.command.RTPCommand;
import me.swx.nanortp.command.RTPFarCommand;
import me.swx.nanortp.command.RTPRegionCommand;
import me.swx.nanortp.config.ConfigManager;
import me.swx.nanortp.teleport.CooldownManager;
import me.swx.nanortp.teleport.TeleportManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class NanoRTP extends JavaPlugin {

    private static NanoRTP instance;

    private ConfigManager configManager;
    private CooldownManager cooldownManager;
    private TeleportManager teleportManager;

    @Override
    public void onEnable() {
        long start = System.currentTimeMillis();
        instance = this;

        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.cooldownManager = new CooldownManager();
        this.teleportManager = new TeleportManager(this);

        registerCommands();

        long time = System.currentTimeMillis() - start;
        logBanner(true, time);
    }

    @Override
    public void onDisable() {
        if (cooldownManager != null) {
            cooldownManager.clear();
        }
        instance = null;
        logBanner(false, 0);
    }

    private void logBanner(boolean enable, long time) {
        CommandSender console = Bukkit.getConsoleSender();
        String r = ChatColor.RESET.toString();

        ChatColor[] gradient = {
                ChatColor.GREEN,
                ChatColor.GREEN,
                ChatColor.DARK_AQUA,
                ChatColor.AQUA,
                ChatColor.AQUA,
                ChatColor.DARK_AQUA,
                ChatColor.BLUE
        };

        console.sendMessage("");
        console.sendMessage(gradLine("  ╭─────────────────────────────────╮", gradient));
        console.sendMessage(gradLine("  │", gradient) + ChatColor.WHITE + "           N a n o R T P           "
                + gradLine("│", gradient));
        console.sendMessage(gradLine("  ├─────────────────────────────────┤", gradient));

        if (enable) {
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.GREEN + "● " + ChatColor.WHITE + "Status   "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.GREEN + "Enabled              "
                    + gradLine("│", gradient));
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.WHITE + "  Version  "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.AQUA + pad(getDescription().getVersion(), 18)
                    + gradLine("│", gradient));
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.WHITE + "  Author   "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.AQUA + pad(String.join(", ", getDescription().getAuthors()), 18)
                    + gradLine("│", gradient));
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.WHITE + "  Load     "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.AQUA + pad(time + " ms", 18)
                    + gradLine("│", gradient));
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.WHITE + "  Server   "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.AQUA + pad(shortServer(), 18)
                    + gradLine("│", gradient));
        } else {
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.RED + "● " + ChatColor.WHITE + "Status   "
                    + ChatColor.DARK_GRAY + "» " + ChatColor.RED + "Disabled             "
                    + gradLine("│", gradient));
            console.sendMessage(gradLine("  │ ", gradient)
                    + ChatColor.GRAY + "  Cooldowns cleared                "
                    + gradLine("│", gradient));
        }

        console.sendMessage(gradLine("  ╰─────────────────────────────────╯", gradient) + r);
        console.sendMessage("");
    }

    private String gradLine(String text, ChatColor[] colors) {
        StringBuilder sb = new StringBuilder();
        int len = text.length();
        for (int i = 0; i < len; i++) {
            int idx = (int) ((double) i / Math.max(1, len - 1) * (colors.length - 1));
            sb.append(colors[idx]).append(text.charAt(i));
        }
        return sb.toString();
    }

    private String pad(String text, int length) {
        if (text == null) text = "";
        if (text.length() > length) {
            return text.substring(0, length - 1) + "…";
        }
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private String shortServer() {
        String ver = Bukkit.getBukkitVersion();
        int dash = ver.indexOf('-');
        return dash > 0 ? ver.substring(0, dash) : ver;
    }

    private void registerCommands() {
        getCommand("rtp").setExecutor(new RTPCommand(this, configManager, cooldownManager, teleportManager));
        getCommand("rtpfar").setExecutor(new RTPFarCommand(this, configManager, cooldownManager, teleportManager));
        getCommand("rtpregion").setExecutor(new RTPRegionCommand(this, configManager, cooldownManager, teleportManager));
        getCommand("nanortp").setExecutor(new NanoRTPCommand(configManager));
    }

    public static NanoRTP getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }
}