package fr.jachou.witness.integrations;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.utils.LocationUtil;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class BountyBoardIntegration {
    private static final UUID WITNESS_SYSTEM_UUID = UUID.nameUUIDFromBytes("Witness".getBytes(StandardCharsets.UTF_8));

    private final WitnessPlugin witnessPlugin;
    private final Plugin plugin;

    public BountyBoardIntegration(WitnessPlugin witnessPlugin, Plugin plugin) {
        this.witnessPlugin = witnessPlugin;
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public boolean createManualBounty(Player reporter, CrimeRecord record) {
        if (!isAvailable()) {
            return false;
        }
        Object bountyEntry = placeBounty(reporter.getUniqueId(), record);
        if (bountyEntry == null) {
            return false;
        }
        ItemStack boardItem = createBoardItem(bountyEntry);
        if (boardItem != null) {
            reporter.getInventory().addItem(boardItem).values()
                .forEach(leftover -> reporter.getWorld().dropItemNaturally(reporter.getLocation(), leftover));
        }
        return true;
    }

    public void createAutomaticBounty(CrimeRecord record) {
        if (!isAvailable()) {
            return;
        }
        Object bountyEntry = placeBounty(WITNESS_SYSTEM_UUID, record);
        if (bountyEntry != null) {
            witnessPlugin.getLogger().info("Prepared BountyBoard bounty for report #" + record.getReportId()
                + " at " + LocationUtil.format(record.getRawLocation()));
        }
    }

    private Object placeBounty(UUID poster, CrimeRecord record) {
        try {
            Object api = plugin.getClass().getMethod("getApi").invoke(plugin);
            Method placeBounty = api.getClass().getMethod("placeBounty", UUID.class, UUID.class, List.class);
            return placeBounty.invoke(api, poster, record.getCriminal(), List.of(createReward()));
        } catch (ReflectiveOperationException exception) {
            witnessPlugin.getLogger().warning("BountyBoard integration failed: " + exception.getMessage());
            return null;
        }
    }

    private ItemStack createBoardItem(Object bountyEntry) {
        try {
            Object signManager = plugin.getClass().getMethod("getSignManager").invoke(plugin);
            Method createBoardItem = signManager.getClass().getMethod("createBoardItem", bountyEntry.getClass());
            Object result = createBoardItem.invoke(signManager, bountyEntry);
            return result instanceof ItemStack itemStack ? itemStack : null;
        } catch (ReflectiveOperationException exception) {
            witnessPlugin.getLogger().warning("Unable to create BountyBoard sign item: " + exception.getMessage());
            return null;
        }
    }

    private ItemStack createReward() {
        String materialName = witnessPlugin.getConfig().getString("integration.bountyboard.auto_bounty_reward_item", "GOLD_INGOT");
        Material material = Material.matchMaterial(materialName);
        int amount = Math.max(1, witnessPlugin.getConfig().getInt("integration.bountyboard.auto_bounty_reward_amount", 5));
        return new ItemStack(material == null ? Material.GOLD_INGOT : material, amount);
    }
}
