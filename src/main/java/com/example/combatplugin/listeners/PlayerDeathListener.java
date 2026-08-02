package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {

    private final CombatService combatService;

    public PlayerDeathListener(CombatService combatService) {
        this.combatService = combatService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();

        // Remove the dead player from combat immediately
        combatService.removeCombat(victim);

        // Remove the killer from combat immediately as the fight is over
        Player killer = victim.getKiller();
        if (killer != null) {
            combatService.removeCombat(killer);
        }
    }
}
