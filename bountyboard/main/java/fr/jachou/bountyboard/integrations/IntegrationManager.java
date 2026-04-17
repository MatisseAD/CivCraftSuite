package fr.jachou.bountyboard.integrations;

import fr.jachou.bountyboard.BountyBoardPlugin;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class IntegrationManager {
    private final BountyBoardPlugin plugin;
    private ReanimateMCIntegration reanimateMC;
    private WitnessIntegration witness;
    private ReputationIntegration reputation;
    private TribunalIntegration tribunal;

    public IntegrationManager(BountyBoardPlugin plugin) {
        this.plugin = plugin;
    }

    public void detect() {
        reanimateMC = detectReanimate();
        witness = detectWitness();
        reputation = detectReputation();
        tribunal = detectTribunal();
    }

    public boolean isReanimateEnabled() {
        return plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true)
            && reanimateMC != null
            && reanimateMC.isAvailable();
    }

    public boolean isWitnessEnabled() {
        return plugin.getConfig().getBoolean("integration.witness.enabled", false)
            && witness != null
            && witness.isAvailable();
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

    private ReanimateMCIntegration detectReanimate() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("ReanimateMC");
        log("ReanimateMC", detected, plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true));
        return detected == null ? null : new ReanimateMCIntegration(detected);
    }

    private WitnessIntegration detectWitness() {
        Plugin detected = Bukkit.getPluginManager().getPlugin("Witness");
        log("Witness", detected, plugin.getConfig().getBoolean("integration.witness.enabled", false));
        return detected == null ? null : new WitnessIntegration(detected);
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
