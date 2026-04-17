package fr.jachou.reputation.storage;

import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ProtectedZone;
import fr.jachou.reputation.api.models.ReputationEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class YamlStorage implements StorageProvider {
    private final JavaPlugin plugin;
    private final File file;

    public YamlStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "reputation.yml");
    }

    @Override
    public Map<UUID, PlayerReputation> loadPlayers() {
        YamlConfiguration yaml = loadYaml();
        Map<UUID, PlayerReputation> players = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("players");
        if (root == null) {
            return players;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            try {
                UUID uuid = UUID.fromString(key);
                PlayerReputation reputation = new PlayerReputation(
                    uuid,
                    section.getString("name", "Unknown"),
                    section.getInt("score"),
                    section.getLong("last_decay_at", System.currentTimeMillis())
                );
                ConfigurationSection history = section.getConfigurationSection("history");
                if (history != null) {
                    List<ReputationEvent> loadedEvents = new ArrayList<>();
                    for (String entryKey : history.getKeys(false)) {
                        ConfigurationSection entry = history.getConfigurationSection(entryKey);
                        if (entry != null) {
                            loadedEvents.add(new ReputationEvent(
                                entry.getLong("timestamp"),
                                entry.getInt("delta"),
                                entry.getInt("old_score"),
                                entry.getInt("new_score"),
                                entry.getString("reason", "Unknown"),
                                entry.getString("source", "Unknown")
                            ));
                        }
                    }
                    for (int index = loadedEvents.size() - 1; index >= 0; index--) {
                        reputation.addHistory(loadedEvents.get(index));
                    }
                }
                players.put(uuid, reputation);
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Unable to load reputation for " + key + ": " + exception.getMessage());
            }
        }
        return players;
    }

    @Override
    public Map<String, ProtectedZone> loadZones() {
        YamlConfiguration yaml = loadYaml();
        Map<String, ProtectedZone> zones = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("zones");
        if (root == null) {
            return zones;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section != null) {
                zones.put(id, new ProtectedZone(
                    id,
                    section.getString("world"),
                    section.getInt("chunk_x"),
                    section.getInt("chunk_z"),
                    section.getInt("required_score")
                ));
            }
        }
        return zones;
    }

    @Override
    public void save(Map<UUID, PlayerReputation> players, Map<String, ProtectedZone> zones) throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection playerRoot = yaml.createSection("players");
        for (PlayerReputation reputation : players.values()) {
            ConfigurationSection section = playerRoot.createSection(reputation.getPlayer().toString());
            section.set("name", reputation.getPlayerName());
            section.set("score", reputation.getScore());
            section.set("last_decay_at", reputation.getLastDecayAt());
            ConfigurationSection history = section.createSection("history");
            int index = 0;
            for (ReputationEvent event : reputation.getHistory()) {
                ConfigurationSection entry = history.createSection(String.valueOf(index++));
                entry.set("timestamp", event.getTimestamp());
                entry.set("delta", event.getDelta());
                entry.set("old_score", event.getOldScore());
                entry.set("new_score", event.getNewScore());
                entry.set("reason", event.getReason());
                entry.set("source", event.getSource());
            }
        }
        ConfigurationSection zoneRoot = yaml.createSection("zones");
        for (ProtectedZone zone : zones.values()) {
            ConfigurationSection section = zoneRoot.createSection(zone.getId());
            section.set("world", zone.getWorldName());
            section.set("chunk_x", zone.getChunkX());
            section.set("chunk_z", zone.getChunkZ());
            section.set("required_score", zone.getRequiredScore());
        }
        yaml.save(file);
    }

    private YamlConfiguration loadYaml() {
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }
}
