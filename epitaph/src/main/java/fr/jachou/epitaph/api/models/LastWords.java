package fr.jachou.epitaph.api.models;

import java.time.Instant;

public class LastWords {
    private final String message;
    private final Instant spokenAt;

    public LastWords(String message, Instant spokenAt) {
        this.message = message;
        this.spokenAt = spokenAt;
    }

    public String getMessage() {
        return message;
    }

    public Instant getSpokenAt() {
        return spokenAt;
    }
}
