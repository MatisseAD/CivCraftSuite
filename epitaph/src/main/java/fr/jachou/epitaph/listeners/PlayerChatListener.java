package fr.jachou.epitaph.listeners;

import fr.jachou.epitaph.EpitaphPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {
    private final EpitaphPlugin plugin;

    public PlayerChatListener(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (event.getPlayer().hasPermission("epitaph.lastwords.bypass")) {
            return;
        }
        plugin.lastWordsManager().record(event.getPlayer().getUniqueId(), event.getMessage());
    }
}
