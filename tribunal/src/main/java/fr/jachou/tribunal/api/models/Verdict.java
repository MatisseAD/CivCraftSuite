package fr.jachou.tribunal.api.models;

import java.util.UUID;

public class Verdict {
    private final VerdictType type;
    private final UUID judge;
    private final String judgeName;
    private final boolean overridden;
    private final long renderedAt;

    public Verdict(VerdictType type, UUID judge, String judgeName, boolean overridden, long renderedAt) {
        this.type = type;
        this.judge = judge;
        this.judgeName = judgeName;
        this.overridden = overridden;
        this.renderedAt = renderedAt;
    }

    public VerdictType getType() {
        return type;
    }

    public UUID getJudge() {
        return judge;
    }

    public String getJudgeName() {
        return judgeName;
    }

    public boolean isOverridden() {
        return overridden;
    }

    public long getRenderedAt() {
        return renderedAt;
    }
}
