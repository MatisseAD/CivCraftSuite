package fr.jachou.reputation.api.models;

import org.bukkit.ChatColor;

public class ReputationTier {
    private final String id;
    private final int minScore;
    private final String displayName;
    private final String prefix;
    private final ChatColor nametagColor;
    private final boolean hideIfNeutral;
    private final boolean autoBounty;
    private final boolean announceOnJoin;
    private final String particle;
    private final String sound;

    public ReputationTier(
        String id,
        int minScore,
        String displayName,
        String prefix,
        ChatColor nametagColor,
        boolean hideIfNeutral,
        boolean autoBounty,
        boolean announceOnJoin,
        String particle,
        String sound
    ) {
        this.id = id;
        this.minScore = minScore;
        this.displayName = displayName;
        this.prefix = prefix;
        this.nametagColor = nametagColor;
        this.hideIfNeutral = hideIfNeutral;
        this.autoBounty = autoBounty;
        this.announceOnJoin = announceOnJoin;
        this.particle = particle;
        this.sound = sound;
    }

    public String getId() {
        return id;
    }

    public int getMinScore() {
        return minScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPrefix() {
        return prefix;
    }

    public ChatColor getNametagColor() {
        return nametagColor;
    }

    public boolean isHideIfNeutral() {
        return hideIfNeutral;
    }

    public boolean isAutoBounty() {
        return autoBounty;
    }

    public boolean isAnnounceOnJoin() {
        return announceOnJoin;
    }

    public String getParticle() {
        return particle;
    }

    public String getSound() {
        return sound;
    }
}
