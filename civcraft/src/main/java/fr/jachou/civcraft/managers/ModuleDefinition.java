package fr.jachou.civcraft.managers;

class ModuleDefinition {
    private final String name;
    private final boolean required;
    private final String command;
    private final String adminPermission;
    private final boolean external;

    ModuleDefinition(String name, boolean required, String command, String adminPermission, boolean external) {
        this.name = name;
        this.required = required;
        this.command = command;
        this.adminPermission = adminPermission;
        this.external = external;
    }

    String name() {
        return name;
    }

    boolean required() {
        return required;
    }

    String command() {
        return command;
    }

    String adminPermission() {
        return adminPermission;
    }

    boolean external() {
        return external;
    }
}
