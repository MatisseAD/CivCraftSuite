package fr.jachou.reputation.api.models;

public class ReputationEvent {
    private final long timestamp;
    private final int delta;
    private final int oldScore;
    private final int newScore;
    private final String reason;
    private final String source;

    public ReputationEvent(long timestamp, int delta, int oldScore, int newScore, String reason, String source) {
        this.timestamp = timestamp;
        this.delta = delta;
        this.oldScore = oldScore;
        this.newScore = newScore;
        this.reason = reason;
        this.source = source;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getDelta() {
        return delta;
    }

    public int getOldScore() {
        return oldScore;
    }

    public int getNewScore() {
        return newScore;
    }

    public String getReason() {
        return reason;
    }

    public String getSource() {
        return source;
    }
}
