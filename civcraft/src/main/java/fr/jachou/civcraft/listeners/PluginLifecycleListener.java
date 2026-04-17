package fr.jachou.civcraft.listeners;

import fr.jachou.civcraft.CivCraftPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;

public class PluginLifecycleListener implements Listener {
    private final CivCraftPlugin plugin;

    public PluginLifecycleListener(CivCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        if (!event.getPlugin().equals(plugin)) {
            plugin.getServer().getScheduler().runTask(plugin, () -> plugin.moduleRegistry().refresh());
        }
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (!event.getPlugin().equals(plugin)) {
            plugin.moduleRegistry().refresh();
        }
    }
}
