package fr.jachou.tribunal.api.models;

import java.util.UUID;

public class JudgeMandate {
    private final UUID judge;
    private final String judgeName;
    private final long electedAt;
    private final long expiresAt;

    public JudgeMandate(UUID judge, String judgeName, long electedAt, long expiresAt) {
        this.judge = judge;
        this.judgeName = judgeName;
        this.electedAt = electedAt;
        this.expiresAt = expiresAt;
    }

    public UUID getJudge() {
        return judge;
    }

    public String getJudgeName() {
        return judgeName;
    }

    public long getElectedAt() {
        return electedAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
