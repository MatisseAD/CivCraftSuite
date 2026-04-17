package fr.jachou.reputation.listeners;

import fr.jachou.reputation.ReputationPlugin;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class ReputationSignListener implements Listener {
    private final ReputationPlugin plugin;

    public ReputationSignListener(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Optional<UUID> target = plugin.getSignManager().readItemTarget(event.getItemInHand());
        if (target.isEmpty()) {
            return;
        }
        if (!event.getPlayer().hasPermission("reputation.sign.place")) {
            event.setCancelled(true);
            plugin.getMessages().send(event.getPlayer(), "no-permission");
            return;
        }
        if (event.getBlockPlaced().getState() instanceof Sign sign) {
            plugin.getSignManager().bindSign(sign, target.get());
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(target.get());
            plugin.getMessages().send(event.getPlayer(), "sign.placed", Map.of("target", offlinePlayer.getName() == null ? target.get().toString() : offlinePlayer.getName()));
        }
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        if (!event.getPlayer().hasPermission("reputation.sign.place")) {
            return;
        }
        String firstLine = event.getLine(0);
        if (firstLine == null || (!firstLine.equalsIgnoreCase("[rep]") && !firstLine.equalsIgnoreCase("[reputation]"))) {
            return;
        }
        String targetName = event.getLine(1);
        Optional<UUID> target = resolveTarget(targetName);
        if (target.isEmpty()) {
            plugin.getMessages().send(event.getPlayer(), "sign.invalid");
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (event.getBlock().getState() instanceof Sign sign) {
                plugin.getSignManager().bindSign(sign, target.get());
                plugin.getMessages().send(event.getPlayer(), "sign.placed", Map.of("target", targetName == null ? target.get().toString() : targetName));
            }
        });
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null || !(event.getClickedBlock().getState() instanceof Sign sign)) {
            return;
        }
        plugin.getSignManager().readSignTarget(sign).ifPresent(target -> plugin.getSignManager().updateSign(sign, target));
    }

    private Optional<UUID> resolveTarget(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        org.bukkit.entity.Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(online.getUniqueId());
        }
        for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (offlinePlayer.getName() != null && offlinePlayer.getName().equalsIgnoreCase(name)) {
                return Optional.of(offlinePlayer.getUniqueId());
            }
        }
        return plugin.getReputationManager().getAll().values().stream()
            .filter(rep -> rep.getPlayerName().equalsIgnoreCase(name))
            .findFirst()
            .map(fr.jachou.reputation.api.models.PlayerReputation::getPlayer);
    }
}
