package com.example.combatplugin;

import com.example.combatplugin.combat.ActionBarTask;
import com.example.combatplugin.combat.CombatLogXHook;
import com.example.combatplugin.combat.CombatService;
import com.example.combatplugin.config.ConfigManager;
import com.example.combatplugin.listeners.CommandListener;
import com.example.combatplugin.listeners.PlayerDamageListener;
import com.example.combatplugin.listeners.PlayerDeathListener;
import com.example.combatplugin.listeners.PlayerQuitListener;
import com.example.combatplugin.listeners.ProjectileListener;
import com.example.combatplugin.listeners.SafeZoneListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class CombatPlugin extends JavaPlugin implements CommandExecutor {

    private ConfigManager configManager;
    private CombatLogXHook combatLogXHook;
    private CombatService combatService;
    private ActionBarTask actionBarTask;

    @Override
    public void onEnable() {
        // Initialize Configuration
        this.configManager = new ConfigManager(this);

        // Initialize CombatLogX Hook & Combat Service
        this.combatLogXHook = new CombatLogXHook(getLogger());
        this.combatService = new CombatService(this, configManager, combatLogXHook);

        // Register Event Listeners
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerDamageListener(combatService), this);
        pm.registerEvents(new ProjectileListener(combatService), this);
        pm.registerEvents(new CommandListener(combatService, configManager), this);
        pm.registerEvents(new SafeZoneListener(combatService, configManager, getLogger()), this);
        pm.registerEvents(new PlayerQuitListener(combatService), this);
        pm.registerEvents(new PlayerDeathListener(combatService), this);

        // Schedule Action Bar Task (runs every 1 second / 20 ticks)
        this.actionBarTask = new ActionBarTask(combatService, configManager);
        this.actionBarTask.runTaskTimer(this, 20L, 20L);

        // Register Plugin Command
        if (getCommand("combatplugin") != null) {
            getCommand("combatplugin").setExecutor(this);
        }

        getLogger().info("CombatPlugin has been successfully enabled!");
    }

    @Override
    public void onDisable() {
        if (actionBarTask != null) {
            actionBarTask.cancel();
        }
        getLogger().info("CombatPlugin has been disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("combatplugin.admin")) {
                sender.sendMessage(sender instanceof org.bukkit.entity.Player p ? configManager.localized(p, "no-permission") : Component.text("You do not have permission to execute this command!").color(NamedTextColor.RED));
                return true;
            }

            configManager.loadConfig();
            sender.sendMessage(sender instanceof org.bukkit.entity.Player p ? configManager.localized(p, "reloaded") : Component.text("CombatPlugin configuration successfully reloaded!").color(NamedTextColor.GREEN));
            return true;
        }

        sender.sendMessage(Component.text("CombatPlugin v" + getDescription().getVersion() + " by Antigravity").color(NamedTextColor.GOLD));
        sender.sendMessage(sender instanceof org.bukkit.entity.Player p ? configManager.localized(p, "usage") : Component.text("Usage: /cp reload").color(NamedTextColor.GRAY));
        return true;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CombatService getCombatService() {
        return combatService;
    }

    public CombatLogXHook getCombatLogXHook() {
        return combatLogXHook;
    }
}

