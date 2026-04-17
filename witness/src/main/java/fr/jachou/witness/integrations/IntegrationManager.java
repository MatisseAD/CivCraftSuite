package fr.jachou.witness.integrations;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class IntegrationManager {
    private final WitnessPlugin plugin;
    private ReanimateMCIntegration reanimateMC;
    private BountyBoardIntegration bountyBoard;
    private ReputationIntegration reputation;
    private TribunalIntegration tribunal;

    public IntegrationManager(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    public void detect() {
        reanimateMC = detectReanimate();
        bountyBoard = detectBountyBoard();
        reputation = detectReputation();
        tribunal = detectTribunal();
    }

    public boolean isReanimateEnabled() {
        return plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true)
            && reanimateMC != null
            && reanimateMC.isAvailable();
    }

    public boolean isBountyBoardEnabled() {
        return plugin.getConfig().getBoolean("integration.bountyboard.enabled", false)
            && bountyBoard != null
            && bountyBoard.isAvailable();
    }

    public boolean isReputationEnabled() {
        return plugin.getConfig().getBoolean("integration.reputation.enabled", false)
            && reputation != null
            && reputation.isAvailable();
    }

    public boolean isTribunalEnabled() {
        return plugin.getConfig().getBoolean("integration.tribunal.enabled", false)
            && tribunal != null
            && tribunal.isAvailable();
    }

    public ReanimateMCIntegration getReanimateMC() {
        return reanimateMC;
    }

    public BountyBoardIntegration getBountyBoard() {
        return bountyBoard;
    }

    public void afterCrimeRecorded(CrimeRecord record, int reputationPenalty) {
        if (isBountyBoardEnabled()
            && plugin.getConfig().getBoolean("integration.bountyboard.auto_bounty_on_grave", false)
            && record.getSeverity().name().equals("GRAVE")) {
            bountyBoard.createAutomaticBounty(record);
        }
        if (isReputationEnabled()) {
            reputation.applyCrimePenalty(record, reputationPenalty);
        }
        if (isTribunalEnabled()) {
            tribunal.submitEvidence(record);
        }
    }

    private ReanimateMCIntegration detectReanimate() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("ReanimateMC");
        log("ReanimateMC", detected, plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true));
        return detected == null ? null : new ReanimateMCIntegration(detected);
    }

    private BountyBoardIntegration detectBountyBoard() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("BountyBoard");
        log("BountyBoard", detected, plugin.getConfig().getBoolean("integration.bountyboard.enabled", false));
        return detected == null ? null : new BountyBoardIntegration(plugin, detected);
    }

    private ReputationIntegration detectReputation() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("Reputation");
        log("Reputation", detected, plugin.getConfig().getBoolean("integration.reputation.enabled", false));
        return detected == null ? null : new ReputationIntegration(detected);
    }

    private TribunalIntegration detectTribunal() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("Tribunal");
        log("Tribunal", detected, plugin.getConfig().getBoolean("integration.tribunal.enabled", false));
        return detected == null ? null : new TribunalIntegration(detected);
    }

    private void log(String name, Plugin detected, boolean configured) {
        if (detected != null && configured) {
            plugin.getLogger().info("Integration enabled: " + name);
        } else if (detected != null) {
            plugin.getLogger().info("Integration detected but disabled in config: " + name);
        }
    }
}
