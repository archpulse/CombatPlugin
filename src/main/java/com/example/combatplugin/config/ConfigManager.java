package com.example.combatplugin.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class ConfigManager {

    private final JavaPlugin plugin;
    private final MiniMessage miniMessage;
    private Localization localization;

    private boolean debug;
    private int combatTimerSeconds;
    private boolean actionBarEnabled;
    private String actionBarFormat;
    private boolean blockAllCommands;
    private List<String> commandWhitelist;
    private String commandBlockedMessageRaw;
    private Component commandBlockedMessage;
    private boolean pushbackEnabled;
    private double pushbackForce;
    private double pushbackUpward;
    private String pushbackMessageRaw;
    private Component pushbackMessage;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        loadConfig();
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.localization = new Localization(plugin);
        this.debug = config.getBoolean("debug", false);
        this.combatTimerSeconds = config.getInt("combat-timer-seconds", 20);
        this.actionBarEnabled = config.getBoolean("actionbar.enabled", true);
        this.actionBarFormat = config.getString("actionbar.text", "<red><bold>Combat</bold> - <yellow>{time}s</yellow>");

        this.blockAllCommands = config.getBoolean("commands.block-all", true);
        this.commandWhitelist = config.getStringList("commands.whitelist");
        this.commandBlockedMessageRaw = config.getString("commands.blocked-message", "<red>You cannot use commands while in combat!</red>");
        this.commandBlockedMessage = miniMessage.deserialize(commandBlockedMessageRaw);

        this.pushbackEnabled = config.getBoolean("safezone.pushback-enabled", true);
        this.pushbackForce = config.getDouble("safezone.pushback-force", 1.2);
        this.pushbackUpward = config.getDouble("safezone.pushback-upward", 0.3);
        this.pushbackMessageRaw = config.getString("safezone.pushback-message", "<red>You cannot enter a safe zone while in combat!</red>");
        this.pushbackMessage = miniMessage.deserialize(pushbackMessageRaw);
    }

    public String getActionBarFormat(org.bukkit.entity.Player player) { return localization.format(player, "combat-actionbar", "time", "{time}"); }

    public Component getCommandBlockedMessage(org.bukkit.entity.Player player) { return localization.component(player, "command-blocked"); }
    public Component getPushbackMessage(org.bukkit.entity.Player player) { return localization.component(player, "safezone-blocked"); }

    public Component localized(org.bukkit.entity.Player player, String key) { return localization.component(player, key); }

    public Component parseFormatted(String template, String placeholder, String value) {
        String replaced = template.replace("{" + placeholder + "}", value);
        return miniMessage.deserialize(replaced);
    }

    public boolean isDebug() {
        return debug;
    }

    public int getCombatTimerSeconds() {
        return combatTimerSeconds;
    }

    public boolean isActionBarEnabled() {
        return actionBarEnabled;
    }

    public String getActionBarFormat() {
        return actionBarFormat;
    }

    public boolean isBlockAllCommands() {
        return blockAllCommands;
    }

    public List<String> getCommandWhitelist() {
        return commandWhitelist;
    }

    public Component getCommandBlockedMessage() {
        return commandBlockedMessage;
    }

    public boolean isPushbackEnabled() {
        return pushbackEnabled;
    }

    public double getPushbackForce() {
        return pushbackForce;
    }

    public double getPushbackUpward() {
        return pushbackUpward;
    }

    public Component getPushbackMessage() {
        return pushbackMessage;
    }
}



