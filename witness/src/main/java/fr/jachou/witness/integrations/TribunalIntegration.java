package fr.jachou.witness.integrations;

import fr.jachou.witness.api.models.CrimeRecord;
import org.bukkit.plugin.Plugin;

public class TribunalIntegration {
    private final Plugin plugin;

    public TribunalIntegration(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public void submitEvidence(CrimeRecord record) {
        // Future Tribunal API hook.
    }
}
