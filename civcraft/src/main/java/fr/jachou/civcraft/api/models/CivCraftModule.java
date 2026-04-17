package fr.jachou.civcraft.api.models;

public class CivCraftModule {
    private final String name;
    private final String version;
    private final ModuleStatus status;
    private final boolean required;
    private final String command;
    private final String adminPermission;
    private final boolean apiAvailable;
    private final boolean reloadAvailable;
    private final String detail;

    public CivCraftModule(String name, String version, ModuleStatus status, boolean required, String command,
                          String adminPermission, boolean apiAvailable, boolean reloadAvailable, String detail) {
        this.name = name;
        this.version = version;
        this.status = status;
        this.required = required;
        this.command = command;
        this.adminPermission = adminPermission;
        this.apiAvailable = apiAvailable;
        this.reloadAvailable = reloadAvailable;
        this.detail = detail;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public ModuleStatus getStatus() {
        return status;
    }

    public boolean isRequired() {
        return required;
    }

    public String getCommand() {
        return command;
    }

    public String getAdminPermission() {
        return adminPermission;
    }

    public boolean isApiAvailable() {
        return apiAvailable;
    }

    public boolean isReloadAvailable() {
        return reloadAvailable;
    }

    public String getDetail() {
        return detail;
    }

    public boolean isEnabledLike() {
        return status == ModuleStatus.ENABLED || status == ModuleStatus.EXTERNAL;
    }
}
