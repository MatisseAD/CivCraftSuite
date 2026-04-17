package fr.jachou.reputation.listeners;

import fr.jachou.reputation.ReputationPlugin;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {
    private final ReputationPlugin plugin;

    public PlayerMoveListener(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ())) {
            return;
        }
        if (!plugin.getZoneManager().checkAccess(event.getPlayer(), to)) {
            event.setCancelled(true);
        }
    }
}
