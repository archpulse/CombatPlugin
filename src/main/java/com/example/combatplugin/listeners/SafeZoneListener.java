package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import com.example.combatplugin.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

import java.lang.reflect.Method;
import java.util.logging.Logger;

public class SafeZoneListener implements Listener {

    private final CombatService combatService;
    private final ConfigManager configManager;
    private final Logger logger;
    private final boolean worldGuardPresent;

    public SafeZoneListener(CombatService combatService, ConfigManager configManager, Logger logger) {
        this.combatService = combatService;
        this.configManager = configManager;
        this.logger = logger;
        
        Plugin wg = Bukkit.getPluginManager().getPlugin("WorldGuard");
        this.worldGuardPresent = (wg != null && wg.isEnabled());
        
        if (this.worldGuardPresent) {
            logger.info("WorldGuard found! Safe Zone protection activated.");
        } else {
            logger.info("WorldGuard not detected. Safe Zone region pushback is disabled (soft-dependency).");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!configManager.isPushbackEnabled()) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ())) {
            return;
        }

        Player player = event.getPlayer();
        if (!combatService.isInCombat(player)) {
            return;
        }

        // Check if destination location is in a Safe Zone
        if (isSafeZone(to)) {
            pushBackPlayer(player, from, to);
            player.sendMessage(configManager.getPushbackMessage(player));

            if (configManager.isDebug()) {
                logger.info(String.format(
                    "[CombatPlugin DEBUG] Pushed player '%s' back from Safe Zone location (%d, %d, %d).",
                    player.getName(), to.getBlockX(), to.getBlockY(), to.getBlockZ()
                ));
            }
        }
    }

    private void pushBackPlayer(Player player, Location from, Location to) {
        Vector direction = from.toVector().subtract(to.toVector());
        if (direction.lengthSquared() == 0) {
            direction = player.getLocation().getDirection().multiply(-1);
        }
        direction.setY(0).normalize();

        double force = configManager.getPushbackForce();
        double upward = configManager.getPushbackUpward();

        Vector pushbackVelocity = direction.multiply(force).setY(upward);
        player.setVelocity(pushbackVelocity);
    }

    private boolean isSafeZone(Location loc) {
        if (!worldGuardPresent) {
            return false;
        }
        return checkWorldGuardSafeZone(loc);
    }

    private boolean checkWorldGuardSafeZone(Location loc) {
        try {
            Class<?> worldGuardClass = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object instance = worldGuardClass.getMethod("getInstance").invoke(null);
            Object platform = worldGuardClass.getMethod("getPlatform").invoke(instance);
            Object regionContainer = platform.getClass().getMethod("getRegionContainer").invoke(platform);

            Class<?> bukkitAdapterClass = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Object world = bukkitAdapterClass.getMethod("adapt", org.bukkit.World.class).invoke(null, loc.getWorld());
            Object location = bukkitAdapterClass.getMethod("adapt", Location.class).invoke(null, loc);

            Object query = regionContainer.getClass().getMethod("createQuery").invoke(regionContainer);

            Class<?> flagsClass = Class.forName("com.sk89q.worldguard.protection.flags.Flags");
            Object pvpFlag = flagsClass.getField("PVP").get(null);

            Method testStateMethod = query.getClass().getMethod("testState",
                    Class.forName("com.sk89q.worldedit.util.Location"),
                    Class.forName("com.sk89q.worldguard.protection.association.RegionAssociable"),
                    Class.forName("com.sk89q.worldguard.protection.flags.StateFlag")
            );

            Object result = testStateMethod.invoke(query, location, null, new Object[]{pvpFlag});
            if (result != null) {
                return "DENY".equalsIgnoreCase(result.toString());
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}

