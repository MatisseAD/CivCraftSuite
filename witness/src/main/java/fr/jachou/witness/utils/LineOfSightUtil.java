package fr.jachou.witness.utils;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class LineOfSightUtil {
    private LineOfSightUtil() {
    }

    public static boolean hasLineOfSight(Player witness, Location target) {
        if (target == null || target.getWorld() == null || !target.getWorld().equals(witness.getWorld())) {
            return false;
        }
        Location eye = witness.getEyeLocation();
        Location center = target.clone().add(0.5, 0.8, 0.5);
        Vector direction = center.toVector().subtract(eye.toVector());
        double distance = direction.length();
        if (distance < 0.1) {
            return true;
        }
        RayTraceResult result = witness.getWorld().rayTraceBlocks(eye, direction.normalize(), distance, FluidCollisionMode.NEVER, true);
        return result == null;
    }
}
