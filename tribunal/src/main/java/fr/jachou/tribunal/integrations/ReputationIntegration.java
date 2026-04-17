package fr.jachou.tribunal.integrations;

import fr.jachou.tribunal.TribunalPlugin;
import java.lang.reflect.Method;
import java.util.UUID;
import org.bukkit.plugin.Plugin;

public class ReputationIntegration {
    private final TribunalPlugin tribunal;
    private final Plugin plugin;

    public ReputationIntegration(TribunalPlugin tribunal, Plugin plugin) {
        this.tribunal = tribunal;
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public void addPoints(UUID player, int points, String reason) {
        if (!isAvailable()) {
            return;
        }
        try {
            Object api = plugin.getClass().getMethod("getApi").invoke(plugin);
            Method addPoints = api.getClass().getMethod("addPoints", UUID.class, int.class, String.class);
            addPoints.invoke(api, player, points, reason);
        } catch (ReflectiveOperationException exception) {
            tribunal.getLogger().warning("Unable to apply Reputation change: " + exception.getMessage());
        }
    }

    public int getScore(UUID player) {
        if (!isAvailable()) {
            return 0;
        }
        try {
            Object api = plugin.getClass().getMethod("getApi").invoke(plugin);
            Method getScore = api.getClass().getMethod("getScore", UUID.class);
            Object result = getScore.invoke(api, player);
            return result instanceof Integer score ? score : 0;
        } catch (ReflectiveOperationException exception) {
            tribunal.getLogger().fine("Unable to read Reputation score: " + exception.getMessage());
            return 0;
        }
    }
}
