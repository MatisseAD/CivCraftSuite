package fr.jachou.witness.managers;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.WitnessInfo;
import fr.jachou.witness.utils.LineOfSightUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class WitnessDetector {
    private final WitnessPlugin plugin;

    public WitnessDetector(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    public List<WitnessInfo> findWitnesses(Player criminal, Location scene) {
        if (scene == null || scene.getWorld() == null) {
            return List.of();
        }
        double radius = Math.max(1.0, plugin.getConfig().getDouble("witness.detection_radius", 20.0));
        double radiusSquared = radius * radius;
        boolean requireLineOfSight = plugin.getConfig().getBoolean("witness.require_line_of_sight", true);
        List<WitnessInfo> witnesses = new ArrayList<>();
        for (Player candidate : scene.getWorld().getPlayers()) {
            if (!isEligible(candidate, criminal)) {
                continue;
            }
            double distanceSquared = candidate.getLocation().distanceSquared(scene);
            if (distanceSquared > radiusSquared) {
                continue;
            }
            if (requireLineOfSight && !LineOfSightUtil.hasLineOfSight(candidate, scene)) {
                continue;
            }
            witnesses.add(new WitnessInfo(candidate.getUniqueId(), candidate.getName(), Math.sqrt(distanceSquared)));
        }
        return witnesses;
    }

    private boolean isEligible(Player candidate, Player criminal) {
        if (candidate.getUniqueId().equals(criminal.getUniqueId())) {
            return false;
        }
        if (candidate.hasPermission("witness.immune")) {
            return false;
        }
        if (candidate.getGameMode() == GameMode.SPECTATOR) {
            return false;
        }
        return !plugin.getIntegrationManager().isReanimateEnabled()
            || !plugin.getIntegrationManager().getReanimateMC().isKnockedOut(candidate);
    }
}
