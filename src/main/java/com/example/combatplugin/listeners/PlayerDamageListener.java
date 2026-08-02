package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PlayerDamageListener implements Listener {

    private final CombatService combatService;

    public PlayerDamageListener(CombatService combatService) {
        this.combatService = combatService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        // Combat starts ONLY when player damages another player directly (melee: sword, axe, fist)
        if (event.getDamager() instanceof Player attacker && event.getEntity() instanceof Player victim) {
            combatService.tagCombat(attacker, victim);
        }
    }
}
