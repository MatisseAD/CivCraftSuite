package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.events.ReputationChangeEvent;
import fr.jachou.reputation.api.events.TierChangeEvent;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationEvent;
import fr.jachou.reputation.api.models.ReputationTier;
import fr.jachou.reputation.storage.StorageProvider;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public class ReputationManager {
    private final ReputationPlugin plugin;
    private final StorageProvider storage;
    private final Map<UUID, PlayerReputation> players = new ConcurrentHashMap<>();

    public ReputationManager(ReputationPlugin plugin, StorageProvider storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load() {
        players.clear();
        players.putAll(storage.loadPlayers());
    }

    public void save() {
        try {
            storage.save(new HashMap<>(players), plugin.getZoneManager().getZones());
        } catch (IOException exception) {
            plugin.getLogger().severe("Unable to save reputation.yml: " + exception.getMessage());
        }
    }

    public PlayerReputation getOrCreate(UUID player, String name) {
        return players.computeIfAbsent(player, ignored -> new PlayerReputation(
            player,
            resolveName(player, name),
            clamp(plugin.getConfig().getInt("reputation.starting_score", 0)),
            System.currentTimeMillis()
        ));
    }

    public boolean addPoints(UUID player, String name, int points, String reason, String source) {
        if (points < 0 && hasImmunity(player)) {
            return false;
        }
        PlayerReputation reputation = getOrCreate(player, name);
        int oldScore = reputation.getScore();
        int requestedScore = clamp(oldScore + points);
        return applyScore(reputation, requestedScore, requestedScore - oldScore, reason, source);
    }

    public boolean setScore(UUID player, String name, int score, String reason, String source) {
        PlayerReputation reputation = getOrCreate(player, name);
        int oldScore = reputation.getScore();
        int requestedScore = clamp(score);
        return applyScore(reputation, requestedScore, requestedScore - oldScore, reason, source);
    }

    public void reset(UUID player, String name) {
        PlayerReputation reputation = getOrCreate(player, name);
        reputation.setScore(clamp(plugin.getConfig().getInt("reputation.starting_score", 0)));
        reputation.clearHistory();
        reputation.setLastDecayAt(System.currentTimeMillis());
        save();
        plugin.getNametagManager().update(player);
    }

    public ReputationTier getTier(UUID player) {
        return plugin.getTierManager().getTier(getOrCreate(player, null).getScore());
    }

    public List<ReputationEvent> getHistory(UUID player, int limit) {
        return getOrCreate(player, null).getHistory().stream().limit(Math.max(0, limit)).toList();
    }

    public Map<UUID, PlayerReputation> getAll() {
        return Map.copyOf(players);
    }

    public int clamp(int score) {
        int min = plugin.getConfig().getInt("reputation.min_score", -100);
        int max = plugin.getConfig().getInt("reputation.max_score", 100);
        return Math.max(min, Math.min(max, score));
    }

    private boolean applyScore(PlayerReputation reputation, int requestedScore, int requestedDelta, String reason, String source) {
        int oldScore = reputation.getScore();
        ReputationTier oldTier = plugin.getTierManager().getTier(oldScore);
        ReputationChangeEvent event = new ReputationChangeEvent(reputation.getPlayer(), oldScore, requestedScore, requestedDelta, reason, source);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        int newScore = clamp(event.getNewScore());
        int delta = newScore - oldScore;
        if (delta == 0 && oldScore == newScore) {
            return false;
        }
        reputation.setScore(newScore);
        reputation.addHistory(new ReputationEvent(System.currentTimeMillis(), delta, oldScore, newScore, reason, source));
        ReputationTier newTier = plugin.getTierManager().getTier(newScore);
        if (!oldTier.getId().equals(newTier.getId())) {
            TierChangeEvent.Direction direction = newTier.getMinScore() > oldTier.getMinScore()
                ? TierChangeEvent.Direction.UP
                : TierChangeEvent.Direction.DOWN;
            TierChangeEvent tierEvent = new TierChangeEvent(reputation.getPlayer(), oldTier, newTier, direction);
            Bukkit.getPluginManager().callEvent(tierEvent);
            if (!tierEvent.isCancelled()) {
                plugin.getEffectManager().playTierChange(reputation.getPlayer(), newTier);
                Player player = Bukkit.getPlayer(reputation.getPlayer());
                if (player != null) {
                    plugin.getMessages().send(player, "tier.changed", Map.of("tier", newTier.getDisplayName()));
                }
                plugin.getIntegrationManager().onTierChanged(reputation, oldTier, newTier);
            }
        }
        save();
        plugin.getLeaderboardManager().invalidate();
        plugin.getNametagManager().update(reputation.getPlayer());
        plugin.getSignManager().refreshAllLoaded();
        return true;
    }

    private boolean hasImmunity(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        return player != null && player.hasPermission("reputation.immune");
    }

    private String resolveName(UUID player, String name) {
        if (name != null && !name.isBlank()) {
            return name;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player);
        return offlinePlayer.getName() == null ? player.toString() : offlinePlayer.getName();
    }
}
