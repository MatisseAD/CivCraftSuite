package fr.jachou.tribunal.listeners;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.utils.LocationUtil;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {
    private final TribunalPlugin plugin;

    public PlayerMoveListener(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getPrisonManager().isImprisoned(event.getPlayer().getUniqueId())) {
            return;
        }
        Location cell = LocationUtil.deserialize(plugin.getConfig().getString("sentences.prison.cell_location"));
        if (cell == null || event.getTo() == null || event.getTo().getWorld() == null || !event.getTo().getWorld().equals(cell.getWorld())) {
            return;
        }
        if (event.getTo().distanceSquared(cell) > 36.0) {
            event.setCancelled(true);
            event.getPlayer().teleport(cell);
        }
    }
}
