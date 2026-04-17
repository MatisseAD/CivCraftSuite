package fr.jachou.bountyboard.integrations;

import org.bukkit.plugin.Plugin;

public class ReanimateMCIntegration {
    private final Plugin plugin;

    public ReanimateMCIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }
}
