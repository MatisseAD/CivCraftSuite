package fr.jachou.witness.integrations;

import fr.jachou.witness.api.models.CrimeRecord;
import org.bukkit.plugin.Plugin;

public class ReputationIntegration {
    private final Plugin plugin;

    public ReputationIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public void applyCrimePenalty(CrimeRecord record, int penalty) {
        // Future Reputation API hook.
    }
}
