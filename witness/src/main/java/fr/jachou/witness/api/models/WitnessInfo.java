package fr.jachou.witness.api.models;

import java.util.UUID;

public class WitnessInfo {
    private final UUID uniqueId;
    private final String name;
    private final double distance;

    public WitnessInfo(UUID uniqueId, String name, double distance) {
        this.uniqueId = uniqueId;
        this.name = name;
        this.distance = distance;
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public String getName() {
        return name;
    }

    public double getDistance() {
        return distance;
    }
}
