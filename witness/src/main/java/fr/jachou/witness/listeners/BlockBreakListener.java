package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {
    private final WitnessPlugin plugin;

    public BlockBreakListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getCrimeManager().isCrimeEnabled(CrimeType.BLOCK_GRIEF)) {
            return;
        }
        plugin.getCrimeManager().detectCrime(event.getPlayer(), null, "Propriete", CrimeType.BLOCK_GRIEF, event.getBlock().getLocation(), null);
    }
}
