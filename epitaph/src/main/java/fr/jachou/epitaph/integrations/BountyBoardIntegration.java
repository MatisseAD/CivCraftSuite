package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

class BountyBoardIntegration implements IntegrationManager.ContextIntegration {
    @Override
    public String name() {
        return "BountyBoard";
    }

    @Override
    public void enrich(Player player, GraveContext context) throws ReflectiveOperationException {
        Plugin bountyBoard = IntegrationManager.plugin("BountyBoard");
        if (bountyBoard == null) {
            return;
        }
        Object api = IntegrationManager.api(bountyBoard);
        Object bounty = tryBounty(api, player.getUniqueId());
        if (bounty == null) {
            return;
        }
        String hunter = IntegrationManager.readString(bounty, "getHunterName", "getClaimedByName", "getHunter");
        int reward = IntegrationManager.readInt(bounty, "getReward", "getValue", "getAmount");
        String line = "Prime";
        if (reward > 0) {
            line += " " + reward + "$";
        }
        if (!hunter.isBlank()) {
            line += " par " + hunter;
        }
        context.addContextLine(line);
    }

    private Object tryBounty(Object api, UUID playerId) {
        String[] methods = {"getActiveBounty", "getBounty", "getClaimedBounty"};
        for (String method : methods) {
            try {
                Object value = IntegrationManager.call(api, method, new Class<?>[]{UUID.class}, playerId);
                if (value != null) {
                    return value;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }
}
