package fr.jachou.civcraft.managers;

import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ModuleStatus;
import fr.jachou.civcraft.api.models.SuiteHealth;
import fr.jachou.civcraft.api.models.SuiteSnapshot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

class HealthManager {
    SuiteSnapshot snapshot(Collection<CivCraftModule> modules, boolean showOptionalWarnings) {
        List<String> issues = new ArrayList<>();
        SuiteHealth health = SuiteHealth.OK;

        for (CivCraftModule module : modules) {
            if (module.isRequired() && module.getStatus() == ModuleStatus.MISSING) {
                issues.add(module.getName() + " requis mais absent.");
                health = SuiteHealth.DEGRADED;
                continue;
            }
            if (module.isRequired() && module.getStatus() == ModuleStatus.DISABLED) {
                issues.add(module.getName() + " requis mais desactive.");
                health = SuiteHealth.DEGRADED;
                continue;
            }
            if (module.isRequired() && module.getStatus() == ModuleStatus.DEGRADED) {
                issues.add(module.getName() + " charge mais degrade: " + module.getDetail());
                health = SuiteHealth.DEGRADED;
                continue;
            }
            if (!module.isRequired() && module.getStatus() == ModuleStatus.MISSING && showOptionalWarnings) {
                issues.add(module.getName() + " optionnel absent.");
                if (health == SuiteHealth.OK) {
                    health = SuiteHealth.WARN;
                }
                continue;
            }
            if (module.isEnabledLike() && (!module.isApiAvailable() || !module.isReloadAvailable()) && showOptionalWarnings) {
                issues.add(module.getName() + " actif avec API/reload partiel.");
                if (health == SuiteHealth.OK) {
                    health = SuiteHealth.WARN;
                }
            }
        }
        return new SuiteSnapshot(modules, health, Instant.now(), issues);
    }
}
