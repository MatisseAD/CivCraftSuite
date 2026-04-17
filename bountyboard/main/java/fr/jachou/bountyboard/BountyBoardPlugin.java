package fr.jachou.bountyboard;

import fr.jachou.bountyboard.api.BountyBoardAPI;
import fr.jachou.bountyboard.api.DefaultBountyBoardAPI;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyStatus;
import fr.jachou.bountyboard.commands.BountyBoardCommand;
import fr.jachou.bountyboard.integrations.IntegrationManager;
import fr.jachou.bountyboard.listeners.PlayerDeathListener;
import fr.jachou.bountyboard.listeners.PlayerInteractListener;
import fr.jachou.bountyboard.listeners.PlayerQuitListener;
import fr.jachou.bountyboard.managers.ArmorStandManager;
import fr.jachou.bountyboard.managers.BountyManager;
import fr.jachou.bountyboard.managers.SignManager;
import fr.jachou.bountyboard.managers.TokenManager;
import fr.jachou.bountyboard.storage.YamlStorage;
import fr.jachou.bountyboard.utils.MessageUtils;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class BountyBoardPlugin extends JavaPlugin {
    private static BountyBoardPlugin instance;

    private MessageUtils messages;
    private IntegrationManager integrationManager;
    private BountyManager bountyManager;
    private TokenManager tokenManager;
    private SignManager signManager;
    private ArmorStandManager armorStandManager;
    private BountyBoardAPI api;
    private BountyBoardCommand commandHandler;

    public static BountyBoardPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        messages = new MessageUtils(this);
        integrationManager = new IntegrationManager(this);
        bountyManager = new BountyManager(this, new YamlStorage(this));
        tokenManager = new TokenManager(this);
        signManager = new SignManager(this);
        armorStandManager = new ArmorStandManager(this);
        api = new DefaultBountyBoardAPI(bountyManager);

        bountyManager.load();
        integrationManager.detect();

        commandHandler = new BountyBoardCommand(this);
        PluginCommand command = getCommand("bountyboard");
        if (command != null) {
            command.setExecutor(commandHandler);
            command.setTabCompleter(commandHandler);
        }

        getServer().getPluginManager().registerEvents(commandHandler, this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this, commandHandler), this);

        startTasks();
        getServer().getScheduler().runTask(this, () -> armorStandManager.refreshAll());
        getLogger().info("BountyBoard enabled with " + bountyManager.getAllBounties().size() + " stored bounties.");
    }

    @Override
    public void onDisable() {
        if (bountyManager != null) {
            bountyManager.save();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        messages.reload();
        integrationManager.detect();
        bountyManager.expireDueBounties();
        armorStandManager.refreshAll();
    }

    public BountyBoardAPI getApi() {
        return api;
    }

    public MessageUtils getMessages() {
        return messages;
    }

    public IntegrationManager getIntegrationManager() {
        return integrationManager;
    }

    public BountyManager getBountyManager() {
        return bountyManager;
    }

    public TokenManager getTokenManager() {
        return tokenManager;
    }

    public SignManager getSignManager() {
        return signManager;
    }

    public ArmorStandManager getArmorStandManager() {
        return armorStandManager;
    }

    private void startTasks() {
        getServer().getScheduler().runTaskTimer(this, () -> bountyManager.expireDueBounties(), 20L * 60L, 20L * 60L * 5L);
        getServer().getScheduler().runTaskTimer(this, this::spawnBoardParticles, 40L, 40L);
    }

    private void spawnBoardParticles() {
        if (!getConfig().getBoolean("bountyboard.particles_enabled", true)) {
            return;
        }
        int radius = Math.max(1, getConfig().getInt("bountyboard.particles_radius", 5));
        Particle.DustOptions dust = new Particle.DustOptions(Color.ORANGE, 1.0f);
        for (BountyEntry entry : bountyManager.getAllBounties()) {
            if (entry.getStatus() != BountyStatus.ACTIVE || entry.getRawBoardLocation() == null) {
                continue;
            }
            Location location = entry.getRawBoardLocation();
            if (location.getWorld() == null) {
                continue;
            }
            boolean nearby = false;
            for (Player player : location.getWorld().getPlayers()) {
                if (player.getLocation().distanceSquared(location) <= radius * radius) {
                    nearby = true;
                    break;
                }
            }
            if (nearby) {
                location.getWorld().spawnParticle(Particle.REDSTONE, location.clone().add(0.5, 0.9, 0.5), 3, 0.25, 0.35, 0.25, 0.0, dust);
            }
        }
    }
}
