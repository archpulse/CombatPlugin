package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ProjectileListener implements Listener {

    private final CombatService combatService;

    public ProjectileListener(CombatService combatService) {
        this.combatService = combatService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileHit(EntityDamageByEntityEvent event) {
        // Victim must be a player
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        // 1. Generic Projectile check (Bow, Crossbow, Trident, Snowball, Egg, EnderPearl, SplashPotion, WindCharge, etc.)
        if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player shooter) {
                combatService.tagCombat(shooter, victim);
            }
        }
        // 2. AreaEffectCloud check (Lingering Potions)
        else if (event.getDamager() instanceof AreaEffectCloud cloud) {
            if (cloud.getSource() instanceof Player shooter) {
                combatService.tagCombat(shooter, victim);
            }
        }
    }
}
