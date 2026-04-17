package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;

class TribunalIntegration implements IntegrationManager.ContextIntegration {
    @Override
    public String name() {
        return "Tribunal";
    }

    @Override
    public void enrich(Player player, GraveContext context) {
        if (IntegrationManager.plugin("Tribunal") == null) {
            return;
        }
        if (player.hasMetadata("tribunal.execution")) {
            context.setJudicialExecution(true);
            context.addContextLine("Tribunal: execution officielle");
        }
        if (player.hasMetadata("tribunal.charges")) {
            context.addContextLine("Charges: " + player.getMetadata("tribunal.charges").get(0).asString());
        }
        if (player.hasMetadata("tribunal.judge")) {
            context.addContextLine("Juge: " + player.getMetadata("tribunal.judge").get(0).asString());
        }
    }
}
