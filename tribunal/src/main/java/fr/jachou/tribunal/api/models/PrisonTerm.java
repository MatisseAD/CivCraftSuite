package fr.jachou.tribunal.api.models;

import java.util.UUID;

public class PrisonTerm {
    private final UUID player;
    private final String trialId;
    private final long startedAt;
    private long expiresAt;
    private boolean pardoned;

    public PrisonTerm(UUID player, String trialId, long startedAt, long expiresAt) {
        this.player = player;
        this.trialId = trialId;
        this.startedAt = startedAt;
        this.expiresAt = expiresAt;
    }

    public UUID getPlayer() {
        return player;
    }

    public String getTrialId() {
        return trialId;
    }

    public long getStartedAt() {
        return startedAt;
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
