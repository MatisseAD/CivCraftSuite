package fr.jachou.epitaph.listeners;

import fr.jachou.epitaph.EpitaphPlugin;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class PlayerDeathListener implements Listener {
    private final EpitaphPlugin plugin;

    public PlayerDeathListener(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        if (event.getEntity().hasPermission("epitaph.immune")) {
            return;
        }

        boolean storeDrops = plugin.getConfig().getBoolean("epitaph.chest_enabled", true);
        List<ItemStack> drops = storeDrops
                ? event.getDrops().stream().map(ItemStack::clone).toList()
                : List.of();
        if (storeDrops) {
            event.getDrops().clear();
        }

        int xpBottles = 0;
        if (storeDrops && plugin.getConfig().getBoolean("epitaph.xp_bottle_enabled", true) && event.getDroppedExp() > 0) {
            xpBottles = Math.min(64, Math.max(1, (event.getDroppedExp() + 6) / 7));
            event.setDroppedExp(0);
        }

        GraveContext context = plugin.contextBuilder().build(event.getEntity(), event);
        Grave grave = plugin.graveManager().createGrave(event.getEntity(), event.getEntity().getLocation(), context, drops, xpBottles);
        if (grave != null) {
            plugin.getLogger().info("Spawned grave " + grave.getId() + " for " + grave.getOwnerName());
        }
    }
}
