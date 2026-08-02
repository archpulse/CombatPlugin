package com.example.combatplugin.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Localization {
    private final YamlConfiguration messages; private final MiniMessage mini = MiniMessage.miniMessage(); private final String setting;
    public Localization(org.bukkit.plugin.java.JavaPlugin plugin) {
        setting = plugin.getConfig().getString("language", "auto").toLowerCase();
        YamlConfiguration loaded = new YamlConfiguration();
        try (InputStream in = plugin.getResource("messages.yml")) { if (in != null) loaded = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)); } catch (Exception ignored) { }
        messages = loaded;
    }
    public Component component(Player player, String key) { return mini.deserialize(text(player, key)); }
    public String text(Player player, String key) { String lang = setting.equals("auto") ? detect(player == null ? "en_us" : player.getLocale()) : setting; String value = messages.getString(lang + "." + key, messages.getString("en." + key, "")); return value; }
    public String format(Player player, String key, String placeholder, String value) { return text(player, key).replace("{" + placeholder + "}", value); }
    private String detect(String locale) { String l=locale.toLowerCase(); if(l.startsWith("ru"))return "ru";if(l.startsWith("uk"))return "uk";if(l.startsWith("es"))return "es";if(l.startsWith("de"))return "de";if(l.startsWith("fr"))return "fr";if(l.startsWith("pt"))return "pt";if(l.startsWith("zh"))return "zh";if(l.startsWith("ja"))return "ja";if(l.startsWith("ko"))return "ko";return "en"; }
}
