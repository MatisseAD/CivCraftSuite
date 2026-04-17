package fr.jachou.civcraft.commands;

import fr.jachou.civcraft.CivCraftPlugin;
import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ReloadResult;
import fr.jachou.civcraft.api.models.SuiteSnapshot;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CivCraftCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of("modules", "status", "doctor", "reload", "version");

    private final CivCraftPlugin plugin;

    public CivCraftCommand(CivCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("civcraft.use")) {
            plugin.messages().send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            handleRoot(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "modules" -> handleModules(sender);
            case "status" -> handleStatus(sender, args);
            case "doctor" -> handleDoctor(sender);
            case "reload" -> handleReload(sender, args);
            case "version" -> handleVersion(sender);
            default -> plugin.messages().send(sender, "usage");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS.stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && ("status".equalsIgnoreCase(args[0]) || "reload".equalsIgnoreCase(args[0]))) {
            List<String> values = new ArrayList<>(plugin.moduleRegistry().getModules().stream().map(CivCraftModule::getName).toList());
            if ("reload".equalsIgnoreCase(args[0])) {
                values.add("all");
            }
            return values.stream()
                    .filter(value -> value.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }

    private void handleRoot(CommandSender sender) {
        SuiteSnapshot snapshot = plugin.moduleRegistry().snapshot();
        long active = snapshot.getModules().stream().filter(CivCraftModule::isEnabledLike).count();
        sender.sendMessage(header("CivCraft Suite"));
        sender.sendMessage(gray("Etat: ") + colorHealth(snapshot));
        sender.sendMessage(gray("Modules actifs: ") + white(String.valueOf(active)) + gray("/") + white(String.valueOf(snapshot.getModules().size())));
        sender.sendMessage(gray("Commandes: ") + white("/civcraft modules") + gray(", ") + white("/civcraft doctor") + gray(", ") + white("/civcraft reload all"));
    }

    private void handleModules(CommandSender sender) {
        sender.sendMessage(header("Modules CivCraft"));
        for (CivCraftModule module : plugin.moduleRegistry().getModules()) {
            sender.sendMessage(statusLine(module));
        }
    }

    private void handleStatus(CommandSender sender, String[] args) {
        if (args.length == 1) {
            SuiteSnapshot snapshot = plugin.moduleRegistry().snapshot();
            sender.sendMessage(header("Status CivCraft"));
            sender.sendMessage(gray("Etat global: ") + colorHealth(snapshot));
            if (snapshot.getIssues().isEmpty()) {
                plugin.messages().send(sender, "doctor-ok");
            } else {
                for (String issue : snapshot.getIssues()) {
                    sender.sendMessage(ChatColor.YELLOW + "- " + issue);
                }
            }
            return;
        }
        Optional<CivCraftModule> module = plugin.moduleRegistry().getModule(args[1]);
        if (module.isEmpty()) {
            plugin.messages().send(sender, "unknown-module", Map.of("module", args[1]));
            return;
        }
        sendModuleDetail(sender, module.get());
    }

    private void handleDoctor(CommandSender sender) {
        if (!sender.hasPermission("civcraft.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        SuiteSnapshot snapshot = plugin.moduleRegistry().snapshot();
        sender.sendMessage(header("CivCraft Doctor"));
        sender.sendMessage(gray("Etat global: ") + colorHealth(snapshot));
        if (snapshot.getIssues().isEmpty()) {
            plugin.messages().send(sender, "doctor-ok");
        } else {
            for (String issue : snapshot.getIssues()) {
                sender.sendMessage(ChatColor.YELLOW + "- " + issue);
            }
        }
        for (CivCraftModule module : snapshot.getModules()) {
            if (!module.isReloadAvailable()) {
                sender.sendMessage(ChatColor.YELLOW + "- " + module.getName() + ": reloadPlugin() absent.");
            }
            if (!module.isApiAvailable() && module.isEnabledLike()) {
                sender.sendMessage(ChatColor.YELLOW + "- " + module.getName() + ": getApi() absent ou vide.");
            }
        }
    }

    private void handleReload(CommandSender sender, String[] args) {
        if (!sender.hasPermission("civcraft.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }
        plugin.messages().send(sender, "reload-start");
        if ("all".equalsIgnoreCase(args[1])) {
            List<ReloadResult> results = plugin.moduleRegistry().reloadAllDetailed();
            sendReloadResults(sender, results);
            return;
        }
        ReloadResult result = plugin.moduleRegistry().reloadModule(args[1]);
        sendReloadResults(sender, List.of(result));
    }

    private void handleVersion(CommandSender sender) {
        sender.sendMessage(header("Versions CivCraft"));
        sender.sendMessage(gray("Core: ") + white(plugin.getDescription().getVersion()));
        for (CivCraftModule module : plugin.moduleRegistry().getModules()) {
            sender.sendMessage(gray(module.getName() + ": ") + white(module.getVersion()));
        }
    }

    private void sendModuleDetail(CommandSender sender, CivCraftModule module) {
        sender.sendMessage(header(module.getName()));
        sender.sendMessage(gray("Etat: ") + colorStatus(module));
        sender.sendMessage(gray("Version: ") + white(module.getVersion()));
        sender.sendMessage(gray("Type: ") + white(module.isRequired() ? "requis" : "optionnel"));
        sender.sendMessage(gray("Commande: ") + white("/" + module.getCommand()));
        sender.sendMessage(gray("Permission admin: ") + white(blank(module.getAdminPermission())));
        sender.sendMessage(gray("API: ") + yesNo(module.isApiAvailable()));
        sender.sendMessage(gray("Reload: ") + yesNo(module.isReloadAvailable()));
        sender.sendMessage(gray("Detail: ") + white(module.getDetail()));
    }

    private void sendReloadResults(CommandSender sender, List<ReloadResult> results) {
        long success = 0L;
        long failed = 0L;
        for (ReloadResult result : results) {
            if (result.isSuccess()) {
                success++;
                plugin.messages().send(sender, "reload-module-success", Map.of(
                        "module", result.getModule(),
                        "message", result.getMessage()
                ));
            } else {
                failed++;
                plugin.messages().send(sender, "reload-module-failed", Map.of(
                        "module", result.getModule(),
                        "message", result.getExceptionSummary().isBlank()
                                ? result.getMessage()
                                : result.getMessage() + " (" + result.getExceptionSummary() + ")"
                ));
            }
        }
        plugin.messages().send(sender, "reload-complete", Map.of(
                "success", String.valueOf(success),
                "failed", String.valueOf(failed)
        ));
    }

    private String statusLine(CivCraftModule module) {
        return colorStatus(module)
                + gray(" | ")
                + white(module.getName())
                + gray(" v")
                + white(module.getVersion())
                + gray(" | ")
                + white(module.isRequired() ? "required" : "optional")
                + gray(" | api=")
                + yesNo(module.isApiAvailable())
                + gray(" reload=")
                + yesNo(module.isReloadAvailable());
    }

    private String colorHealth(SuiteSnapshot snapshot) {
        return switch (snapshot.getHealth()) {
            case OK -> ChatColor.GREEN + "OK";
            case WARN -> ChatColor.YELLOW + "WARN";
            case DEGRADED -> ChatColor.RED + "DEGRADED";
        };
    }

    private String colorStatus(CivCraftModule module) {
        return switch (module.getStatus()) {
            case ENABLED -> ChatColor.GREEN + "ENABLED";
            case EXTERNAL -> ChatColor.AQUA + "EXTERNAL";
            case DEGRADED -> ChatColor.RED + "DEGRADED";
            case DISABLED -> ChatColor.DARK_RED + "DISABLED";
            case MISSING -> ChatColor.GRAY + "MISSING";
        };
    }

    private String yesNo(boolean value) {
        return value ? ChatColor.GREEN + "yes" : ChatColor.RED + "no";
    }

    private String header(String value) {
        return ChatColor.GOLD + "== " + value + " ==";
    }

    private String gray(String value) {
        return ChatColor.GRAY + value;
    }

    private String white(String value) {
        return ChatColor.WHITE + value;
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? "n/a" : value;
    }
}
