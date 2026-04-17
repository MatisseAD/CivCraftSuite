package fr.jachou.reputation.listeners;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationTier;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    private final ReputationPlugin plugin;

    public PlayerJoinListener(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(event.getPlayer().getUniqueId(), event.getPlayer().getName());
        reputation.setPlayerName(event.getPlayer().getName());
        plugin.getReputationManager().save();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> plugin.getNametagManager().update(event.getPlayer().getUniqueId()), 10L);
        ReputationTier tier = plugin.getTierManager().getTier(reputation.getScore());
        if (tier.isAnnounceOnJoin()) {
            Bukkit.broadcastMessage(plugin.getMessages().get("tier.infame-join", Map.of("player", event.getPlayer().getName())));
        }
    }
}
