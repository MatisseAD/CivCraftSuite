package fr.jachou.civcraft;

import fr.jachou.civcraft.api.CivCraftAPI;
import fr.jachou.civcraft.api.DefaultCivCraftAPI;
import fr.jachou.civcraft.commands.CivCraftCommand;
import fr.jachou.civcraft.listeners.PluginLifecycleListener;
import fr.jachou.civcraft.managers.ModuleRegistry;
import fr.jachou.civcraft.utils.MessageUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;

public final class CivCraftPlugin extends JavaPlugin {
    private ModuleRegistry moduleRegistry;
    private CivCraftAPI api;
    private MessageUtil messages;
    private BukkitTask refreshTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceIfMissing("messages.yml");
        messages = new MessageUtil(loadMessages());

        moduleRegistry = new ModuleRegistry(this);
        moduleRegistry.loadDefinitions();
        moduleRegistry.refresh();
        api = new DefaultCivCraftAPI(moduleRegistry);
        getServer().getServicesManager().register(CivCraftAPI.class, api, this, ServicePriority.Normal);

        registerCommand();
        getServer().getPluginManager().registerEvents(new PluginLifecycleListener(this), this);
        startRefreshTask();
        getLogger().info("CivCraft core enabled with " + moduleRegistry.getModules().size() + " tracked modules.");
    }

    @Override
    public void onDisable() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
        getServer().getServicesManager().unregister(CivCraftAPI.class, api);
    }

    public void reloadPlugin() {
        reloadConfig();
        messages.setMessages(loadMessages());
        moduleRegistry.loadDefinitions();
        moduleRegistry.refresh();
        startRefreshTask();
    }

    public CivCraftAPI getApi() {
        return api;
    }

    public ModuleRegistry moduleRegistry() {
        return moduleRegistry;
    }

    public MessageUtil messages() {
        return messages;
    }

    private void registerCommand() {
        PluginCommand command = getCommand("civcraft");
        if (command != null) {
            CivCraftCommand executor = new CivCraftCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    private void startRefreshTask() {
        if (refreshTask != null) {
            refreshTask.cancel();
        }
        long seconds = Math.max(5L, getConfig().getLong("suite.refresh_interval_seconds", 30L));
        refreshTask = getServer().getScheduler().runTaskTimer(this, () -> moduleRegistry.refresh(), 20L * seconds, 20L * seconds);
    }

    private FileConfiguration loadMessages() {
        return YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
    }

    private void saveResourceIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) {
            saveResource(name, false);
        }
    }
}
