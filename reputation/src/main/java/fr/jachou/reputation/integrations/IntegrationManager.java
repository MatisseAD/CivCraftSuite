package fr.jachou.reputation.integrations;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationTier;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class IntegrationManager {
    private static final UUID REPUTATION_SYSTEM_UUID = UUID.nameUUIDFromBytes("Reputation".getBytes(StandardCharsets.UTF_8));

    private final ReputationPlugin plugin;
    private Plugin witness;
    private Plugin bountyBoard;
    private Plugin reanimateMC;
    private Plugin tribunal;

    public IntegrationManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public void detect() {
        witness = Bukkit.getPluginManager().getPlugin("Witness");
        bountyBoard = Bukkit.getPluginManager().getPlugin("BountyBoard");
        reanimateMC = Bukkit.getPluginManager().getPlugin("ReanimateMC");
        tribunal = Bukkit.getPluginManager().getPlugin("Tribunal");
        log("Witness", witness, isWitnessEnabled());
        log("BountyBoard", bountyBoard, isBountyBoardEnabled());
        log("ReanimateMC", reanimateMC, isReanimateEnabled());
        log("Tribunal", tribunal, isTribunalEnabled());
    }

    public void registerDynamicListeners() {
        if (isWitnessEnabled()) {
            registerWitnessReportListener();
            registerWitnessBraveryListener();
        }
        if (isBountyBoardEnabled()) {
            registerBountyBoardClaimListener();
        }
    }

    public boolean isWitnessEnabled() {
        return plugin.getConfig().getBoolean("integration.witness.enabled", true) && witness != null && witness.isEnabled();
    }

    public boolean isBountyBoardEnabled() {
        return plugin.getConfig().getBoolean("integration.bountyboard.enabled", true) && bountyBoard != null && bountyBoard.isEnabled();
    }

    public boolean isReanimateEnabled() {
        return plugin.getConfig().getBoolean("integration.reanimatemc.enabled", true) && reanimateMC != null && reanimateMC.isEnabled();
    }

    public boolean isTribunalEnabled() {
        return plugin.getConfig().getBoolean("integration.tribunal.enabled", false) && tribunal != null && tribunal.isEnabled();
    }

    public void onTierChanged(PlayerReputation reputation, ReputationTier oldTier, ReputationTier newTier) {
        if (!isBountyBoardEnabled()
            || !plugin.getConfig().getBoolean("integration.bountyboard.auto_bounty_infame", true)
            || !newTier.isAutoBounty()
            || oldTier.isAutoBounty()) {
            return;
        }
        createInfameBounty(reputation);
    }

    private void registerWitnessReportListener() {
        registerExternalEvent(witness, "fr.jachou.witness.api.events.ReportCreatedEvent", event -> {
            Object report = invoke(event, "getReport");
            Object record = report == null ? null : invoke(report, "getRecord");
            if (record == null) {
                return;
            }
            UUID criminal = (UUID) invoke(record, "getCriminal");
            Object crimeType = invoke(record, "getCrimeType");
            String key = crimeType == null ? "unknown" : crimeType.toString().toLowerCase(Locale.ROOT);
            int points = plugin.getConfig().getInt("sources.witness." + key, 0);
            double multiplier = plugin.getConfig().getDouble("integration.witness.penalty_multiplier", 1.0);
            int delta = (int) Math.round(points * multiplier);
            if (criminal != null && delta != 0) {
                plugin.getReputationManager().addPoints(criminal, null, delta, "Witness: " + key, "Witness");
            }
        });
    }

    private void registerWitnessBraveryListener() {
        registerExternalEvent(witness, "fr.jachou.witness.api.events.BraveryReportEvent", event -> {
            UUID hero = (UUID) invoke(event, "getHero");
            int bonus = plugin.getConfig().getInt("integration.reanimatemc.bravery_bonus", 5);
            if (hero != null && bonus != 0) {
                plugin.getReputationManager().addPoints(hero, null, bonus, "Rapport de bravoure", "Witness");
            }
        });
    }

    private void registerBountyBoardClaimListener() {
        registerExternalEvent(bountyBoard, "fr.jachou.bountyboard.api.events.BountyClaimedEvent", event -> {
            UUID hunter = (UUID) invoke(event, "getHunter");
            UUID target = (UUID) invoke(event, "getTarget");
            int hunterBonus = plugin.getConfig().getInt("sources.bountyboard.claimed_as_hunter", 3);
            int targetPenalty = plugin.getConfig().getInt("sources.bountyboard.bounty_claimed_on_target", -5);
            if (hunter != null && hunterBonus != 0) {
                plugin.getReputationManager().addPoints(hunter, null, hunterBonus, "Prime reclamee", "BountyBoard");
            }
            if (target != null && targetPenalty != 0) {
                plugin.getReputationManager().addPoints(target, null, targetPenalty, "Prime reclamee sur soi", "BountyBoard");
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void registerExternalEvent(Plugin sourcePlugin, String className, ExternalHandler handler) {
        try {
            Class<?> rawClass = sourcePlugin.getClass().getClassLoader().loadClass(className);
            Class<? extends Event> eventClass = (Class<? extends Event>) rawClass.asSubclass(Event.class);
            Bukkit.getPluginManager().registerEvent(
                eventClass,
                new Listener() {
                },
                EventPriority.MONITOR,
                (listener, event) -> handler.handle(event),
                plugin,
                true
            );
            plugin.getLogger().info("Registered Reputation integration listener: " + className);
        } catch (ClassNotFoundException exception) {
            plugin.getLogger().fine("Integration event unavailable: " + className);
        }
    }

    private Object invoke(Object target, String method) {
        if (target == null) {
            return null;
        }
        try {
            Method declared = target.getClass().getMethod(method);
            return declared.invoke(target);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("Integration reflection failed for " + method + ": " + exception.getMessage());
            return null;
        }
    }

    private void createInfameBounty(PlayerReputation reputation) {
        try {
            Object api = bountyBoard.getClass().getMethod("getApi").invoke(bountyBoard);
            Method placeBounty = api.getClass().getMethod("placeBounty", UUID.class, UUID.class, List.class);
            placeBounty.invoke(api, REPUTATION_SYSTEM_UUID, reputation.getPlayer(), List.of(new ItemStack(Material.GOLD_INGOT, 5)));
            plugin.getLogger().info("Prepared automatic BountyBoard bounty for infamous player " + reputation.getPlayerName());
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Unable to create automatic BountyBoard bounty: " + exception.getMessage());
        }
    }

    private void log(String name, Plugin detected, boolean enabled) {
        if (detected != null && enabled) {
            plugin.getLogger().info("Integration enabled: " + name);
        } else if (detected != null) {
            plugin.getLogger().info("Integration detected but disabled in config: " + name);
        }
    }

    private interface ExternalHandler {
        void handle(Event event);
    }
}
