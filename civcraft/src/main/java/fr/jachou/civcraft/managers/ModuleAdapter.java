package fr.jachou.civcraft.managers;

import fr.jachou.civcraft.api.models.ReloadResult;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

class ModuleAdapter {
    private final ModuleDefinition definition;
    private final Plugin plugin;
    private final Method getApiMethod;
    private final Method reloadMethod;
    private final Method operationalMethod;

    ModuleAdapter(ModuleDefinition definition, Plugin plugin) {
        this.definition = definition;
        this.plugin = plugin;
        this.getApiMethod = method("getApi");
        this.reloadMethod = method("reloadPlugin");
        this.operationalMethod = method("isOperational");
    }

    ModuleDefinition definition() {
        return definition;
    }

    Plugin plugin() {
        return plugin;
    }

    boolean exists() {
        return plugin != null;
    }

    boolean enabled() {
        return plugin != null && plugin.isEnabled();
    }

    String version() {
        return plugin == null ? "missing" : plugin.getDescription().getVersion();
    }

    boolean hasApi() {
        return getApiMethod != null && getApi().isPresent();
    }

    boolean hasReload() {
        return reloadMethod != null;
    }

    Optional<Object> getApi() {
        if (plugin == null || getApiMethod == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(getApiMethod.invoke(plugin));
        } catch (IllegalAccessException | InvocationTargetException ignored) {
            return Optional.empty();
        }
    }

    Optional<Boolean> operational() {
        if (plugin == null || operationalMethod == null) {
            return Optional.empty();
        }
        try {
            Object value = operationalMethod.invoke(plugin);
            return value instanceof Boolean bool ? Optional.of(bool) : Optional.empty();
        } catch (IllegalAccessException | InvocationTargetException ignored) {
            return Optional.empty();
        }
    }

    ReloadResult reload() {
        if (!exists()) {
            return ReloadResult.failure(definition.name(), "module missing", null);
        }
        if (!enabled()) {
            return ReloadResult.failure(definition.name(), "module disabled", null);
        }
        if (reloadMethod == null) {
            return ReloadResult.failure(definition.name(), "reloadPlugin() unavailable", null);
        }
        try {
            reloadMethod.invoke(plugin);
            return ReloadResult.success(definition.name(), "reloadPlugin() executed");
        } catch (IllegalAccessException exception) {
            return ReloadResult.failure(definition.name(), "reloadPlugin() inaccessible", exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getTargetException() == null ? exception : exception.getTargetException();
            return ReloadResult.failure(definition.name(), "reloadPlugin() failed", cause);
        }
    }

    private Method method(String name) {
        if (plugin == null) {
            return null;
        }
        try {
            return plugin.getClass().getMethod(name);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }
}
