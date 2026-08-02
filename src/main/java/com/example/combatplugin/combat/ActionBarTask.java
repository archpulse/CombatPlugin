package com.example.combatplugin.combat;

import com.example.combatplugin.config.ConfigManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ActionBarTask extends BukkitRunnable {

    private final CombatService combatService;
    private final ConfigManager configManager;

    public ActionBarTask(CombatService combatService, ConfigManager configManager) {
        this.combatService = combatService;
        this.configManager = configManager;
    }

    @Override
    public void run() {
        Map<UUID, Integer> timers = combatService.getCombatTimers();
        if (timers.isEmpty()) return;

        Iterator<Map.Entry<UUID, Integer>> iterator = timers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            UUID playerId = entry.getKey();
            int newRemaining = entry.getValue() - 1;

            Player player = Bukkit.getPlayer(playerId);

            if (newRemaining <= 0) {
                // Combat ended! Remove from map and clear ActionBar
                iterator.remove();
                if (player != null && player.isOnline()) {
                    combatService.clearActionBar(player);
                }
            } else {
                // Update remaining seconds
                entry.setValue(newRemaining);

                if (player != null && player.isOnline() && configManager.isActionBarEnabled()) {
                    Component actionBarMessage = configManager.parseFormatted(
                            configManager.getActionBarFormat(player),
                            "time",
                            String.valueOf(newRemaining)
                    );
                    player.sendActionBar(actionBarMessage);
                }
            }
        }
    }
}

