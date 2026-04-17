package fr.jachou.epitaph.listeners;

import fr.jachou.epitaph.EpitaphPlugin;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;

public class PlayerMoveListener implements Listener {
    private final EpitaphPlugin plugin;
    private final Map<java.util.UUID, Long> cooldowns = new HashMap<>();

    public PlayerMoveListener(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("epitaph.proximity_alert_enabled", true)) {
            return;
        }
        if (event.getTo() == null || sameBlock(event.getFrom(), event.getTo())) {
            return;
        }
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        if (now - cooldowns.getOrDefault(player.getUniqueId(), 0L) < 60_000L) {
            return;
        }
        double radius = plugin.getConfig().getDouble("epitaph.proximity_radius", 18.0);
        double radiusSquared = radius * radius;
        for (Grave grave : plugin.graveManager().getActiveGraves()) {
            Location location = grave.getLocation();
            if (!grave.getOwnerId().equals(player.getUniqueId()) || location == null || location.getWorld() == null) {
                continue;
            }
            if (!location.getWorld().equals(player.getWorld())) {
                continue;
            }
            if (location.distanceSquared(player.getLocation()) <= radiusSquared) {
                cooldowns.put(player.getUniqueId(), now);
                plugin.messages().send(player, "proximity-alert", Map.of("location", LocationUtil.display(location)));
                return;
            }
        }
    }

    private boolean sameBlock(Location from, Location to) {
        return from.getWorld() == to.getWorld()
                && from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ();
    }
}
