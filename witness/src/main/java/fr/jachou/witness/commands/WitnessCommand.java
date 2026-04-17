package fr.jachou.witness.commands;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.WitnessInfo;
import fr.jachou.witness.utils.LocationUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class WitnessCommand implements CommandExecutor, TabCompleter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        .withZone(ZoneId.systemDefault());

    private final WitnessPlugin plugin;

    public WitnessCommand(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            plugin.getMessages().send(sender, "help");
            return true;
        }
        return switch (args[0].toLowerCase(Locale.ROOT)) {
            case "record" -> record(sender, args);
            case "crimes" -> crimes(sender);
            case "report" -> report(sender, args);
            case "pardon" -> pardon(sender, args);
            case "clearall" -> clearAll(sender, args);
            case "zone" -> zone(sender, args);
            case "reload" -> reload(sender);
            case "debug" -> debug(sender);
            default -> {
                plugin.getMessages().send(sender, "unknown-command");
                yield true;
            }
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("record", "crimes", "report", "pardon", "clearall", "zone", "reload", "debug"), args[0]);
        }
        if (args.length == 2 && List.of("record", "pardon", "clearall").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 2 && "zone".equalsIgnoreCase(args[0])) {
            return filter(List.of("add"), args[1]);
        }
        if (args.length == 3 && "record".equalsIgnoreCase(args[0]) && sender.hasPermission("witness.judge")) {
            return filter(List.of("--full"), args[2]);
        }
        return List.of();
    }

    private boolean record(CommandSender sender, String[] args) {
        if (!sender.hasPermission("witness.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "unknown-command");
            return true;
        }
        boolean full = List.of(args).contains("--full");
        if (full && !sender.hasPermission("witness.judge")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty()) {
            plugin.getMessages().send(sender, "record.missing", Map.of("player", args[1]));
            return true;
        }
        List<CrimeRecord> crimes = plugin.getRecordManager().getActiveCrimes(target.get().uuid());
        if (crimes.isEmpty()) {
            plugin.getMessages().send(sender, "record.missing", Map.of("player", target.get().name()));
            return true;
        }
        plugin.getMessages().send(sender, "record.header", Map.of(
            "player", target.get().name(),
            "count", String.valueOf(crimes.size())
        ));
        if (full) {
            for (CrimeRecord crime : crimes) {
                plugin.getMessages().send(sender, "record.full-line", fullPlaceholders(crime));
            }
        } else {
            for (Map.Entry<CrimeType, List<CrimeRecord>> entry : groupByType(crimes).entrySet()) {
                CrimeRecord last = entry.getValue().stream().max(Comparator.comparingLong(CrimeRecord::getCreatedAt)).orElse(entry.getValue().get(0));
                plugin.getMessages().send(sender, "record.line", Map.of(
                    "crime_type", entry.getKey().getDisplayName(),
                    "count", String.valueOf(entry.getValue().size()),
                    "last", formatDate(last.getCreatedAt())
                ));
            }
        }
        maybeNotifyLookup(sender, target.get());
        return true;
    }

    private boolean crimes(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("witness.use")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        double radius = Math.max(1.0, plugin.getConfig().getDouble("witness.alert_radius", 50.0));
        List<CrimeRecord> crimes = plugin.getRecordManager().getRecentCrimesNear(player.getLocation(), radius);
        if (crimes.isEmpty()) {
            plugin.getMessages().send(player, "crimes.empty");
            return true;
        }
        for (CrimeRecord crime : crimes) {
            plugin.getMessages().send(player, "crimes.line", Map.of(
                "report_id", crime.getReportId(),
                "crime_type", crime.getCrimeType().getDisplayName(),
                "criminal", crime.getCriminalName(),
                "distance", String.valueOf(Math.round(crime.getRawLocation().distance(player.getLocation())))
            ));
        }
        return true;
    }

    private boolean report(CommandSender sender, String[] args) {
        if (!sender.hasPermission("witness.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "report.missing");
            return true;
        }
        Optional<CrimeRecord> record = plugin.getRecordManager().findByReportId(args[1]);
        if (record.isEmpty()) {
            plugin.getMessages().send(sender, "report.missing");
            return true;
        }
        if (sender.hasPermission("witness.judge")) {
            plugin.getMessages().send(sender, "report.full", fullPlaceholders(record.get()));
        } else {
            plugin.getMessages().send(sender, "report.public", publicPlaceholders(record.get()));
        }
        return true;
    }

    private boolean pardon(CommandSender sender, String[] args) {
        if (!sender.hasPermission("witness.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 3) {
            plugin.getMessages().send(sender, "pardon.missing");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty() || !plugin.getRecordManager().pardonCrime(target.get().uuid(), args[2])) {
            plugin.getMessages().send(sender, "pardon.missing");
            return true;
        }
        plugin.getMessages().send(sender, "pardon.success", Map.of(
            "report_id", args[2].replace("#", ""),
            "player", target.get().name()
        ));
        return true;
    }

    private boolean clearAll(CommandSender sender, String[] args) {
        if (!sender.hasPermission("witness.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "pardon.missing");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty()) {
            plugin.getMessages().send(sender, "record.missing", Map.of("player", args[1]));
            return true;
        }
        plugin.getRecordManager().clearAll(target.get().uuid());
        plugin.getMessages().send(sender, "pardon.clearall", Map.of("player", target.get().name()));
        return true;
    }

    private boolean zone(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("witness.admin")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (args.length < 3 || !"add".equalsIgnoreCase(args[1])) {
            plugin.getMessages().send(player, "zone.usage");
            return true;
        }
        plugin.getZoneManager().addZone(args[2], player.getLocation().getBlock().getLocation());
        plugin.getMessages().send(player, "zone.added", Map.of(
            "name", args[2],
            "location", LocationUtil.format(player.getLocation())
        ));
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("witness.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.reloadPlugin();
        plugin.getMessages().send(sender, "reload");
        return true;
    }

    private boolean debug(CommandSender sender) {
        if (!sender.hasPermission("witness.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        int total = plugin.getRecordManager().getAllCrimes().size();
        int active = plugin.getRecordManager().getActiveCrimes(null).size();
        int zones = plugin.getRecordManager().getZones().size();
        plugin.getLogger().info("Witness diagnostics: crimes=" + total
            + ", active=" + active
            + ", zones=" + zones
            + ", reanimatemc=" + plugin.getIntegrationManager().isReanimateEnabled()
            + ", bountyboard=" + plugin.getIntegrationManager().isBountyBoardEnabled()
            + ", reputation=" + plugin.getIntegrationManager().isReputationEnabled()
            + ", tribunal=" + plugin.getIntegrationManager().isTribunalEnabled());
        plugin.getMessages().send(sender, "debug.header");
        plugin.getMessages().send(sender, "debug.line", Map.of(
            "crimes", String.valueOf(total),
            "active", String.valueOf(active),
            "zones", String.valueOf(zones)
        ));
        return true;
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
        return plugin.getRecordManager().getAllCrimes().stream()
            .filter(crime -> crime.getCriminalName().equalsIgnoreCase(name))
            .findFirst()
            .map(crime -> new Target(crime.getCriminal(), crime.getCriminalName()));
    }

    private Map<CrimeType, List<CrimeRecord>> groupByType(List<CrimeRecord> crimes) {
        Map<CrimeType, List<CrimeRecord>> grouped = new EnumMap<>(CrimeType.class);
        for (CrimeRecord crime : crimes) {
            grouped.computeIfAbsent(crime.getCrimeType(), ignored -> new ArrayList<>()).add(crime);
        }
        return grouped;
    }

    private Map<String, String> publicPlaceholders(CrimeRecord crime) {
        return Map.of(
            "report_id", crime.getReportId(),
            "crime_type", crime.getCrimeType().getDisplayName(),
            "severity", crime.getSeverity().name(),
            "criminal", crime.getCriminalName(),
            "status", crime.getStatus()
        );
    }

    private Map<String, String> fullPlaceholders(CrimeRecord crime) {
        return Map.of(
            "report_id", crime.getReportId(),
            "crime_type", crime.getCrimeType().getDisplayName(),
            "severity", crime.getSeverity().name(),
            "criminal", crime.getCriminalName(),
            "victim", crime.getVictimName(),
            "witnesses", crime.getWitnesses().stream().map(WitnessInfo::getName).collect(Collectors.joining(", ")),
            "location", LocationUtil.format(crime.getRawLocation())
        );
    }

    private void maybeNotifyLookup(CommandSender sender, Target target) {
        if (!plugin.getConfig().getBoolean("witness.notify_record_lookup", false)) {
            return;
        }
        Player targetPlayer = Bukkit.getPlayer(target.uuid());
        if (targetPlayer != null && !targetPlayer.equals(sender)) {
            plugin.getMessages().send(targetPlayer, "record.lookup-notice", Map.of("viewer", sender.getName()));
        }
    }

    private String formatDate(long timestamp) {
        return DATE_FORMAT.format(Instant.ofEpochMilli(timestamp));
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
