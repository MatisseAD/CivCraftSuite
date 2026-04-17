package fr.jachou.witness;

import fr.jachou.witness.api.DefaultWitnessAPI;
import fr.jachou.witness.api.WitnessAPI;
import fr.jachou.witness.commands.WitnessCommand;
import fr.jachou.witness.integrations.IntegrationManager;
import fr.jachou.witness.listeners.BlockBreakListener;
import fr.jachou.witness.listeners.BlockIgniteListener;
import fr.jachou.witness.listeners.EntityDamageListener;
import fr.jachou.witness.listeners.InventoryOpenListener;
import fr.jachou.witness.listeners.PlayerDeathListener;
import fr.jachou.witness.listeners.ReportDepositListener;
import fr.jachou.witness.managers.CrimeManager;
import fr.jachou.witness.managers.RecordManager;
import fr.jachou.witness.managers.ReportManager;
import fr.jachou.witness.managers.WitnessDetector;
import fr.jachou.witness.managers.ZoneManager;
import fr.jachou.witness.storage.YamlStorage;
import fr.jachou.witness.utils.MessageUtil;
import java.io.File;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class WitnessPlugin extends JavaPlugin {
    private static WitnessPlugin instance;

    private MessageUtil messages;
    private File crimeTypesFile;
    private FileConfiguration crimeTypes;
    private IntegrationManager integrationManager;
    private RecordManager recordManager;
    private WitnessDetector witnessDetector;
    private ReportManager reportManager;
    private ZoneManager zoneManager;
    private CrimeManager crimeManager;
    private WitnessAPI api;

    public static WitnessPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResourceIfMissing("crime-types.yml");
        saveResourceIfMissing("crime-messages.yml");
        loadCrimeTypes();

        messages = new MessageUtil(this);
        integrationManager = new IntegrationManager(this);
        recordManager = new RecordManager(this, new YamlStorage(this));
        witnessDetector = new WitnessDetector(this);
        reportManager = new ReportManager(this);
        zoneManager = new ZoneManager(this);
        crimeManager = new CrimeManager(this, witnessDetector);
        api = new DefaultWitnessAPI(crimeManager, recordManager);

        recordManager.load();
        integrationManager.detect();
        registerCommand();
        registerListeners();
        getLogger().info("Witness enabled with " + recordManager.getAllCrimes().size() + " stored crime reports.");
    }

    @Override
    public void onDisable() {
        if (recordManager != null) {
            recordManager.save();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        loadCrimeTypes();
        messages.reload();
        integrationManager.detect();
        recordManager.save();
    }

    public WitnessAPI getApi() {
        return api;
    }

    public MessageUtil getMessages() {
        return messages;
    }

    public FileConfiguration getCrimeTypes() {
        return crimeTypes;
    }

    public IntegrationManager getIntegrationManager() {
        return integrationManager;
    }

    public RecordManager getRecordManager() {
        return recordManager;
    }

    public ReportManager getReportManager() {
        return reportManager;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public CrimeManager getCrimeManager() {
        return crimeManager;
    }

    private void registerCommand() {
        WitnessCommand commandHandler = new WitnessCommand(this);
        PluginCommand command = getCommand("witness");
        if (command != null) {
            command.setExecutor(commandHandler);
            command.setTabCompleter(commandHandler);
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityDamageListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockIgniteListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryOpenListener(this), this);
        getServer().getPluginManager().registerEvents(new ReportDepositListener(this), this);
    }

    private void loadCrimeTypes() {
        crimeTypesFile = new File(getDataFolder(), "crime-types.yml");
        crimeTypes = YamlConfiguration.loadConfiguration(crimeTypesFile);
    }

    private void saveResourceIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) {
            saveResource(name, false);
        }
    }
}
