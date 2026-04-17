package fr.jachou.epitaph.integrations;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class IntegrationManager {
    private final JavaPlugin plugin;
    private final List<ContextIntegration> integrations = new ArrayList<>();

    public IntegrationManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        integrations.clear();
        if (plugin.getConfig().getBoolean("integrations.reanimatemc.enabled", true)) {
            integrations.add(new ReanimateMCIntegration());
        }
        if (plugin.getConfig().getBoolean("integrations.bountyboard.enabled", true)) {
            integrations.add(new BountyBoardIntegration());
        }
        if (plugin.getConfig().getBoolean("integrations.witness.enabled", true)) {
            integrations.add(new WitnessIntegration());
        }
        if (plugin.getConfig().getBoolean("integrations.reputation.enabled", true)) {
            integrations.add(new ReputationIntegration());
        }
        if (plugin.getConfig().getBoolean("integrations.tribunal.enabled", true)) {
            integrations.add(new TribunalIntegration());
        }
    }

    public void enrich(Player player, GraveContext context) {
        for (ContextIntegration integration : integrations) {
            try {
                integration.enrich(player, context);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                plugin.getLogger().log(Level.FINE, "Integration skipped: " + integration.name(), exception);
            }
        }
    }

    static Plugin plugin(String name) {
        Plugin found = Bukkit.getPluginManager().getPlugin(name);
        return found != null && found.isEnabled() ? found : null;
    }

    static Object api(Plugin plugin) throws ReflectiveOperationException {
        Method method = plugin.getClass().getMethod("getApi");
        return method.invoke(plugin);
    }

    static Object call(Object target, String methodName, Class<?>[] types, Object... args) throws ReflectiveOperationException {
        Method method = target.getClass().getMethod(methodName, types);
        return method.invoke(target, args);
    }

    static String readString(Object target, String... methods) {
        for (String methodName : methods) {
            try {
                Object value = target.getClass().getMethod(methodName).invoke(target);
                if (value != null) {
                    return String.valueOf(value);
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return "";
    }

    static int readInt(Object target, String... methods) {
        for (String methodName : methods) {
            try {
                Object value = target.getClass().getMethod(methodName).invoke(target);
                if (value instanceof Number number) {
                    return number.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return 0;
    }

    interface ContextIntegration {
        String name();

        void enrich(Player player, GraveContext context) throws ReflectiveOperationException;
    }
}
