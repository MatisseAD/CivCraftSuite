package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.events.ZoneAccessDeniedEvent;
import fr.jachou.reputation.api.models.ProtectedZone;
import fr.jachou.reputation.storage.StorageProvider;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ZoneManager {
    private final ReputationPlugin plugin;
    private final StorageProvider storage;
    private final Map<String, ProtectedZone> zones = new ConcurrentHashMap<>();

    public ZoneManager(ReputationPlugin plugin, StorageProvider storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load() {
        zones.clear();
        zones.putAll(storage.loadZones());
    }

    public void setZone(Location location, int requiredScore) {
        ProtectedZone zone = ProtectedZone.fromLocation(location, requiredScore);
        zones.put(zone.getId(), zone);
        plugin.getReputationManager().save();
    }

    public boolean removeZone(Location location) {
        boolean removed = zones.remove(ProtectedZone.zoneId(location)) != null;
        if (removed) {
            plugin.getReputationManager().save();
        }
        return removed;
    }

    public Optional<ProtectedZone> getZone(Location location) {
        if (location == null || location.getWorld() == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(zones.get(ProtectedZone.zoneId(location)));
    }

    public boolean checkAccess(Player player, Location to) {
        if (player.hasPermission("reputation.bypass.zone")) {
            return true;
        }
        Optional<ProtectedZone> optional = getZone(to);
        if (optional.isEmpty()) {
            return true;
        }
        ProtectedZone zone = optional.get();
        int score = plugin.getReputationManager().getOrCreate(player.getUniqueId(), player.getName()).getScore();
        if (score >= zone.getRequiredScore()) {
            return true;
        }
        ZoneAccessDeniedEvent event = new ZoneAccessDeniedEvent(player.getUniqueId(), zone, zone.getRequiredScore(), score);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return true;
        }
        plugin.getMessages().send(player, "zone.denied", Map.of(
            "required", String.valueOf(zone.getRequiredScore()),
            "score", String.valueOf(score)
        ));
        pushBack(player, to);
        plugin.getEffectManager().playZoneDenied(player);
        return false;
    }

    public Map<String, ProtectedZone> getZones() {
        return new HashMap<>(zones);
    }

    private void pushBack(Player player, Location to) {
        Vector direction = player.getLocation().toVector().subtract(to.toVector());
        if (direction.lengthSquared() < 0.1) {
            direction = player.getLocation().getDirection().multiply(-1);
        }
        double strength = Math.max(0.1, plugin.getConfig().getDouble("reputation.zone_knockback_strength", 1.1));
        player.setVelocity(direction.normalize().multiply(strength).setY(0.35));
    }
}
