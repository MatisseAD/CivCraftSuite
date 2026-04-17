package fr.jachou.bountyboard.commands;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.events.BountyArrestEvent;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyToken;
import fr.jachou.bountyboard.utils.ItemUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;

public class BountyBoardCommand implements CommandExecutor, TabCompleter, Listener {
    private final BountyBoardPlugin plugin;
    private final Map<UUID, PendingPlacement> pendingPlacements = new ConcurrentHashMap<>();

    public BountyBoardCommand(BountyBoardPlugin plugin) {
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
            case "place" -> place(sender, args);
            case "list" -> list(sender);
            case "info" -> info(sender, args);
            case "cancel" -> cancel(sender, args);
            case "arrest" -> arrest(sender, args);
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
            return filter(List.of("place", "list", "info", "cancel", "arrest", "reload", "debug"), args[0]);
        }
        if (args.length == 2 && List.of("place", "info", "cancel", "arrest").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 3 && "cancel".equalsIgnoreCase(args[0]) && sender.hasPermission("bountyboard.admin")) {
            return filter(List.of("--force"), args[2]);
        }
        return List.of();
    }

    public void clearSession(UUID playerId) {
        pendingPlacements.remove(playerId);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        PendingPlacement pending = pendingPlacements.get(event.getPlayer().getUniqueId());
        if (pending == null) {
            return;
        }
        String message = event.getMessage().trim();
        if (!message.equalsIgnoreCase("CONFIRMER") && !message.equalsIgnoreCase("ANNULER")) {
            event.setCancelled(true);
            plugin.getMessages().send(event.getPlayer(), "place.prompt", Map.of(
                "target", pending.targetName(),
                "reward", "item en main"
            ));
            return;
        }
        event.setCancelled(true);
        pendingPlacements.remove(event.getPlayer().getUniqueId());
        if (message.equalsIgnoreCase("ANNULER")) {
            plugin.getServer().getScheduler().runTask(plugin, () -> plugin.getMessages().send(event.getPlayer(), "place.cancelled"));
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, () -> confirmPlacement(event.getPlayer(), pending));
    }

    private boolean place(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("bountyboard.place")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "place.usage");
            return true;
        }
        OfflinePlayer target = resolveTarget(args[1]);
        if (target == null) {
            plugin.getMessages().send(player, "place.no-target");
            return true;
        }
        PendingPlacement pending = new PendingPlacement(target.getUniqueId(), target.getName() == null ? args[1] : target.getName());
        pendingPlacements.put(player.getUniqueId(), pending);
        plugin.getMessages().send(player, "place.prompt", Map.of(
            "target", pending.targetName(),
            "reward", describeMainHand(player)
        ));
        return true;
    }

    private void confirmPlacement(Player player, PendingPlacement pending) {
        if (!player.hasPermission("bountyboard.place")) {
            plugin.getMessages().send(player, "no-permission");
            return;
        }
        if (!plugin.getConfig().getBoolean("bountyboard.allow_self_bounty", false)
            && player.getUniqueId().equals(pending.targetId())) {
            plugin.getMessages().send(player, "place.self");
            return;
        }
        Player onlineTarget = Bukkit.getPlayer(pending.targetId());
        if (onlineTarget != null && onlineTarget.hasPermission("bountyboard.immune")) {
            plugin.getMessages().send(player, "place.immune");
            return;
        }
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!ItemUtils.isUsable(held)) {
            plugin.getMessages().send(player, "place.need-reward");
            return;
        }
        List<ItemStack> reward = List.of(held.clone());
        int minimum = Math.max(1, plugin.getConfig().getInt("bountyboard.min_reward_items", 1));
        if (ItemUtils.countItems(reward) < minimum) {
            plugin.getMessages().send(player, "place.min-reward", Map.of("minimum", String.valueOf(minimum)));
            return;
        }

        Optional<BountyEntry> existing = plugin.getBountyManager().getOpenBounty(pending.targetId());
        if (existing.isEmpty()) {
            int limit = Math.max(1, plugin.getConfig().getInt("bountyboard.max_bounties_per_player", 3));
            if (plugin.getBountyManager().countOpenBountiesByPoster(player.getUniqueId()) >= limit) {
                plugin.getMessages().send(player, "place.limit", Map.of("limit", String.valueOf(limit)));
                return;
            }
        }

        if (existing.isPresent()) {
            if (!plugin.getBountyManager().addContribution(player, existing.get(), reward)) {
                plugin.getMessages().send(player, "place.cancelled");
                return;
            }
            consumeMainHand(player);
            plugin.getMessages().send(player, "place.contributed", Map.of("target", pending.targetName()));
            return;
        }

        BountyEntry entry = plugin.getBountyManager().createPendingBounty(player.getUniqueId(), player.getName(), pending.targetId(), pending.targetName(), reward);
        consumeMainHand(player);
        ItemUtils.giveOrDrop(player, List.of(plugin.getSignManager().createBoardItem(entry)));
        plugin.getMessages().send(player, "place.created", Map.of("target", pending.targetName()));
    }

    private boolean list(CommandSender sender) {
        if (!sender.hasPermission("bountyboard.list")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        List<BountyEntry> entries = plugin.getBountyManager().getActiveBounties(null);
        if (entries.isEmpty()) {
            plugin.getMessages().send(sender, "list.empty");
            return true;
        }
        for (BountyEntry entry : entries) {
            plugin.getMessages().send(sender, "list.line", Map.of(
                "target", entry.getTargetName(),
                "reward", ItemUtils.describe(entry.getAllRewards()),
                "poster", entry.getFirstPosterName()
            ));
        }
        return true;
    }

    private boolean info(CommandSender sender, String[] args) {
        if (!sender.hasPermission("bountyboard.list")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(sender, "place.no-target");
            return true;
        }
        OfflinePlayer target = resolveTarget(args[1]);
        if (target == null) {
            plugin.getMessages().send(sender, "info.missing");
            return true;
        }
        Optional<BountyEntry> entry = plugin.getBountyManager().getOpenBounty(target.getUniqueId());
        if (entry.isEmpty()) {
            plugin.getMessages().send(sender, "info.missing");
            return true;
        }
        plugin.getMessages().send(sender, "info.line", Map.of(
            "target", entry.get().getTargetName(),
            "reward", ItemUtils.describe(entry.get().getAllRewards()),
            "status", entry.get().getStatus().name(),
            "expires", plugin.getBountyManager().formatExpiration(entry.get())
        ));
        return true;
    }

    private boolean cancel(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "place.no-target");
            return true;
        }
        boolean force = Arrays.stream(args).anyMatch("--force"::equalsIgnoreCase);
        if (force && !player.hasPermission("bountyboard.admin")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (!force && !player.hasPermission("bountyboard.cancel.own")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        OfflinePlayer target = resolveTarget(args[1]);
        if (target == null) {
            plugin.getMessages().send(player, "cancel.missing");
            return true;
        }
        Optional<BountyEntry> existing = plugin.getBountyManager().getOpenBounty(target.getUniqueId());
        if (existing.isEmpty()) {
            plugin.getMessages().send(player, "cancel.missing");
            return true;
        }
        if (!force && existing.get().getContributions().stream().noneMatch(contribution -> contribution.getPoster().equals(player.getUniqueId()))) {
            plugin.getMessages().send(player, "cancel.not-owner");
            return true;
        }
        boolean cancelled = plugin.getBountyManager().cancelOwn(player, target.getUniqueId(), force);
        plugin.getMessages().send(player, force ? "cancel.force" : (cancelled ? "cancel.own" : "cancel.missing"));
        return true;
    }

    private boolean arrest(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("bountyboard.arrest")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }
        if (!plugin.getIntegrationManager().isReanimateEnabled()) {
            plugin.getMessages().send(player, "arrest.unavailable");
            return true;
        }
        if (args.length < 2) {
            plugin.getMessages().send(player, "arrest.usage");
            return true;
        }
        OfflinePlayer target = resolveTarget(args[1]);
        if (target == null) {
            plugin.getMessages().send(player, "arrest.missing");
            return true;
        }
        Optional<BountyEntry> entry = plugin.getBountyManager().getActiveBounty(target.getUniqueId());
        if (entry.isEmpty()) {
            plugin.getMessages().send(player, "arrest.missing");
            return true;
        }
        BountyToken token = new BountyToken(entry.get().getId(), entry.get().getTarget(), player.getUniqueId(), System.currentTimeMillis(), BountyToken.Type.ARREST);
        BountyArrestEvent event = new BountyArrestEvent(player.getUniqueId(), entry.get().getTarget(), token);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            plugin.getMessages().send(player, "place.cancelled");
            return true;
        }
        ItemUtils.giveOrDrop(player, List.of(plugin.getTokenManager().createToken(entry.get(), player.getUniqueId(), BountyToken.Type.ARREST)));
        plugin.getMessages().send(player, "arrest.success", Map.of("target", entry.get().getTargetName()));
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("bountyboard.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        plugin.reloadPlugin();
        plugin.getMessages().send(sender, "reload");
        return true;
    }

    private boolean debug(CommandSender sender) {
        if (!sender.hasPermission("bountyboard.admin")) {
            plugin.getMessages().send(sender, "no-permission");
            return true;
        }
        long active = plugin.getBountyManager().getAllBounties().stream().filter(BountyEntry::isOpen).count();
        plugin.getLogger().info("BountyBoard diagnostics: bounties=" + plugin.getBountyManager().getAllBounties().size()
            + ", active=" + active
            + ", mailboxes=" + plugin.getBountyManager().getMailboxCount()
            + ", reanimatemc=" + plugin.getIntegrationManager().isReanimateEnabled()
            + ", witness=" + plugin.getIntegrationManager().isWitnessEnabled()
            + ", reputation=" + plugin.getIntegrationManager().isReputationEnabled()
            + ", tribunal=" + plugin.getIntegrationManager().isTribunalEnabled());
        plugin.getMessages().send(sender, "debug.header");
        plugin.getMessages().send(sender, "debug.line", Map.of(
            "bounties", String.valueOf(plugin.getBountyManager().getAllBounties().size()),
            "active", String.valueOf(active),
            "mailboxes", String.valueOf(plugin.getBountyManager().getMailboxCount())
        ));
        return true;
    }

    private OfflinePlayer resolveTarget(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (offlinePlayer.getName() != null && offlinePlayer.getName().equalsIgnoreCase(name)) {
                return offlinePlayer;
            }
        }
        return null;
    }

    private String describeMainHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!ItemUtils.isUsable(item)) {
            return "aucune recompense";
        }
        return ItemUtils.describe(List.of(item));
    }

    private void consumeMainHand(Player player) {
        player.getInventory().setItemInMainHand(null);
        player.updateInventory();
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

    private record PendingPlacement(UUID targetId, String targetName) {
    }
}
