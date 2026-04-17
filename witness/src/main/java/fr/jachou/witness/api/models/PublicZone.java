package fr.jachou.witness.api.models;

import org.bukkit.Location;

public class PublicZone {
    private final String name;
    private final Location location;

    public PublicZone(String name, Location location) {
        this.name = name;
        this.location = location == null ? null : location.clone();
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public Location getRawLocation() {
        return location;
    }
}
