package fr.jachou.civcraft.api;

import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ReloadResult;
import fr.jachou.civcraft.api.models.SuiteSnapshot;
import fr.jachou.civcraft.managers.ModuleRegistry;

import java.util.Collection;
import java.util.Optional;

public class DefaultCivCraftAPI implements CivCraftAPI {
    private final ModuleRegistry registry;

    public DefaultCivCraftAPI(ModuleRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Collection<CivCraftModule> getModules() {
        return registry.getModules();
    }

    @Override
    public Optional<CivCraftModule> getModule(String name) {
        return registry.getModule(name);
    }

    @Override
    public boolean isModuleEnabled(String name) {
        return registry.getModule(name).map(CivCraftModule::isEnabledLike).orElse(false);
    }

    @Override
    public Optional<Object> getModuleApi(String name) {
        return registry.getModuleApi(name);
    }

    @Override
    public SuiteSnapshot getSnapshot() {
        return registry.snapshot();
    }

    @Override
    public ReloadResult reloadModule(String name) {
        return registry.reloadModule(name);
    }

    @Override
    public ReloadResult reloadAll() {
        return registry.reloadAllSummary();
    }
}
