package fr.jachou.tribunal.integrations;

import fr.jachou.tribunal.TribunalPlugin;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class BountyBoardIntegration {
    private static final UUID TRIBUNAL_SYSTEM_UUID = UUID.nameUUIDFromBytes("Tribunal".getBytes(StandardCharsets.UTF_8));

    private final TribunalPlugin tribunal;
    private final Plugin plugin;

    public BountyBoardIntegration(TribunalPlugin tribunal, Plugin plugin) {
        this.tribunal = tribunal;
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public void createContumaceBounty(UUID accused) {
        if (!isAvailable()) {
            return;
        }
        try {
            Object api = plugin.getClass().getMethod("getApi").invoke(plugin);
            Method placeBounty = api.getClass().getMethod("placeBounty", UUID.class, UUID.class, List.class);
            placeBounty.invoke(api, TRIBUNAL_SYSTEM_UUID, accused, List.of(new ItemStack(Material.GOLD_INGOT, 8)));
        } catch (ReflectiveOperationException exception) {
            tribunal.getLogger().warning("Unable to create BountyBoard contumace bounty: " + exception.getMessage());
        }
    }

    public void cancelBounty(UUID poster, UUID accused) {
        if (!isAvailable()) {
            return;
        }
        try {
            Object api = plugin.getClass().getMethod("getApi").invoke(plugin);
            Method cancelBounty = api.getClass().getMethod("cancelBounty", UUID.class, UUID.class);
            cancelBounty.invoke(api, poster, accused);
        } catch (ReflectiveOperationException exception) {
            tribunal.getLogger().fine("Unable to cancel BountyBoard bounty: " + exception.getMessage());
        }
    }
}
