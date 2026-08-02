package com.example.combatplugin.listeners;

import com.example.combatplugin.combat.CombatService;
import com.example.combatplugin.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;

public class CommandListener implements Listener {

    private final CombatService combatService;
    private final ConfigManager configManager;

    public CommandListener(CombatService combatService, ConfigManager configManager) {
        this.combatService = combatService;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();

        if (!combatService.isInCombat(player)) {
            return;
        }

        if (player.hasPermission("combatplugin.bypass.commands")) {
            return;
        }

        if (configManager.isBlockAllCommands()) {
            String fullCommand = event.getMessage().toLowerCase();
            List<String> whitelist = configManager.getCommandWhitelist();

            for (String allowed : whitelist) {
                if (fullCommand.startsWith(allowed.toLowerCase())) {
                    return; // Command is allowed
                }
            }

            // Block command execution
            event.setCancelled(true);
            player.sendMessage(configManager.getCommandBlockedMessage(player));

            if (configManager.isDebug()) {
                Bukkit.getLogger().info(String.format(
                    "[CombatPlugin DEBUG] Blocked command '%s' for player '%s' during combat.",
                    event.getMessage(), player.getName()
                ));
            }
        }
    }
}

