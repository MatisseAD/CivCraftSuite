package fr.jachou.epitaph.listeners;

import fr.jachou.epitaph.EpitaphPlugin;
import fr.jachou.epitaph.api.events.GraveOpenedEvent;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Map;
import java.util.UUID;

public class PlayerInteractListener implements Listener {
    private final EpitaphPlugin plugin;

    public PlayerInteractListener(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block block = event.getClickedBlock();
        UUID graveId = plugin.graveManager().getGraveBuilder().readGraveId(block);
        Grave grave = graveId == null
                ? plugin.graveManager().getGraveAt(block.getLocation()).orElse(null)
                : plugin.graveManager().getGrave(graveId).orElse(null);
        if (grave == null) {
            return;
        }
        Player player = event.getPlayer();
        boolean chest = block.getType() == Material.CHEST || block.getType() == Material.TRAPPED_CHEST;
        if (chest && plugin.getConfig().getBoolean("epitaph.chest_locked", true)
                && !grave.getOwnerId().equals(player.getUniqueId())
                && !player.hasPermission("epitaph.open.others")) {
            event.setCancelled(true);
            plugin.messages().send(player, "grave-open-denied");
            return;
        }

        GraveOpenedEvent openedEvent = new GraveOpenedEvent(player, grave);
        Bukkit.getPluginManager().callEvent(openedEvent);
        if (openedEvent.isCancelled()) {
            event.setCancelled(true);
            return;
        }

        plugin.messages().send(player, "grave-opened", Map.of(
                "player", grave.getOwnerName(),
                "cause", grave.getDeathCause(),
                "location", LocationUtil.display(grave.getLocation())
        ));
        for (String line : grave.getContextLines()) {
            player.sendMessage("  " + line);
        }
        if (!chest) {
            event.setCancelled(true);
        }
    }
}
