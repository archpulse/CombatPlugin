package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final CombatService combatService;

    public PlayerQuitListener(CombatService combatService) {
        this.combatService = combatService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // If player quits during our 20-second combat window, punish them by killing them instantly
        if (combatService.isInCombat(player)) {
            player.setHealth(0.0);
            combatService.removeCombat(player);
        }
    }
}
