package fr.jachou.tribunal;

import fr.jachou.tribunal.api.DefaultTribunalAPI;
import fr.jachou.tribunal.api.TribunalAPI;
import fr.jachou.tribunal.commands.TribunalCommand;
import fr.jachou.tribunal.integrations.IntegrationManager;
import fr.jachou.tribunal.listeners.PlayerChatListener;
import fr.jachou.tribunal.listeners.PlayerInteractListener;
import fr.jachou.tribunal.listeners.PlayerMoveListener;
import fr.jachou.tribunal.listeners.PlayerQuitListener;
import fr.jachou.tribunal.managers.ChatManager;
import fr.jachou.tribunal.managers.ElectionManager;
import fr.jachou.tribunal.managers.JuryManager;
import fr.jachou.tribunal.managers.PrisonManager;
import fr.jachou.tribunal.managers.RoomManager;
import fr.jachou.tribunal.managers.SentenceManager;
import fr.jachou.tribunal.managers.TrialManager;
import fr.jachou.tribunal.storage.StorageProvider;
import fr.jachou.tribunal.storage.YamlStorage;
import fr.jachou.tribunal.utils.MessageUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class TribunalPlugin extends JavaPlugin {
    private static TribunalPlugin instance;

    private MessageUtil messages;
    private StorageProvider storage;
    private IntegrationManager integrationManager;
    private RoomManager roomManager;
    private PrisonManager prisonManager;
    private ElectionManager electionManager;
    private JuryManager juryManager;
    private ChatManager chatManager;
    private SentenceManager sentenceManager;
    private TrialManager trialManager;
    private TribunalAPI api;
    private boolean operational;

    public static TribunalPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResourceIfMissing("messages.yml");
        messages = new MessageUtil(this);
        storage = new YamlStorage(this);
        integrationManager = new IntegrationManager(this);
        roomManager = new RoomManager(this);
        prisonManager = new PrisonManager(this);
        electionManager = new ElectionManager(this);
        juryManager = new JuryManager(this);
        chatManager = new ChatManager(this);
        sentenceManager = new SentenceManager(this);
        trialManager = new TrialManager(this, storage);

        integrationManager.detect();
        operational = !getConfig().getBoolean("tribunal.disable_without_witness", true) || integrationManager.isWitnessEnabled();
        if (!operational) {
            getLogger().warning("Witness is required by config; Tribunal will load in read-only command mode.");
        }

        roomManager.load(storage.loadRooms());
        prisonManager.load(storage.loadPrisonTerms());
        electionManager.load(storage.loadJudges());
        trialManager.load();
        api = new DefaultTribunalAPI(trialManager, prisonManager, electionManager);

        registerCommand();
        registerListeners();
        getServer().getScheduler().runTaskTimer(this, () -> {
            prisonManager.tick();
            trialManager.tickConvocations();
        }, 20L * 60L, 20L * 60L);
        getLogger().info("Tribunal enabled with " + trialManager.getAllTrials().size() + " stored trials.");
    }

    @Override
    public void onDisable() {
        if (trialManager != null) {
            trialManager.save();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        messages.reload();
        integrationManager.detect();
        operational = !getConfig().getBoolean("tribunal.disable_without_witness", true) || integrationManager.isWitnessEnabled();
        trialManager.save();
    }

    public TribunalAPI getApi() {
        return api;
    }

    public boolean isOperational() {
        return operational;
    }

    public MessageUtil getMessages() {
        return messages;
    }

    public IntegrationManager getIntegrationManager() {
        return integrationManager;
    }

    public RoomManager getRoomManager() {
        return roomManager;
    }

    public PrisonManager getPrisonManager() {
        return prisonManager;
    }

    public ElectionManager getElectionManager() {
        return electionManager;
    }

    public JuryManager getJuryManager() {
        return juryManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public SentenceManager getSentenceManager() {
        return sentenceManager;
    }

    public TrialManager getTrialManager() {
        return trialManager;
    }

    private void registerCommand() {
        TribunalCommand commandHandler = new TribunalCommand(this);
        PluginCommand command = getCommand("tribunal");
        if (command != null) {
            command.setExecutor(commandHandler);
            command.setTabCompleter(commandHandler);
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerChatListener(this), this);
    }

    private void saveResourceIfMissing(String resource) {
        java.io.File file = new java.io.File(getDataFolder(), resource);
        if (!file.exists()) {
            saveResource(resource, false);
        }
    }
}
