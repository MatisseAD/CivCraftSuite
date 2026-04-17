package fr.jachou.witness.api.models;

import java.util.Locale;

public enum CrimeType {
    PLAYER_MURDER("Meurtre de joueur"),
    KO_ASSAULT("Agression grave"),
    CHEST_THEFT("Vol de coffre"),
    BLOCK_GRIEF("Destruction de bloc"),
    ARSON("Incendie volontaire"),
    ASSAULT("Attaque sans mort");

    private final String displayName;

    CrimeType(String displayName) {
        this.displayName = displayName;
    }

    public String getKey() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String getDisplayName() {
        return displayName;
    }
}
