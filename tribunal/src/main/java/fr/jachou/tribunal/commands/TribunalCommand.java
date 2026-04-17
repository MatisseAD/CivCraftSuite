package fr.jachou.tribunal.commands;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.JuryChoice;
import fr.jachou.tribunal.api.models.SentenceType;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.VerdictType;
import fr.jachou.tribunal.utils.TextUtil;
import java.util.ArrayList;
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
import org.bukkit.inventory.ItemStack;

public class TribunalCommand implements CommandExecutor, TabCompleter {
    private final TribunalPlugin plugin;

    public TribunalCommand(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            plugin.getMessages().send(sender, "help");
            return true;
        }
        return switch (args[0].toLowerCase(Locale.ROOT)) {
            case "file" -> file(sender, args);
            case "status" -> status(sender, args);
            case "candidate" -> candidate(sender);
            case "vote" -> vote(sender, args);
            case "election" -> election(sender, args);
            case "dismiss" -> dismiss(sender, args);
            case "start" -> start(sender, args);
            case "cite" -> cite(sender, args);
            case "plead" -> plead(sender, args);
            case "jury" -> jury(sender, args);
            case "verdict" -> verdict(sender, args);
            case "sentence" -> sentence(sender, args);
            case "pardon" -> pardon(sender, args);
            case "appeal" -> appeal(sender, args);
            case "setroom" -> setRoom(sender);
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
            return filter(List.of("file", "status", "candidate", "vote", "election", "dismiss", "start", "cite", "plead", "jury", "verdict", "sentence", "pardon", "appeal", "setroom", "reload", "debug"), args[0]);
        }
        if (args.length == 2 && List.of("file", "vote", "dismiss", "pardon").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 2 && "election".equalsIgnoreCase(args[0])) {
            return filter(List.of("start", "close"), args[1]);
        }
        if (args.length == 2 && "plead".equalsIgnoreCase(args[0])) {
            return filter(List.of("accusation", "defense", "deliberation"), args[1]);
        }
        if (args.length == 2 && "jury".equalsIgnoreCase(args[0])) {
            return filter(List.of("coupable", "innocent"), args[1]);
        }
        if (args.length == 3 && "sentence".equalsIgnoreCase(args[0])) {
            return filter(List.of("prison", "fine", "zone_ban", "reputation_penalty", "execution", "community_service"), args[2]);
        }
        if (args.length == 3 && "verdict".equalsIgnoreCase(args[0])) {
            return filter(List.of("COUPABLE", "INNOCENT", "NULS", "CONTUMACE"), args[2]);
        }
        return List.of();
    }

    private boolean file(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("tribunal.use")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (!plugin.isOperational()) {
            plugin.getMessages().send(player, "disabled-no-witness");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "file.usage");
            return true;
        }
        Optional<Target> accused = resolveTarget(args[1]);
        if (accused.isEmpty()) {
            plugin.getMessages().send(player, "file.usage");
            return true;
        }
        List<String> reports = collectWitnessReports(player);
        if (reports.isEmpty()) {
            plugin.getMessages().send(player, "file.missing-evidence");
            return true;
        }
        Trial trial = plugin.getTrialManager().openDossier(player.getUniqueId(), player.getName(), accused.get().uuid(), accused.get().name(), reports);
        plugin.getMessages().send(player, "file.created", Map.of("id", trial.getId(), "accused", accused.get().name()));
        Player accusedPlayer = Bukkit.getPlayer(accused.get().uuid());
        if (accusedPlayer != null) {
            plugin.getMessages().send(accusedPlayer, "file.created", Map.of("id", trial.getId(), "accused", accused.get().name()));
        }
        return true;
    }

    private boolean status(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tribunal.use")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "status.missing");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getTrial(args[1]);
        if (trial.isEmpty()) {
            plugin.getMessages().send(sender, "status.missing");
            return true;
        }
        plugin.getMessages().send(sender, "status.line", Map.of(
            "id", trial.get().getId(),
            "accused", trial.get().getDossier().getAccusedName(),
            "plaintiff", trial.get().getDossier().getPlaintiffName(),
            "status", trial.get().getStatus().name(),
            "evidence", String.valueOf(trial.get().getDossier().getWitnessReports().size())
        ));
        return true;
    }

    private boolean candidate(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("tribunal.vote")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        plugin.getElectionManager().addCandidate(player);
        plugin.getMessages().send(player, "election.candidate");
        return true;
    }

    private boolean vote(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("tribunal.vote") || args.length < 2) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        Optional<UUID> candidate = plugin.getElectionManager().findCandidateByName(args[1]);
        if (candidate.isEmpty() || !plugin.getElectionManager().vote(player, candidate.get())) {
            plugin.getMessages().send(player, "unknown-command");
            return true;
        }
        plugin.getMessages().send(player, "election.vote", Map.of("candidate", args[1]));
        return true;
    }

    private boolean election(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tribunal.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length >= 2 && "start".equalsIgnoreCase(args[1])) {
            long hours = args.length >= 3 ? parsePositive(args[2], 24) : 24;
            plugin.getElectionManager().startElection(hours);
            plugin.getMessages().send(sender, "election.started", Map.of("hours", String.valueOf(hours)));
            return true;
        }
        if (args.length >= 2 && "close".equalsIgnoreCase(args[1])) {
            int count = args.length >= 3 ? parsePositive(args[2], 1) : 1;
            plugin.getElectionManager().closeElection(count);
            plugin.getMessages().send(sender, "election.closed", Map.of("judges", plugin.getElectionManager().judgeNames()));
            return true;
        }
        plugin.getMessages().send(sender, "unknown-command");
        return true;
    }

    private boolean dismiss(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tribunal.admin") || args.length < 2) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isPresent() && plugin.getElectionManager().dismiss(target.get().uuid())) {
            plugin.getMessages().send(sender, "election.dismissed", Map.of("judge", target.get().name()));
        }
        return true;
    }

    private boolean start(CommandSender sender, String[] args) {
        if (!(sender instanceof Player judge)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!isJudge(judge) || args.length < 2) {
            plugin.getMessages().send(judge, "trial.not-judge");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getTrial(args[1]);
        if (trial.isEmpty() || !plugin.getTrialManager().startTrial(judge, trial.get())) {
            plugin.getMessages().send(judge, "trial.no-pending");
            return true;
        }
        plugin.getMessages().send(judge, "trial.started", Map.of(
            "id", trial.get().getId(),
            "judge", judge.getName(),
            "jury", String.valueOf(trial.get().getJury().size())
        ));
        return true;
    }

    private boolean cite(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tribunal.judge") || args.length < 2) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.getMessages().send(sender, "trial.cite", Map.of("report", args[1].replace("#", "")));
        return true;
    }

    private boolean plead(CommandSender sender, String[] args) {
        if (!(sender instanceof Player judge) || !isJudge(judge) || args.length < 2) {
            plugin.getMessages().send(sender, "trial.not-judge");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getActiveTrial(judge.getUniqueId());
        if (trial.isEmpty()) {
            plugin.getMessages().send(judge, "trial.no-active");
            return true;
        }
        String phase = switch (args[1].toLowerCase(Locale.ROOT)) {
            case "accusation" -> "ACCUSATION";
            case "defense" -> "DEFENSE";
            case "deliberation" -> "DELIBERATION";
            default -> "CHARGES";
        };
        trial.get().setPhase(phase);
        plugin.getTrialManager().save();
        plugin.getMessages().send(judge, "trial.phase", Map.of("id", trial.get().getId(), "phase", phase));
        return true;
    }

    private boolean jury(CommandSender sender, String[] args) {
        if (!(sender instanceof Player juror) || args.length < 2) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getActiveTrial(juror.getUniqueId());
        if (trial.isEmpty()) {
            plugin.getMessages().send(juror, "jury.not-juror");
            return true;
        }
        JuryChoice choice = args[1].toLowerCase(Locale.ROOT).startsWith("c") ? JuryChoice.GUILTY : JuryChoice.INNOCENT;
        if (!plugin.getJuryManager().vote(juror, trial.get(), choice)) {
            plugin.getMessages().send(juror, "jury.not-juror");
            return true;
        }
        plugin.getMessages().send(juror, "jury.vote");
        return true;
    }

    private boolean verdict(CommandSender sender, String[] args) {
        if (!(sender instanceof Player judge) || !isJudge(judge) || args.length < 2) {
            plugin.getMessages().send(sender, "trial.not-judge");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getTrial(args[1]);
        if (trial.isEmpty()) {
            plugin.getMessages().send(judge, "trial.no-active");
            return true;
        }
        VerdictType requested = args.length >= 3 ? parseVerdict(args[2]) : plugin.getTrialManager().computeAutomaticVerdict(trial.get());
        boolean override = judge.hasPermission("tribunal.judge.override");
        Optional<fr.jachou.tribunal.api.models.Verdict> rendered = plugin.getTrialManager().renderVerdict(judge, trial.get(), requested, override);
        if (rendered.isEmpty()) {
            plugin.getMessages().send(judge, "verdict.override-needed", Map.of("verdict", plugin.getTrialManager().computeAutomaticVerdict(trial.get()).name()));
            return true;
        }
        Bukkit.broadcastMessage(plugin.getMessages().get("verdict.rendered", Map.of("id", trial.get().getId(), "verdict", rendered.get().getType().name())));
        return true;
    }

    private boolean sentence(CommandSender sender, String[] args) {
        if (!(sender instanceof Player judge) || !isJudge(judge) || args.length < 3) {
            plugin.getMessages().send(sender, "trial.not-judge");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getTrial(args[1]);
        if (trial.isEmpty()) {
            plugin.getMessages().send(judge, "trial.no-active");
            return true;
        }
        SentenceType type = SentenceType.valueOf(args[2].toUpperCase(Locale.ROOT));
        String value = args.length >= 4 ? String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length)) : "";
        if (!plugin.getSentenceManager().apply(judge, trial.get(), type, value)) {
            plugin.getMessages().send(judge, "sentence.unavailable");
            return true;
        }
        plugin.getMessages().send(judge, "sentence.applied", Map.of("type", type.name(), "value", value));
        return true;
    }

    private boolean pardon(CommandSender sender, String[] args) {
        if (!(sender instanceof Player judge) || !isJudge(judge) || args.length < 2) {
            plugin.getMessages().send(sender, "trial.not-judge");
            return true;
        }
        Optional<Target> target = resolveTarget(args[1]);
        if (target.isEmpty() || !plugin.getTrialManager().pardon(judge, target.get().uuid())) {
            plugin.getMessages().send(judge, "pardon.missing");
            return true;
        }
        plugin.getMessages().send(judge, "pardon.success", Map.of("player", target.get().name()));
        return true;
    }

    private boolean appeal(CommandSender sender, String[] args) {
        if (!(sender instanceof Player appellant) || args.length < 2) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        Optional<Trial> trial = plugin.getTrialManager().getTrial(args[1]);
        if (trial.isEmpty() || !plugin.getTrialManager().fileAppeal(appellant, trial.get())) {
            plugin.getMessages().send(appellant, "appeal.denied");
            return true;
        }
        plugin.getMessages().send(appellant, "appeal.filed", Map.of("id", trial.get().getId()));
        return true;
    }

    private boolean setRoom(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("tribunal.admin")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        plugin.getRoomManager().createRoom("tribunal", player.getLocation().getBlock().getLocation());
        plugin.getMessages().send(player, "room.set", Map.of("name", "tribunal"));
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("tribunal.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.reloadPlugin();
        plugin.getMessages().send(sender, "reload");
        return true;
    }

    private boolean debug(CommandSender sender) {
        if (!sender.hasPermission("tribunal.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        long active = plugin.getTrialManager().getAllTrials().stream()
            .filter(trial -> trial.getStatus() == fr.jachou.tribunal.api.models.TrialStatus.IN_PROGRESS || trial.getStatus() == fr.jachou.tribunal.api.models.TrialStatus.DELIBERATION)
            .count();
        plugin.getLogger().info("Tribunal diagnostics: trials=" + plugin.getTrialManager().getAllTrials().size()
            + ", active=" + active
            + ", judges=" + plugin.getElectionManager().getJudges().size()
            + ", rooms=" + plugin.getRoomManager().getRooms().size()
            + ", witness=" + plugin.getIntegrationManager().isWitnessEnabled()
            + ", reputation=" + plugin.getIntegrationManager().isReputationEnabled()
            + ", bountyboard=" + plugin.getIntegrationManager().isBountyBoardEnabled());
        plugin.getMessages().send(sender, "debug.header");
        plugin.getMessages().send(sender, "debug.line", Map.of(
            "trials", String.valueOf(plugin.getTrialManager().getAllTrials().size()),
            "active", String.valueOf(active),
            "judges", String.valueOf(plugin.getElectionManager().getJudges().size()),
            "rooms", String.valueOf(plugin.getRoomManager().getRooms().size())
        ));
        return true;
    }

    private List<String> collectWitnessReports(Player player) {
        List<String> reports = new ArrayList<>();
        if (plugin.getIntegrationManager().getWitness() == null) {
            return reports;
        }
        for (ItemStack item : player.getInventory().getContents()) {
            plugin.getIntegrationManager().getWitness().readReportId(item).ifPresent(reports::add);
        }
        return reports.stream().distinct().toList();
    }

    private boolean isJudge(Player player) {
        return player.hasPermission("tribunal.judge") || plugin.getElectionManager().isJudge(player.getUniqueId());
    }

    private VerdictType parseVerdict(String value) {
        return switch (value.toUpperCase(Locale.ROOT)) {
            case "COUPABLE", "GUILTY" -> VerdictType.GUILTY;
            case "INNOCENT" -> VerdictType.INNOCENT;
            case "CONTUMACE" -> VerdictType.CONTUMACE;
            default -> VerdictType.HUNG;
        };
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
        return Optional.empty();
    }

    private int parsePositive(String value, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (RuntimeException exception) {
            return fallback;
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
