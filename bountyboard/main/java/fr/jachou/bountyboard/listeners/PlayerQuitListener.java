package fr.jachou.bountyboard.listeners;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.commands.BountyBoardCommand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final BountyBoardPlugin plugin;
    private final BountyBoardCommand command;

    public PlayerQuitListener(BountyBoardPlugin plugin, BountyBoardCommand command) {
        this.plugin = plugin;
        this.command = command;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> plugin.getBountyManager().deliverMailbox(event.getPlayer()), 20L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        command.clearSession(event.getPlayer().getUniqueId());
    }
}
