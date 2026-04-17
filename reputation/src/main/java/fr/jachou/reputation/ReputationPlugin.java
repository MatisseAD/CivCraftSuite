package fr.jachou.reputation;

import fr.jachou.reputation.api.DefaultReputationAPI;
import fr.jachou.reputation.api.ReputationAPI;
import fr.jachou.reputation.commands.RepCommand;
import fr.jachou.reputation.integrations.IntegrationManager;
import fr.jachou.reputation.listeners.PlayerJoinListener;
import fr.jachou.reputation.listeners.PlayerMoveListener;
import fr.jachou.reputation.listeners.ReputationSignListener;
import fr.jachou.reputation.managers.DecayManager;
import fr.jachou.reputation.managers.EffectManager;
import fr.jachou.reputation.managers.LeaderboardManager;
import fr.jachou.reputation.managers.NametagManager;
import fr.jachou.reputation.managers.ReputationManager;
import fr.jachou.reputation.managers.SignManager;
import fr.jachou.reputation.managers.TierManager;
import fr.jachou.reputation.managers.ZoneManager;
import fr.jachou.reputation.storage.StorageProvider;
import fr.jachou.reputation.storage.YamlStorage;
import fr.jachou.reputation.utils.MessageUtil;
import java.io.File;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class ReputationPlugin extends JavaPlugin {
    private static ReputationPlugin instance;

    private MessageUtil messages;
    private FileConfiguration tiersConfig;
    private FileConfiguration effectsConfig;
    private StorageProvider storage;
    private TierManager tierManager;
    private ZoneManager zoneManager;
    private ReputationManager reputationManager;
    private LeaderboardManager leaderboardManager;
    private NametagManager nametagManager;
    private EffectManager effectManager;
    private SignManager signManager;
    private DecayManager decayManager;
    private IntegrationManager integrationManager;
    private ReputationAPI api;

    public static ReputationPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResourceIfMissing("tiers.yml");
        saveResourceIfMissing("effects.yml");
        saveResourceIfMissing("messages.yml");
        loadExtraConfigs();

        messages = new MessageUtil(this);
        storage = new YamlStorage(this);
        tierManager = new TierManager(this);
        tierManager.reload();
        zoneManager = new ZoneManager(this, storage);
        effectManager = new EffectManager(this);
        nametagManager = new NametagManager(this);
        signManager = new SignManager(this);
        reputationManager = new ReputationManager(this, storage);
        leaderboardManager = new LeaderboardManager(this);
        decayManager = new DecayManager(this);
        integrationManager = new IntegrationManager(this);
        api = new DefaultReputationAPI(reputationManager, leaderboardManager);

        zoneManager.load();
        reputationManager.load();
        integrationManager.detect();
        integrationManager.registerDynamicListeners();
        registerCommand();
        registerListeners();
        decayManager.start();
        getServer().getScheduler().runTaskTimer(this, () -> signManager.refreshAllLoaded(), 40L, Math.max(20L, getConfig().getLong("reputation.sign_update_seconds", 60) * 20L));
        getServer().getScheduler().runTask(this, () -> nametagManager.updateAll());
        getLogger().info("Reputation enabled with " + reputationManager.getAll().size() + " stored players.");
    }

    @Override
    public void onDisable() {
        if (reputationManager != null) {
            reputationManager.save();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        loadExtraConfigs();
        messages.reload();
        tierManager.reload();
        integrationManager.detect();
        leaderboardManager.invalidate();
        nametagManager.updateAll();
        signManager.refreshAllLoaded();
        reputationManager.save();
    }

    public ReputationAPI getApi() {
        return api;
    }

    public MessageUtil getMessages() {
        return messages;
    }

    public FileConfiguration getTiersConfig() {
        return tiersConfig;
    }

    public FileConfiguration getEffectsConfig() {
        return effectsConfig;
    }

    public TierManager getTierManager() {
        return tierManager;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public ReputationManager getReputationManager() {
        return reputationManager;
    }

    public LeaderboardManager getLeaderboardManager() {
        return leaderboardManager;
    }

    public NametagManager getNametagManager() {
        return nametagManager;
    }

    public EffectManager getEffectManager() {
        return effectManager;
    }

    public SignManager getSignManager() {
        return signManager;
    }

    public IntegrationManager getIntegrationManager() {
        return integrationManager;
    }

    private void registerCommand() {
        RepCommand repCommand = new RepCommand(this);
        PluginCommand command = getCommand("rep");
        if (command != null) {
            command.setExecutor(repCommand);
            command.setTabCompleter(repCommand);
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(new ReputationSignListener(this), this);
    }

    private void loadExtraConfigs() {
        tiersConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "tiers.yml"));
        effectsConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "effects.yml"));
    }

    private void saveResourceIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) {
            saveResource(name, false);
        }
    }
}
