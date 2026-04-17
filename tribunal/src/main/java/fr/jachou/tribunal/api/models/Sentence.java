package fr.jachou.tribunal.api.models;

import java.util.UUID;

public class Sentence {
    private final SentenceType type;
    private final String value;
    private final UUID judge;
    private final String judgeName;
    private final long appliedAt;
    private long expiresAt;
    private boolean pardoned;

    public Sentence(SentenceType type, String value, UUID judge, String judgeName, long appliedAt, long expiresAt) {
        this.type = type;
        this.value = value;
        this.judge = judge;
        this.judgeName = judgeName;
        this.appliedAt = appliedAt;
        this.expiresAt = expiresAt;
    }

    public SentenceType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public UUID getJudge() {
        return judge;
    }

    public String getJudgeName() {
        return judgeName;
    }

    public long getAppliedAt() {
        return appliedAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isPardoned() {
        return pardoned;
    }

    public void setPardoned(boolean pardoned) {
        this.pardoned = pardoned;
    }
}
