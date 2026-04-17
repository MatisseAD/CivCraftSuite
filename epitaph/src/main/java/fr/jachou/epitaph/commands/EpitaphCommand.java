package fr.jachou.epitaph.commands;

import fr.jachou.epitaph.EpitaphPlugin;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveState;
import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class EpitaphCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of(
            "find", "visit", "list", "book", "stats", "retrieve", "remove", "restore", "cemetery", "reload"
    );

    private final EpitaphPlugin plugin;

    public EpitaphCommand(EpitaphPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("epitaph.use")) {
            plugin.messages().send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "find" -> handleFind(sender, args);
            case "visit" -> handleVisit(sender, args);
            case "list" -> handleList(sender, args);
            case "book" -> handleBook(sender, args);
            case "stats" -> handleStats(sender);
            case "retrieve" -> handleRetrieve(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "restore" -> handleRestore(sender, args);
            case "cemetery" -> handleCemetery(sender, args);
            case "reload" -> handleReload(sender);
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
        if (args.length == 2 && "cemetery".equalsIgnoreCase(args[0])) {
            return List.of("set", "info").stream()
                    .filter(value -> value.startsWith(args[1].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && List.of("find", "visit", "list", "book", "retrieve", "remove").contains(args[0].toLowerCase())) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(value -> value.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }

    private void handleFind(CommandSender sender, String[] args) {
        Optional<Grave> grave = args.length >= 2
                ? findActive(args[1])
                : self(sender).flatMap(player -> plugin.graveManager().getActiveGrave(player.getUniqueId()));
        if (grave.isEmpty()) {
            plugin.messages().send(sender, "grave-missing");
            return;
        }
        Grave found = grave.get();
        plugin.messages().send(sender, "grave-found", Map.of(
                "player", found.getOwnerName(),
                "location", LocationUtil.display(found.getLocation()),
                "state", found.getState().name()
        ));
    }

    private void handleVisit(CommandSender sender, String[] args) {
        Player player = requirePlayer(sender);
        if (player == null) {
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }
        Optional<Grave> grave = findActive(args[1]);
        if (grave.isEmpty() || grave.get().getLocation() == null) {
            plugin.messages().send(sender, "grave-missing");
            return;
        }
        player.teleport(grave.get().getLocation().clone().add(0.5, 0.0, 0.5));
        handleFind(sender, new String[]{"find", args[1]});
    }

    private void handleList(CommandSender sender, String[] args) {
        UUID target = args.length >= 2 ? resolvePlayerId(args[1]) : self(sender).map(Player::getUniqueId).orElse(null);
        if (target == null) {
            plugin.messages().send(sender, "invalid-player");
            return;
        }
        List<Grave> history = plugin.graveManager().getHistory(target);
        if (history.isEmpty()) {
            plugin.messages().send(sender, "grave-missing");
            return;
        }
        sender.sendMessage("Epitaph - historique (" + history.size() + ")");
        for (Grave grave : history.stream().limit(8).toList()) {
            sender.sendMessage("- " + grave.getId().toString().substring(0, 8)
                    + " " + grave.getOwnerName()
                    + " " + grave.getState()
                    + " " + LocationUtil.display(grave.getLocation()));
        }
    }

    private void handleBook(CommandSender sender, String[] args) {
        Player player = requirePlayer(sender);
        if (player == null) {
            return;
        }
        UUID target = args.length >= 2 ? resolvePlayerId(args[1]) : player.getUniqueId();
        if (target == null) {
            plugin.messages().send(sender, "invalid-player");
            return;
        }
        player.getInventory().addItem(plugin.bookManager().createBook(target));
    }

    private void handleStats(CommandSender sender) {
        EnumMap<GraveState, Long> counts = new EnumMap<>(GraveState.class);
        for (GraveState state : GraveState.values()) {
            counts.put(state, 0L);
        }
        for (Grave grave : plugin.graveManager().getAllHistory()) {
            counts.put(grave.getState(), counts.get(grave.getState()) + 1L);
        }
        sender.sendMessage("Epitaph - stats");
        sender.sendMessage("Actives: " + plugin.graveManager().getActiveGraves().size());
        sender.sendMessage("FRESH: " + counts.get(GraveState.FRESH)
                + " ANCIENT: " + counts.get(GraveState.ANCIENT)
                + " RUIN: " + counts.get(GraveState.RUIN)
                + " GONE: " + counts.get(GraveState.GONE));
    }

    private void handleRetrieve(CommandSender sender, String[] args) {
        Player player = requirePlayer(sender);
        if (player == null) {
            return;
        }
        if (!player.hasPermission("epitaph.retrieve")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        Optional<Grave> grave = args.length >= 2
                ? plugin.graveManager().findByIdPrefixOrOwner(args[1])
                : plugin.graveManager().getActiveGrave(player.getUniqueId());
        if (grave.isEmpty()) {
            plugin.messages().send(sender, "invalid-grave");
            return;
        }
        Grave found = grave.get();
        if (!found.getOwnerId().equals(player.getUniqueId()) && !player.hasPermission("epitaph.open.others")) {
            plugin.messages().send(sender, "grave-open-denied");
            return;
        }
        if (!plugin.graveManager().retrieve(found, player)) {
            plugin.messages().send(sender, "items-expired");
            return;
        }
        plugin.messages().send(sender, "items-retrieved");
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("epitaph.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }
        Optional<Grave> grave = plugin.graveManager().findByIdPrefixOrOwner(args[1]);
        if (grave.isEmpty() || !plugin.graveManager().removeGrave(grave.get().getId(), true)) {
            plugin.messages().send(sender, "invalid-grave");
            return;
        }
        plugin.messages().send(sender, "grave-removed");
    }

    private void handleRestore(CommandSender sender, String[] args) {
        if (!sender.hasPermission("epitaph.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }
        Optional<Grave> grave = plugin.graveManager().findByIdPrefixOrOwner(args[1]);
        if (grave.isEmpty() || !plugin.graveManager().restoreGrave(grave.get().getId())) {
            plugin.messages().send(sender, "invalid-grave");
            return;
        }
        plugin.messages().send(sender, "grave-restored");
    }

    private void handleCemetery(CommandSender sender, String[] args) {
        if (!sender.hasPermission("epitaph.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }
        if ("set".equalsIgnoreCase(args[1])) {
            Player player = requirePlayer(sender);
            if (player == null) {
                return;
            }
            plugin.cemeteryManager().setBase(player.getLocation());
            plugin.messages().send(sender, "cemetery-set");
            return;
        }
        if ("info".equalsIgnoreCase(args[1])) {
            plugin.messages().send(sender, "cemetery-info", Map.of(
                    "location", plugin.cemeteryManager().describe(),
                    "auto", String.valueOf(plugin.cemeteryManager().shouldAutoRelocate())
            ));
            return;
        }
        plugin.messages().send(sender, "usage");
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("epitaph.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }
        plugin.reloadPlugin();
        plugin.messages().send(sender, "reload");
    }

    private Optional<Grave> findActive(String input) {
        Optional<Grave> direct = plugin.graveManager().findByIdPrefixOrOwner(input).filter(Grave::isActive);
        if (direct.isPresent()) {
            return direct;
        }
        UUID id = resolvePlayerId(input);
        return id == null ? Optional.empty() : plugin.graveManager().getActiveGrave(id);
    }

    private UUID resolvePlayerId(String input) {
        Optional<Grave> grave = plugin.graveManager().findByIdPrefixOrOwner(input);
        if (grave.isPresent()) {
            return grave.get().getOwnerId();
        }
        Player online = Bukkit.getPlayerExact(input);
        if (online != null) {
            return online.getUniqueId();
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(input);
        return offline == null ? null : offline.getUniqueId();
    }

    private Optional<Player> self(CommandSender sender) {
        return sender instanceof Player player ? Optional.of(player) : Optional.empty();
    }

    private Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        sender.sendMessage("Commande reservee aux joueurs.");
        return null;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("Epitaph");
        sender.sendMessage(String.join(", ", SUBCOMMANDS));
        plugin.messages().send(sender, "usage");
    }
}
