package fr.jachou.tribunal.listeners;

import fr.jachou.tribunal.TribunalPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {
    private final TribunalPlugin plugin;

    public PlayerChatListener(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (!plugin.getConfig().getBoolean("tribunal.restrict_chat_during_trial", true)) {
            return;
        }
        if (plugin.getTrialManager().getActiveTrial(event.getPlayer().getUniqueId()).isPresent()) {
            event.setCancelled(true);
            plugin.getServer().getScheduler().runTask(plugin, () ->
                plugin.getChatManager().handleTrialChat(event.getPlayer(), event.getMessage()));
        }
    }
}
