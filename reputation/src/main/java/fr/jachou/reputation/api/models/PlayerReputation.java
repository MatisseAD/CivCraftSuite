package fr.jachou.reputation.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class PlayerReputation {
    private final UUID player;
    private String playerName;
    private int score;
    private long lastDecayAt;
    private final List<ReputationEvent> history = new ArrayList<>();

    public PlayerReputation(UUID player, String playerName, int score, long lastDecayAt) {
        this.player = player;
        this.playerName = playerName;
        this.score = score;
        this.lastDecayAt = lastDecayAt;
    }

    public UUID getPlayer() {
        return player;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getLastDecayAt() {
        return lastDecayAt;
    }

    public void setLastDecayAt(long lastDecayAt) {
        this.lastDecayAt = lastDecayAt;
    }

    public void addHistory(ReputationEvent event) {
        history.add(0, event);
        while (history.size() > 100) {
            history.remove(history.size() - 1);
        }
    }

    public void clearHistory() {
        history.clear();
    }

    public List<ReputationEvent> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
