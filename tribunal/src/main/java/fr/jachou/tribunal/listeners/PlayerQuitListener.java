package fr.jachou.tribunal.listeners;

import fr.jachou.tribunal.TribunalPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final TribunalPlugin plugin;

    public PlayerQuitListener(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getTrialManager().save();
    }
}
