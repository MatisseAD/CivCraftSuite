package fr.jachou.epitaph.listeners;

import fr.jachou.epitaph.EpitaphPlugin;
import fr.jachou.epitaph.api.models.Grave;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public class InventoryCloseListener implements Listener {
    private final EpitaphPlugin plugin;

    public InventoryCloseListener(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof Chest chest)) {
            return;
        }
        UUID graveId = plugin.graveManager().getGraveBuilder().readGraveId(chest.getBlock());
        if (graveId == null) {
            return;
        }
        Grave grave = plugin.graveManager().getGrave(graveId).orElse(null);
        if (grave != null) {
            plugin.graveManager().syncChest(grave);
            plugin.graveManager().save();
        }
    }
}
