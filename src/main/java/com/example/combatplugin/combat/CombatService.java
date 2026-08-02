package com.example.combatplugin.combat;

import com.example.combatplugin.config.ConfigManager;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatService {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final CombatLogXHook combatLogXHook;

    // Stores player UUID mapped to remaining combat seconds
    private final Map<UUID, Integer> combatTimers = new ConcurrentHashMap<>();

    public CombatService(JavaPlugin plugin, ConfigManager configManager, CombatLogXHook combatLogXHook) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.combatLogXHook = combatLogXHook;
    }

    /**
     * Triggers or resets combat state for both attacker and victim.
     */
    public void tagCombat(Player attacker, Player victim) {
        if (attacker == null || victim == null) return;
        if (attacker.getUniqueId().equals(victim.getUniqueId())) return; // Ignore self damage

        int duration = configManager.getCombatTimerSeconds();

        // Tag or reset timer back to 20 seconds on hit
        combatTimers.put(attacker.getUniqueId(), duration);
        combatTimers.put(victim.getUniqueId(), duration);

        // Send action bar immediately on hit (20s)
        sendActionBarNow(attacker, duration);
        sendActionBarNow(victim, duration);

        if (configManager.isDebug()) {
            plugin.getLogger().info(String.format(
                "[DEBUG] Combat tagged/reset between '%s' and '%s' (%ds).",
                attacker.getName(), victim.getName(), duration
            ));
        }

        // Forward tag to CombatLogX if available
        if (combatLogXHook.isEnabled()) {
            combatLogXHook.tag(attacker, victim);
            combatLogXHook.tag(victim, attacker);
        }
    }

    public void sendActionBarNow(Player player, int seconds) {
        if (player != null && player.isOnline() && configManager.isActionBarEnabled()) {
            Component actionBarMessage = configManager.parseFormatted(
                    configManager.getActionBarFormat(player),
                    "time",
                    String.valueOf(seconds)
            );
            player.sendActionBar(actionBarMessage);
        }
    }

    public void clearActionBar(Player player) {
        if (player != null && player.isOnline()) {
            player.sendActionBar(Component.empty());
        }
    }

    public boolean isInCombat(Player player) {
        if (player == null) return false;
        Integer remaining = combatTimers.get(player.getUniqueId());
        return remaining != null && remaining > 0;
    }

    public int getRemainingSeconds(Player player) {
        if (player == null) return 0;
        return combatTimers.getOrDefault(player.getUniqueId(), 0);
    }

    public void removeCombat(Player player) {
        if (player == null) return;
        combatTimers.remove(player.getUniqueId());
        clearActionBar(player);
        if (configManager.isDebug()) {
            plugin.getLogger().info("[DEBUG] Removed player '" + player.getName() + "' from combat.");
        }
        if (combatLogXHook.isEnabled()) {
            combatLogXHook.untag(player);
        }
    }

    public Map<UUID, Integer> getCombatTimers() {
        return combatTimers;
    }
}

