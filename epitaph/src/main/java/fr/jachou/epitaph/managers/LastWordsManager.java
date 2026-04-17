package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.models.LastWords;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LastWordsManager {
    private final JavaPlugin plugin;
    private final Map<UUID, LastWords> lastMessages = new ConcurrentHashMap<>();

    public LastWordsManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void record(UUID playerId, String message) {
        if (!plugin.getConfig().getBoolean("epitaph.last_words_enabled", true)) {
            return;
        }
        if (message == null || message.isBlank()) {
            return;
        }
        lastMessages.put(playerId, new LastWords(message, Instant.now()));
    }

    public Optional<LastWords> getRecent(UUID playerId) {
        LastWords words = lastMessages.get(playerId);
        if (words == null) {
            return Optional.empty();
        }
        long windowSeconds = plugin.getConfig().getLong("epitaph.last_words_window_seconds", 60L);
        if (Duration.between(words.getSpokenAt(), Instant.now()).getSeconds() > windowSeconds) {
            return Optional.empty();
        }
        return Optional.of(words);
    }
}
