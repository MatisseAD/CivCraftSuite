package fr.jachou.civcraft.managers;

import fr.jachou.civcraft.CivCraftPlugin;
import fr.jachou.civcraft.api.events.CivCraftModuleStatusChangeEvent;
import fr.jachou.civcraft.api.events.CivCraftSuiteReloadEvent;
import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ModuleStatus;
import fr.jachou.civcraft.api.models.ReloadResult;
import fr.jachou.civcraft.api.models.SuiteSnapshot;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class ModuleRegistry {
    private static final List<String> KNOWN_MODULES = List.of(
            "BountyBoard", "Witness", "Reputation", "Tribunal", "Epitaph", "ReanimateMC"
    );

    private final CivCraftPlugin plugin;
    private final HealthManager healthManager = new HealthManager();
    private final Map<String, ModuleDefinition> definitions = new LinkedHashMap<>();
    private final Map<String, ModuleAdapter> adapters = new LinkedHashMap<>();
    private final Map<String, CivCraftModule> modules = new LinkedHashMap<>();

    public ModuleRegistry(CivCraftPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadDefinitions() {
        definitions.clear();
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("modules");
        for (String name : KNOWN_MODULES) {
            ConfigurationSection section = root == null ? null : root.getConfigurationSection(name);
            boolean required = section == null ? !"ReanimateMC".equals(name) : section.getBoolean("required", !"ReanimateMC".equals(name));
            String command = section == null ? name.toLowerCase(Locale.ROOT) : section.getString("command", name.toLowerCase(Locale.ROOT));
            String permission = section == null ? "" : section.getString("admin_permission", "");
            definitions.put(key(name), new ModuleDefinition(name, required, command, permission, "ReanimateMC".equals(name)));
        }
    }

    public void refresh() {
        Map<String, ModuleStatus> previous = new LinkedHashMap<>();
        for (Map.Entry<String, CivCraftModule> entry : modules.entrySet()) {
            previous.put(entry.getKey(), entry.getValue().getStatus());
        }

        adapters.clear();
        modules.clear();
        for (ModuleDefinition definition : definitions.values()) {
            ModuleAdapter adapter = new ModuleAdapter(definition, Bukkit.getPluginManager().getPlugin(definition.name()));
            adapters.put(key(definition.name()), adapter);
            CivCraftModule module = describe(adapter);
            modules.put(key(module.getName()), module);
            ModuleStatus previousStatus = previous.get(key(module.getName()));
            if (previousStatus != null && previousStatus != module.getStatus()) {
                Bukkit.getPluginManager().callEvent(new CivCraftModuleStatusChangeEvent(module, previousStatus, module.getStatus()));
            }
        }
    }

    public Collection<CivCraftModule> getModules() {
        return List.copyOf(modules.values());
    }

    public Optional<CivCraftModule> getModule(String name) {
        return Optional.ofNullable(modules.get(key(name)));
    }

    public Optional<Object> getModuleApi(String name) {
        ModuleAdapter adapter = adapters.get(key(name));
        return adapter == null ? Optional.empty() : adapter.getApi();
    }

    public SuiteSnapshot snapshot() {
        boolean optionalWarnings = plugin.getConfig().getBoolean("suite.show_optional_warnings", true);
        return healthManager.snapshot(getModules(), optionalWarnings);
    }

    public ReloadResult reloadModule(String name) {
        ModuleAdapter adapter = adapters.get(key(name));
        if (adapter == null) {
            return ReloadResult.failure(name, "unknown module", null);
        }
        ReloadResult result = adapter.reload();
        refresh();
        Bukkit.getPluginManager().callEvent(new CivCraftSuiteReloadEvent(List.of(result), snapshot()));
        return result;
    }

    public List<ReloadResult> reloadAllDetailed() {
        List<ReloadResult> results = new ArrayList<>();
        for (String name : plugin.getConfig().getStringList("reload_order")) {
            ModuleAdapter adapter = adapters.get(key(name));
            if (adapter == null) {
                results.add(ReloadResult.failure(name, "unknown module", null));
            } else {
                results.add(adapter.reload());
            }
        }
        refresh();
        Bukkit.getPluginManager().callEvent(new CivCraftSuiteReloadEvent(results, snapshot()));
        return results;
    }

    public ReloadResult reloadAllSummary() {
        List<ReloadResult> results = reloadAllDetailed();
        long success = results.stream().filter(ReloadResult::isSuccess).count();
        long failed = results.size() - success;
        if (failed == 0L) {
            return ReloadResult.success("all", success + " module(s) recharges");
        }
        return ReloadResult.failure("all", success + " succes, " + failed + " echec(s)", null);
    }

    private CivCraftModule describe(ModuleAdapter adapter) {
        ModuleDefinition definition = adapter.definition();
        ModuleStatus status;
        String detail = "";
        if (!adapter.exists()) {
            status = ModuleStatus.MISSING;
            detail = "Plugin absent.";
        } else if (!adapter.enabled()) {
            status = ModuleStatus.DISABLED;
            detail = "Plugin present mais desactive.";
        } else if (definition.external()) {
            status = ModuleStatus.EXTERNAL;
            detail = "Integration externe active.";
        } else if (adapter.operational().isPresent() && !adapter.operational().orElse(true)) {
            status = ModuleStatus.DEGRADED;
            detail = "isOperational() retourne false.";
        } else {
            status = ModuleStatus.ENABLED;
            detail = "Module actif.";
        }
        return new CivCraftModule(
                definition.name(),
                adapter.version(),
                status,
                definition.required(),
                definition.command(),
                definition.adminPermission(),
                adapter.hasApi(),
                adapter.hasReload(),
                detail
        );
    }

    private String key(String name) {
        return name == null ? "" : name.toLowerCase(Locale.ROOT);
    }
}
