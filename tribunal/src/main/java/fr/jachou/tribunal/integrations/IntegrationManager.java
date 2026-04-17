package fr.jachou.tribunal.integrations;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.VerdictType;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class IntegrationManager {
    private final TribunalPlugin plugin;
    private WitnessIntegration witness;
    private BountyBoardIntegration bountyBoard;
    private ReputationIntegration reputation;
    private ReanimateMCIntegration reanimateMC;
    private EpitaphIntegration epitaph;

    public IntegrationManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public void detect() {
        Plugin witnessPlugin = Bukkit.getPluginManager().getPlugin("Witness");
        Plugin bountyBoardPlugin = Bukkit.getPluginManager().getPlugin("BountyBoard");
        Plugin reputationPlugin = Bukkit.getPluginManager().getPlugin("Reputation");
        Plugin reanimatePlugin = Bukkit.getPluginManager().getPlugin("ReanimateMC");
        Plugin epitaphPlugin = Bukkit.getPluginManager().getPlugin("Epitaph");
        witness = witnessPlugin == null ? null : new WitnessIntegration(witnessPlugin);
        bountyBoard = bountyBoardPlugin == null ? null : new BountyBoardIntegration(plugin, bountyBoardPlugin);
        reputation = reputationPlugin == null ? null : new ReputationIntegration(plugin, reputationPlugin);
        reanimateMC = reanimatePlugin == null ? null : new ReanimateMCIntegration(reanimatePlugin);
        epitaph = epitaphPlugin == null ? null : new EpitaphIntegration(epitaphPlugin);
        log("Witness", witnessPlugin, isWitnessEnabled());
        log("BountyBoard", bountyBoardPlugin, isBountyBoardEnabled());
        log("Reputation", reputationPlugin, isReputationEnabled());
        log("ReanimateMC", reanimatePlugin, isReanimateEnabled());
        log("Epitaph", epitaphPlugin, isEpitaphEnabled());
    }

    public boolean isWitnessEnabled() {
        return plugin.getConfig().getBoolean("integration.witness.enabled", true) && witness != null && witness.isAvailable();
    }

    public boolean isBountyBoardEnabled() {
        return plugin.getConfig().getBoolean("integration.bountyboard.enabled", true) && bountyBoard != null && bountyBoard.isAvailable();
    }

    public boolean isReputationEnabled() {
        return plugin.getConfig().getBoolean("integration.reputation.enabled", true) && reputation != null && reputation.isAvailable();
    }

    public boolean isReanimateEnabled() {
        return plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true) && reanimateMC != null && reanimateMC.isAvailable();
    }

    public boolean isEpitaphEnabled() {
        return plugin.getConfig().getBoolean("integration.epitaph.enabled", false) && epitaph != null && epitaph.isAvailable();
    }

    public WitnessIntegration getWitness() {
        return witness;
    }

    public ReputationIntegration getReputation() {
        return reputation;
    }

    public ReanimateMCIntegration getReanimateMC() {
        return reanimateMC;
    }

    public void afterVerdict(Trial trial) {
        trial.getVerdict().ifPresent(verdict -> {
            if (isReputationEnabled()) {
                if (verdict.getType() == VerdictType.GUILTY || verdict.getType() == VerdictType.CONTUMACE) {
                    reputation.addPoints(trial.getDossier().getAccused(), -Math.abs(plugin.getConfig().getInt("integration.reputation.conviction_penalty", 20)), "Verdict Tribunal");
                } else if (verdict.getType() == VerdictType.INNOCENT) {
                    reputation.addPoints(trial.getDossier().getAccused(), Math.abs(plugin.getConfig().getInt("integration.reputation.acquittal_bonus", 10)), "Acquittement Tribunal");
                }
            }
            if (isBountyBoardEnabled() && plugin.getConfig().getBoolean("integration.bountyboard.cancel_bounty_on_verdict", true)) {
                bountyBoard.cancelBounty(trial.getDossier().getPlaintiff(), trial.getDossier().getAccused());
            }
            if (isBountyBoardEnabled() && verdict.getType() == VerdictType.CONTUMACE && plugin.getConfig().getBoolean("integration.bountyboard.auto_bounty_on_contumace", true)) {
                bountyBoard.createContumaceBounty(trial.getDossier().getAccused());
            }
        });
    }

    public void afterPardon(Trial trial) {
        if (isReputationEnabled()) {
            reputation.addPoints(trial.getDossier().getAccused(), Math.abs(plugin.getConfig().getInt("integration.reputation.pardon_bonus", 5)), "Grace Tribunal");
        }
    }

    private void log(String name, Plugin detected, boolean enabled) {
        if (detected != null && enabled) {
            plugin.getLogger().info("Integration enabled: " + name);
        } else if (detected != null) {
            plugin.getLogger().info("Integration detected but disabled in config: " + name);
        }
    }
}
