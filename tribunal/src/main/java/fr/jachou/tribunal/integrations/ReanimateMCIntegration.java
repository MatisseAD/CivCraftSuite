package fr.jachou.tribunal.integrations;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ReanimateMCIntegration {
    private final Plugin plugin;

    public ReanimateMCIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public void judicialExecution(Player player) {
        if (player != null) {
            player.setHealth(0.0);
        }
    }
}
