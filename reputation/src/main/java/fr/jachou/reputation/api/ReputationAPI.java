package fr.jachou.reputation.api;

import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationEvent;
import fr.jachou.reputation.api.models.ReputationTier;
import java.util.List;
import java.util.UUID;

public interface ReputationAPI {
    int getScore(UUID player);

    ReputationTier getTier(UUID player);

    boolean addPoints(UUID player, int points, String reason);

    boolean setScore(UUID player, int score);

    List<ReputationEvent> getHistory(UUID player, int limit);

    List<PlayerReputation> getLeaderboard(boolean top);

    boolean isInTier(UUID player, String tierId);
}
