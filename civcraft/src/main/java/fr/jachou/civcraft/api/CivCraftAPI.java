package fr.jachou.civcraft.api;

import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ReloadResult;
import fr.jachou.civcraft.api.models.SuiteSnapshot;

import java.util.Collection;
import java.util.Optional;

public interface CivCraftAPI {
    Collection<CivCraftModule> getModules();

    Optional<CivCraftModule> getModule(String name);

    boolean isModuleEnabled(String name);

    Optional<Object> getModuleApi(String name);

    SuiteSnapshot getSnapshot();

    ReloadResult reloadModule(String name);

    ReloadResult reloadAll();
}
