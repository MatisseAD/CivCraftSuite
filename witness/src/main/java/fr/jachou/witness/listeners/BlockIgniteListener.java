package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;

public class BlockIgniteListener implements Listener {
    private final WitnessPlugin plugin;

    public BlockIgniteListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        Player player = event.getPlayer();
        if (player == null || event.getCause() != BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL) {
            return;
        }
        plugin.getCrimeManager().detectCrime(player, null, "Aucune", CrimeType.ARSON, event.getBlock().getLocation(), null);
    }
}
