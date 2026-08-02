package com.example.combatplugin.combat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.logging.Logger;

public class CombatLogXHook {

    private final Logger logger;
    private boolean enabled = false;
    private Object combatLogXPlugin = null;
    private Object combatManager = null;
    private Method tagMethod = null;
    private Method untagMethod = null;
    private Method isInCombatMethod = null;

    public CombatLogXHook(Logger logger) {
        this.logger = logger;
        setupHook();
    }

    private void setupHook() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("CombatLogX");
        if (plugin != null && plugin.isEnabled()) {
            try {
                this.combatLogXPlugin = plugin;
                // Attempt to call CombatLogX API / CombatManager getter via reflection
                Method getCombatManagerMethod = plugin.getClass().getMethod("getCombatManager");
                this.combatManager = getCombatManagerMethod.invoke(plugin);

                if (this.combatManager != null) {
                    Class<?> managerClass = this.combatManager.getClass();
                    for (Method m : managerClass.getMethods()) {
                        if (m.getName().equals("tag") && m.getParameterCount() == 2) {
                            if (m.getParameterTypes()[0].equals(Player.class) && m.getParameterTypes()[1].equals(Player.class)) {
                                this.tagMethod = m;
                            }
                        } else if (m.getName().equals("untag") && m.getParameterCount() == 1) {
                            if (m.getParameterTypes()[0].equals(Player.class)) {
                                this.untagMethod = m;
                            }
                        } else if (m.getName().equals("isInCombat") && m.getParameterCount() == 1) {
                            if (m.getParameterTypes()[0].equals(Player.class)) {
                                this.isInCombatMethod = m;
                            }
                        }
                    }
                }

                this.enabled = true;
                logger.info("Successfully hooked into CombatLogX API!");
            } catch (Exception e) {
                logger.warning("CombatLogX plugin found, but failed to hook into API via reflection: " + e.getMessage());
                this.enabled = false;
            }
        } else {
            logger.info("CombatLogX plugin not found. Running standalone combat management.");
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void tag(Player player, Player target) {
        if (!enabled || combatManager == null || tagMethod == null) return;
        try {
            tagMethod.invoke(combatManager, player, target);
        } catch (Exception e) {
            logger.fine("Failed to tag player via CombatLogX: " + e.getMessage());
        }
    }

    public void untag(Player player) {
        if (!enabled || combatManager == null || untagMethod == null) return;
        try {
            untagMethod.invoke(combatManager, player);
        } catch (Exception e) {
            logger.fine("Failed to untag player via CombatLogX: " + e.getMessage());
        }
    }

    public boolean isInCombatLogXCombat(Player player) {
        if (!enabled || combatManager == null || isInCombatMethod == null) return false;
        try {
            Object result = isInCombatMethod.invoke(combatManager, player);
            return result instanceof Boolean && (Boolean) result;
        } catch (Exception e) {
            return false;
        }
    }
}
