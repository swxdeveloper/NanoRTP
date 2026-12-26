package me.swx.nanortp.teleport;

import me.swx.nanortp.NanoRTP;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class TeleportManager {

    private static final Set<Material> UNSAFE_GROUND = EnumSet.of(
            Material.LAVA,
            Material.WATER,
            Material.CACTUS,
            Material.MAGMA_BLOCK,
            Material.FIRE,
            Material.AIR,
            Material.CAVE_AIR,
            Material.VOID_AIR
    );

    private final NanoRTP plugin;
    private final Random random = new Random();

    public TeleportManager(NanoRTP plugin) {
        this.plugin = plugin;
    }

    public Location findRandomSafeLocation(World world, double centerX, double centerZ,
                                           int minRadius, int maxRadius, int maxAttempts) {
        if (world == null) {
            return null;
        }

        int span = Math.max(1, maxRadius - minRadius);

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int radius = minRadius + random.nextInt(span);

            int x = (int) Math.round(centerX + Math.cos(angle) * radius);
            int z = (int) Math.round(centerZ + Math.sin(angle) * radius);

            Location safe = scanColumnForSafeSpot(world, x, z);
            if (safe != null) {
                return safe;
            }
        }
        return null;
    }

    private Location scanColumnForSafeSpot(World world, int x, int z) {
        int topY = world.getEnvironment() == World.Environment.NETHER
                ? 123
                : world.getMaxHeight() - 2;
        int bottomY = 1;

        for (int y = topY; y >= bottomY; y--) {
            Block ground = world.getBlockAt(x, y, z);
            if (!isSafeGround(ground.getType())) {
                continue;
            }

            Block feet = world.getBlockAt(x, y + 1, z);
            Block head = world.getBlockAt(x, y + 2, z);
            if (isPassable(feet.getType()) && isPassable(head.getType())) {
                return new Location(world, x + 0.5, y + 1, z + 0.5);
            }
        }
        return null;
    }

    private boolean isSafeGround(Material material) {
        if (UNSAFE_GROUND.contains(material)) {
            return false;
        }
        return material.isSolid();
    }

    private boolean isPassable(Material material) {
        return material == Material.AIR
                || material == Material.CAVE_AIR
                || material == Material.VOID_AIR;
    }

    public World pickRandomWorld(List<String> worldNames) {
        if (worldNames == null || worldNames.isEmpty()) {
            return null;
        }
        List<World> resolved = new ArrayList<>();
        for (String name : worldNames) {
            World world = plugin.getServer().getWorld(name);
            if (world != null) {
                resolved.add(world);
            }
        }
        if (resolved.isEmpty()) {
            return null;
        }
        return resolved.get(random.nextInt(resolved.size()));
    }

    public Player pickRandomOnlinePlayer(Player exclude, List<String> allowedWorlds) {
        List<Player> candidates = new ArrayList<>();
        for (Player online : plugin.getServer().getOnlinePlayers()) {
            if (online.equals(exclude)) {
                continue;
            }
            if (allowedWorlds != null && !allowedWorlds.isEmpty()
                    && !allowedWorlds.contains(online.getWorld().getName())) {
                continue;
            }
            candidates.add(online);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }
}