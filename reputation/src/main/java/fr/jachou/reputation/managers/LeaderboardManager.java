package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import java.util.Comparator;
import java.util.List;

public class LeaderboardManager {
    private final ReputationPlugin plugin;
    private long cacheExpiresAt;
    private List<PlayerReputation> top = List.of();
    private List<PlayerReputation> bottom = List.of();

    public LeaderboardManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public List<PlayerReputation> getLeaderboard(boolean topList) {
        if (System.currentTimeMillis() >= cacheExpiresAt) {
            rebuild();
        }
        return topList ? top : bottom;
    }

    public void invalidate() {
        cacheExpiresAt = 0L;
    }

    private void rebuild() {
        List<PlayerReputation> all = plugin.getReputationManager().getAll().values().stream().toList();
        top = all.stream()
            .sorted(Comparator.comparingInt(PlayerReputation::getScore).reversed())
            .limit(10)
            .toList();
        bottom = all.stream()
            .sorted(Comparator.comparingInt(PlayerReputation::getScore))
            .limit(10)
            .toList();
        long seconds = Math.max(1, plugin.getConfig().getLong("reputation.leaderboard_cache_seconds", 300));
        cacheExpiresAt = System.currentTimeMillis() + seconds * 1000L;
    }
}
