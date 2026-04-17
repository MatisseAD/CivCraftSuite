package fr.jachou.reputation.api;

import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationEvent;
import fr.jachou.reputation.api.models.ReputationTier;
import fr.jachou.reputation.managers.LeaderboardManager;
import fr.jachou.reputation.managers.ReputationManager;
import java.util.List;
import java.util.UUID;

public class DefaultReputationAPI implements ReputationAPI {
    private final ReputationManager reputationManager;
    private final LeaderboardManager leaderboardManager;

    public DefaultReputationAPI(ReputationManager reputationManager, LeaderboardManager leaderboardManager) {
        this.reputationManager = reputationManager;
        this.leaderboardManager = leaderboardManager;
    }

    @Override
    public int getScore(UUID player) {
        return reputationManager.getOrCreate(player, null).getScore();
    }

    @Override
    public ReputationTier getTier(UUID player) {
        return reputationManager.getTier(player);
    }

    @Override
    public boolean addPoints(UUID player, int points, String reason) {
        return reputationManager.addPoints(player, null, points, reason, "API");
    }

    @Override
    public boolean setScore(UUID player, int score) {
        return reputationManager.setScore(player, null, score, "Set by API", "API");
    }

    @Override
    public List<ReputationEvent> getHistory(UUID player, int limit) {
        return reputationManager.getHistory(player, limit);
    }

    @Override
    public List<PlayerReputation> getLeaderboard(boolean top) {
        return leaderboardManager.getLeaderboard(top);
    }

    @Override
    public boolean isInTier(UUID player, String tierId) {
        ReputationTier tier = getTier(player);
        return tier != null && tier.getId().equalsIgnoreCase(tierId);
    }
}
