package fr.jachou.bountyboard.integrations;

import org.bukkit.plugin.Plugin;

public class WitnessIntegration {
    private final Plugin plugin;

    public WitnessIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }
}
