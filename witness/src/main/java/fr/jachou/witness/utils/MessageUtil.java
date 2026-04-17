package fr.jachou.witness.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class MessageUtil {
    private final JavaPlugin plugin;
    private FileConfiguration messages;

    public MessageUtil(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "crime-messages.yml");
        if (!file.exists()) {
            plugin.saveResource("crime-messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(file);
    }

    public void send(CommandSender sender, String path) {
        send(sender, path, Collections.emptyMap());
    }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        Object raw = messages.get(path);
        if (raw instanceof List<?>) {
            for (String line : getList(path, placeholders)) {
                sender.sendMessage(line);
            }
            return;
        }
        sender.sendMessage(get(path, placeholders));
    }

    public String get(String path) {
        return get(path, Collections.emptyMap());
    }

    public String get(String path, Map<String, String> placeholders) {
        return color(apply(messages.getString("prefix", "") + messages.getString(path, path), placeholders));
    }

    public String raw(String path, Map<String, String> placeholders) {
        return color(apply(messages.getString(path, path), placeholders));
    }

    public List<String> getList(String path, Map<String, String> placeholders) {
        List<String> lines = new ArrayList<>();
        for (String line : messages.getStringList(path)) {
            lines.add(color(apply(line, placeholders)));
        }
        return lines;
    }

    private String apply(String value, Map<String, String> placeholders) {
        String result = value;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    private String color(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }
}
