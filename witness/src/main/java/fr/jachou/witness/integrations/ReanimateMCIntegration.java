package fr.jachou.witness.integrations;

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

    public boolean isKnockedOut(Player player) {
        return false;
    }
}
