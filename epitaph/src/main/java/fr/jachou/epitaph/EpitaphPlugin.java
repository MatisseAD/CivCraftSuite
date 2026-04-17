package fr.jachou.epitaph;

import fr.jachou.epitaph.api.DefaultEpitaphAPI;
import fr.jachou.epitaph.api.EpitaphAPI;
import fr.jachou.epitaph.commands.EpitaphCommand;
import fr.jachou.epitaph.integrations.IntegrationManager;
import fr.jachou.epitaph.listeners.InventoryCloseListener;
import fr.jachou.epitaph.listeners.PlayerChatListener;
import fr.jachou.epitaph.listeners.PlayerDeathListener;
import fr.jachou.epitaph.listeners.PlayerInteractListener;
import fr.jachou.epitaph.listeners.PlayerMoveListener;
import fr.jachou.epitaph.managers.BookManager;
import fr.jachou.epitaph.managers.CemeteryManager;
import fr.jachou.epitaph.managers.ContextBuilder;
import fr.jachou.epitaph.managers.GraveBuilder;
import fr.jachou.epitaph.managers.GraveDegradationManager;
import fr.jachou.epitaph.managers.GraveManager;
import fr.jachou.epitaph.managers.LastWordsManager;
import fr.jachou.epitaph.storage.SqliteStorage;
import fr.jachou.epitaph.storage.StorageProvider;
import fr.jachou.epitaph.storage.YamlStorage;
import fr.jachou.epitaph.utils.MessageUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class EpitaphPlugin extends JavaPlugin {
    private EpitaphAPI api;
    private MessageUtil messages;
    private GraveManager graveManager;
    private CemeteryManager cemeteryManager;
    private BookManager bookManager;
    private LastWordsManager lastWordsManager;
    private ContextBuilder contextBuilder;
    private IntegrationManager integrationManager;
    private GraveDegradationManager degradationManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        reloadMessages();

        integrationManager = new IntegrationManager(this);
        integrationManager.load();
        lastWordsManager = new LastWordsManager(this);
        contextBuilder = new ContextBuilder(lastWordsManager, integrationManager);
        cemeteryManager = new CemeteryManager(this);
        GraveBuilder graveBuilder = new GraveBuilder(this);
        StorageProvider storage = storageProvider();
        graveManager = new GraveManager(this, storage, graveBuilder, cemeteryManager);
        graveManager.load();
        bookManager = new BookManager(graveManager);
        api = new DefaultEpitaphAPI(graveManager, contextBuilder);

        registerCommands();
        registerListeners();

        degradationManager = new GraveDegradationManager(this, graveManager);
        degradationManager.start();
        getLogger().info("Epitaph enabled.");
    }

    @Override
    public void onDisable() {
        if (degradationManager != null) {
            degradationManager.stop();
        }
        if (graveManager != null) {
            graveManager.save();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        reloadMessages();
        if (integrationManager != null) {
            integrationManager.load();
        }
        if (degradationManager != null) {
            degradationManager.start();
        }
    }

    public EpitaphAPI getApi() {
        return api;
    }

    public MessageUtil messages() {
        return messages;
    }

    public GraveManager graveManager() {
        return graveManager;
    }

    public CemeteryManager cemeteryManager() {
        return cemeteryManager;
    }

    public BookManager bookManager() {
        return bookManager;
    }

    public LastWordsManager lastWordsManager() {
        return lastWordsManager;
    }

    public ContextBuilder contextBuilder() {
        return contextBuilder;
    }

    private void reloadMessages() {
        File file = new File(getDataFolder(), "messages.yml");
        FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        this.messages = new MessageUtil(configuration);
    }

    private StorageProvider storageProvider() {
        if ("sqlite".equalsIgnoreCase(getConfig().getString("epitaph.storage", "yaml"))) {
            return new SqliteStorage(this);
        }
        return new YamlStorage(this);
    }

    private void registerCommands() {
        PluginCommand command = getCommand("epitaph");
        if (command != null) {
            EpitaphCommand executor = new EpitaphCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerChatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryCloseListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
    }
}
