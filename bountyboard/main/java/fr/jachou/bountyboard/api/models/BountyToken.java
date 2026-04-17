package fr.jachou.bountyboard.api.models;

import java.util.UUID;

public class BountyToken {
    private final String bountyId;
    private final UUID target;
    private final UUID hunter;
    private final long issuedAt;
    private final Type type;

    public BountyToken(String bountyId, UUID target, UUID hunter, long issuedAt, Type type) {
        this.bountyId = bountyId;
        this.target = target;
        this.hunter = hunter;
        this.issuedAt = issuedAt;
        this.type = type;
    }

    public String getBountyId() {
        return bountyId;
    }

    public UUID getTarget() {
        return target;
    }

    public UUID getHunter() {
        return hunter;
    }

    public long getIssuedAt() {
        return issuedAt;
    }

    public Type getType() {
        return type;
    }

    public enum Type {
        KILL,
        ARREST
    }
}
