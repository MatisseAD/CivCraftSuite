package fr.jachou.civcraft.utils;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Map;

public class MessageUtil {
    private FileConfiguration messages;

    public MessageUtil(FileConfiguration messages) {
        this.messages = messages;
    }

    public void setMessages(FileConfiguration messages) {
        this.messages = messages;
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(format(key, placeholders));
    }

    public String format(String key, Map<String, String> placeholders) {
        String raw = messages.getString(key, key);
        String prefix = messages.getString("prefix", "");
        String value = "prefix".equals(key) ? raw : prefix + raw;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            value = value.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return ChatColor.translateAlternateColorCodes('&', value);
    }
}
