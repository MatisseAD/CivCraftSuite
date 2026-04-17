package fr.jachou.reputation.commands;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationEvent;
import fr.jachou.reputation.api.models.ReputationTier;
import fr.jachou.reputation.utils.TextUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class RepCommand implements CommandExecutor, TabCompleter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        .withZone(ZoneId.systemDefault());

    private final ReputationPlugin plugin;

    public RepCommand(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            plugin.getMessages().send(sender, "help");
            return true;
        }
        String subCommand = args[0].toLowerCase(Locale.ROOT);
        return switch (subCommand) {
            case "top" -> top(sender);
            case "history" -> history(sender, args);
            case "give" -> give(sender, args);
            case "set" -> set(sender, args);
            case "reset" -> reset(sender, args);
            case "sign" -> sign(sender, args);
            case "zone" -> zone(sender, args);
            case "reload" -> reload(sender);
            case "debug" -> debug(sender);
            case "help" -> {
                plugin.getMessages().send(sender, "help");
                yield true;
            }
            default -> view(sender, args[0]);
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> first = new ArrayList<>(List.of("top", "history", "give", "set", "reset", "sign", "zone", "reload", "debug", "help"));
            first.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
            return filter(first, args[0]);
        }
        if (args.length == 2 && List.of("history", "give", "set", "reset", "sign").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 2 && "zone".equalsIgnoreCase(args[0])) {
            return filter(List.of("set", "remove"), args[1]);
        }
        return List.of();
    }

    private boolean view(CommandSender sender, String targetName) {
        if (!sender.hasPermission("reputation.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        Optional<Target> target = resolveTarget(targetName);
        if (target.isEmpty()) {
            plugin.getMessages().send(sender, "admin.missing");
            return true;
        }
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name());
        ReputationTier tier = plugin.getTierManager().getTier(reputation.getScore());
        plugin.getMessages().send(sender, "view.header", Map.of("player", reputation.getPlayerName()));
        plugin.getMessages().send(sender, "view.score", Map.of(
            "score", String.valueOf(reputation.getScore()),
            "tier", tier.getDisplayName()
        ));
        plugin.getMessages().send(sender, "view.history-title");
        int limit = Math.max(1, plugin.getConfig().getInt("reputation.history_display_count", 5));
        for (ReputationEvent event : reputation.getHistory().stream().limit(limit).toList()) {
            plugin.getMessages().send(sender, "view.history-line", historyPlaceholders(event));
        }
        return true;
    }

    private boolean top(CommandSender sender) {
        if (!sender.hasPermission("reputation.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.getMessages().send(sender, "top.header");
        plugin.getMessages().send(sender, "top.best");
        sendLeaderboard(sender, plugin.getLeaderboardManager().getLeaderboard(true));
        plugin.getMessages().send(sender, "top.worst");
        sendLeaderboard(sender, plugin.getLeaderboardManager().getLeaderboard(false));
        return true;
    }

    private boolean history(CommandSender sender, String[] args) {
        if (!sender.hasPermission("reputation.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty()) {
            plugin.getMessages().send(sender, "admin.missing");
            return true;
        }
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name());
        if (reputation.getHistory().isEmpty()) {
            plugin.getMessages().send(sender, "history.empty", Map.of("player", reputation.getPlayerName()));
            return true;
        }
        for (ReputationEvent event : reputation.getHistory()) {
            plugin.getMessages().send(sender, "history.line", historyPlaceholders(event));
        }
        return true;
    }

    private boolean give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("reputation.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 3) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        Integer points = parseInt(args[2]);
        if (target.isEmpty() || points == null) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        String reason = args.length >= 4 ? String.join(" ", Arrays.copyOfRange(args, 3, args.length)) : "Commande admin";
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name());
        int old = reputation.getScore();
        plugin.getReputationManager().addPoints(target.get().uuid(), target.get().name(), points, reason, "Admin");
        int current = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name()).getScore();
        plugin.getMessages().send(sender, "admin.changed", Map.of(
            "player", target.get().name(),
            "old", String.valueOf(old),
            "new", String.valueOf(current)
        ));
        return true;
    }

    private boolean set(CommandSender sender, String[] args) {
        if (!sender.hasPermission("reputation.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 3) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        Integer score = parseInt(args[2]);
        if (target.isEmpty() || score == null) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name());
        int old = reputation.getScore();
        String reason = args.length >= 4 ? String.join(" ", Arrays.copyOfRange(args, 3, args.length)) : "Score defini par admin";
        plugin.getReputationManager().setScore(target.get().uuid(), target.get().name(), score, reason, "Admin");
        int current = plugin.getReputationManager().getOrCreate(target.get().uuid(), target.get().name()).getScore();
        plugin.getMessages().send(sender, "admin.changed", Map.of(
            "player", target.get().name(),
            "old", String.valueOf(old),
            "new", String.valueOf(current)
        ));
        return true;
    }

    private boolean reset(CommandSender sender, String[] args) {
        if (!sender.hasPermission("reputation.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "admin.usage");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty()) {
            plugin.getMessages().send(sender, "admin.missing");
            return true;
        }
        plugin.getReputationManager().reset(target.get().uuid(), target.get().name());
        plugin.getMessages().send(sender, "admin.reset", Map.of("player", target.get().name()));
        return true;
    }

    private boolean sign(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("reputation.sign.place")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "admin.usage");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty()) {
            plugin.getMessages().send(player, "admin.missing");
            return true;
        }
        player.getInventory().addItem(plugin.getSignManager().createSignItem(target.get().uuid())).values()
            .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        plugin.getMessages().send(player, "sign.given", Map.of("target", target.get().name()));
        return true;
    }

    private boolean zone(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("reputation.admin")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "admin.usage");
            return true;
        }
        if ("set".equalsIgnoreCase(args[1])) {
            if (args.length < 3) {
                plugin.getMessages().send(player, "admin.usage");
                return true;
            }
            Integer threshold = parseInt(args[2]);
            if (threshold == null) {
                plugin.getMessages().send(player, "admin.usage");
                return true;
            }
            plugin.getZoneManager().setZone(player.getLocation(), threshold);
            plugin.getMessages().send(player, "zone.set", Map.of("score", String.valueOf(threshold)));
            return true;
        }
        if ("remove".equalsIgnoreCase(args[1])) {
            if (plugin.getZoneManager().removeZone(player.getLocation())) {
                plugin.getMessages().send(player, "zone.removed");
            } else {
                plugin.getMessages().send(player, "zone.missing");
            }
            return true;
        }
        plugin.getMessages().send(player, "admin.usage");
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("reputation.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.reloadPlugin();
        plugin.getMessages().send(sender, "reload");
        return true;
    }

    private boolean debug(CommandSender sender) {
        if (!sender.hasPermission("reputation.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.getLogger().info("Reputation diagnostics: players=" + plugin.getReputationManager().getAll().size()
            + ", zones=" + plugin.getZoneManager().getZones().size()
            + ", tiers=" + plugin.getTierManager().getTiers().size()
            + ", witness=" + plugin.getIntegrationManager().isWitnessEnabled()
            + ", bountyboard=" + plugin.getIntegrationManager().isBountyBoardEnabled()
            + ", reanimatemc=" + plugin.getIntegrationManager().isReanimateEnabled()
            + ", tribunal=" + plugin.getIntegrationManager().isTribunalEnabled());
        plugin.getMessages().send(sender, "debug.header");
        plugin.getMessages().send(sender, "debug.line", Map.of(
            "players", String.valueOf(plugin.getReputationManager().getAll().size()),
            "zones", String.valueOf(plugin.getZoneManager().getZones().size()),
            "tiers", String.valueOf(plugin.getTierManager().getTiers().size())
        ));
        return true;
    }

    private void sendLeaderboard(CommandSender sender, List<PlayerReputation> entries) {
        int rank = 1;
        for (PlayerReputation reputation : entries) {
            ReputationTier tier = plugin.getTierManager().getTier(reputation.getScore());
            plugin.getMessages().send(sender, "top.line", Map.of(
                "rank", String.valueOf(rank++),
                "player", reputation.getPlayerName(),
                "score", String.valueOf(reputation.getScore()),
                "tier", tier.getDisplayName()
            ));
        }
    }

    private Map<String, String> historyPlaceholders(ReputationEvent event) {
        return Map.of(
            "delta", TextUtil.signed(event.getDelta()),
            "reason", event.getReason(),
            "source", event.getSource(),
            "date", DATE_FORMAT.format(Instant.ofEpochMilli(event.getTimestamp()))
        );
    }

    private Optional<Target> resolveTarget(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(new Target(online.getUniqueId(), online.getName()));
        }
        for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (offlinePlayer.getName() != null && offlinePlayer.getName().equalsIgnoreCase(name)) {
                return Optional.of(new Target(offlinePlayer.getUniqueId(), offlinePlayer.getName()));
            }
        }
        return plugin.getReputationManager().getAll().values().stream()
            .filter(reputation -> reputation.getPlayerName().equalsIgnoreCase(name))
            .findFirst()
            .map(reputation -> new Target(reputation.getPlayer(), reputation.getPlayerName()));
    }

    private Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private List<String> filter(List<String> candidates, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(candidate);
            }
        }
        return result;
    }

    private record Target(UUID uuid, String name) {
    }
}
