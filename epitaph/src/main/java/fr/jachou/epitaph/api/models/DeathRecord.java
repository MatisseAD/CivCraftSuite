package fr.jachou.epitaph.api.models;

import org.bukkit.Location;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class DeathRecord {
    private final UUID graveId;
    private final UUID playerId;
    private final String playerName;
    private final Instant diedAt;
    private final Location location;
    private final String deathCause;
    private final String lastWords;
    private final GraveState state;
    private final List<String> contextLines;

    public DeathRecord(UUID graveId, UUID playerId, String playerName, Instant diedAt, Location location,
                       String deathCause, String lastWords, GraveState state, List<String> contextLines) {
        this.graveId = graveId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.diedAt = diedAt;
        this.location = location;
        this.deathCause = deathCause;
        this.lastWords = lastWords;
        this.state = state;
        this.contextLines = List.copyOf(contextLines);
    }

    public UUID getGraveId() {
        return graveId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Instant getDiedAt() {
        return diedAt;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public String getDeathCause() {
        return deathCause;
    }

    public String getLastWords() {
        return lastWords;
    }

    public GraveState getState() {
        return state;
    }

    public List<String> getContextLines() {
        return contextLines;
    }
}
