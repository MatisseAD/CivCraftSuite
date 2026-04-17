package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeType;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.InventoryHolder;

public class InventoryOpenListener implements Listener {
    private final WitnessPlugin plugin;

    public InventoryOpenListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player) || !plugin.getCrimeManager().isCrimeEnabled(CrimeType.CHEST_THEFT)) {
            return;
        }
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof Chest chest) {
            plugin.getCrimeManager().detectCrime(player, null, "Coffre", CrimeType.CHEST_THEFT, chest.getLocation(), null);
        }
    }
}
