package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

class ReputationIntegration implements IntegrationManager.ContextIntegration {
    @Override
    public String name() {
        return "Reputation";
    }

    @Override
    public void enrich(Player player, GraveContext context) throws ReflectiveOperationException {
        Plugin reputation = IntegrationManager.plugin("Reputation");
        if (reputation == null) {
            return;
        }
        Object api = IntegrationManager.api(reputation);
        int score = readScore(api, player.getUniqueId());
        String tier = readTier(api, player.getUniqueId());
        if (score != 0 || !tier.isBlank()) {
            context.addContextLine("Reputation: " + (tier.isBlank() ? "?" : tier) + " (" + score + ")");
        }
    }

    private int readScore(Object api, UUID playerId) {
        String[] methods = {"getScore", "getReputation", "scoreOf"};
        for (String method : methods) {
            try {
                Object value = IntegrationManager.call(api, method, new Class<?>[]{UUID.class}, playerId);
                if (value instanceof Number number) {
                    return number.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return 0;
    }

    private String readTier(Object api, UUID playerId) {
        String[] methods = {"getTier", "getReputationTier", "tierOf"};
        for (String method : methods) {
            try {
                Object value = IntegrationManager.call(api, method, new Class<?>[]{UUID.class}, playerId);
                if (value != null) {
                    return String.valueOf(value);
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return "";
    }
}
