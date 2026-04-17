package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;

class ReanimateMCIntegration implements IntegrationManager.ContextIntegration {
    @Override
    public String name() {
        return "ReanimateMC";
    }

    @Override
    public void enrich(Player player, GraveContext context) {
        if (IntegrationManager.plugin("ReanimateMC") != null) {
            context.addContextLine("ReanimateMC: mort finale confirmee");
        }
    }
}
