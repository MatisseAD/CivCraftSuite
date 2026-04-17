package fr.jachou.witness.utils;

import org.bukkit.Location;

public final class LocationUtil {
    private LocationUtil() {
    }

    public static String format(Location location) {
        if (location == null || location.getWorld() == null) {
            return "inconnu";
        }
        return location.getWorld().getName()
            + " x=" + location.getBlockX()
            + " y=" + location.getBlockY()
            + " z=" + location.getBlockZ();
    }
}
