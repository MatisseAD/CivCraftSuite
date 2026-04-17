package fr.jachou.tribunal.integrations;

import org.bukkit.plugin.Plugin;

public class EpitaphIntegration {
    private final Plugin plugin;

    public EpitaphIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }
}
