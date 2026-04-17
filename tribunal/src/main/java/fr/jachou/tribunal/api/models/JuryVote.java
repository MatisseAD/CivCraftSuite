package fr.jachou.tribunal.api.models;

import java.util.UUID;

public class JuryVote {
    private final UUID juror;
    private final String jurorName;
    private final JuryChoice choice;
    private final long votedAt;

    public JuryVote(UUID juror, String jurorName, JuryChoice choice, long votedAt) {
        this.juror = juror;
        this.jurorName = jurorName;
        this.choice = choice;
        this.votedAt = votedAt;
    }

    public UUID getJuror() {
        return juror;
    }

    public String getJurorName() {
        return jurorName;
    }

    public JuryChoice getChoice() {
        return choice;
    }

    public long getVotedAt() {
        return votedAt;
    }
}
