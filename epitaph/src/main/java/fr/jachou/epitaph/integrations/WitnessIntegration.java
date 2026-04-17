package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.UUID;

class WitnessIntegration implements IntegrationManager.ContextIntegration {
    @Override
    public String name() {
        return "Witness";
    }

    @Override
    public void enrich(Player player, GraveContext context) throws ReflectiveOperationException {
        Plugin witness = IntegrationManager.plugin("Witness");
        if (witness == null) {
            return;
        }
        Object api = IntegrationManager.api(witness);
        Object report = tryRecentReport(api, player.getUniqueId());
        if (report == null) {
            return;
        }
        String id = IntegrationManager.readString(report, "getId", "getReportId");
        int witnesses = IntegrationManager.readInt(report, "getWitnessCount", "witnessCount");
        String line = "Rapport Witness";
        if (!id.isBlank()) {
            line += " #" + id;
        }
        if (witnesses > 0) {
            line += " (" + witnesses + " temoins)";
        }
        context.addContextLine(line);
    }

    private Object tryRecentReport(Object api, UUID playerId) {
        String[] methods = {"getRecentReport", "getLatestReport", "getLastReportAgainst"};
        for (String method : methods) {
            try {
                Object value = IntegrationManager.call(api, method, new Class<?>[]{UUID.class}, playerId);
                if (value != null) {
                    return value;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        String[] collectionMethods = {"getReportsAgainst", "getRecentReports"};
        for (String method : collectionMethods) {
            try {
                Object value = IntegrationManager.call(api, method, new Class<?>[]{UUID.class}, playerId);
                if (value instanceof Collection<?> reports && !reports.isEmpty()) {
                    return reports.iterator().next();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }
}
