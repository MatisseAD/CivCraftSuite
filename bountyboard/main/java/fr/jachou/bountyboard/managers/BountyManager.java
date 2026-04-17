package fr.jachou.bountyboard.managers;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.events.BountyClaimedEvent;
import fr.jachou.bountyboard.api.events.BountyExpiredEvent;
import fr.jachou.bountyboard.api.events.BountyPlacedEvent;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyStatus;
import fr.jachou.bountyboard.api.models.BountyToken;
import fr.jachou.bountyboard.api.models.RewardContribution;
import fr.jachou.bountyboard.storage.StorageProvider;
import fr.jachou.bountyboard.utils.ItemUtils;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;

public class BountyManager {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        .withZone(ZoneId.systemDefault());

    private final BountyBoardPlugin plugin;
    private final StorageProvider storage;
    private final Map<String, BountyEntry> bounties = new ConcurrentHashMap<>();
    private final Map<UUID, List<ItemStack>> mailboxes = new ConcurrentHashMap<>();

    public BountyManager(BountyBoardPlugin plugin, StorageProvider storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load() {
        bounties.clear();
        for (BountyEntry entry : storage.loadBounties()) {
            bounties.put(entry.getId(), entry);
        }
        mailboxes.clear();
        mailboxes.putAll(storage.loadMailboxes());
    }

    public void save() {
        try {
            storage.save(new ArrayList<>(bounties.values()), new HashMap<>(mailboxes));
        } catch (IOException exception) {
            plugin.getLogger().severe("Unable to save bounties.yml: " + exception.getMessage());
        }
    }

    public BountyEntry createPendingBounty(UUID poster, String posterName, UUID target, String targetName, List<ItemStack> reward) {
        BountyEntry entry = new BountyEntry(
            UUID.randomUUID().toString(),
            target,
            targetName,
            BountyStatus.PENDING,
            System.currentTimeMillis(),
            System.currentTimeMillis() + expirationMillis()
        );
        entry.addContribution(new RewardContribution(poster, posterName, ItemUtils.cloneNonAir(reward), System.currentTimeMillis()));
        bounties.put(entry.getId(), entry);
        save();
        return entry;
    }

    public boolean addContribution(Player poster, BountyEntry entry, List<ItemStack> reward) {
        BountyPlacedEvent event = new BountyPlacedEvent(
            poster.getUniqueId(),
            entry.getTarget(),
            reward,
            entry.getRawBoardLocation()
        );
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        entry.addContribution(new RewardContribution(poster.getUniqueId(), poster.getName(), reward, System.currentTimeMillis()));
        save();
        plugin.getSignManager().updateSign(entry);
        return true;
    }

    public boolean attachBoard(Player placer, String bountyId, Location location) {
        BountyEntry entry = bounties.get(bountyId);
        if (entry == null || !entry.isOpen()) {
            return false;
        }
        BountyPlacedEvent event = new BountyPlacedEvent(
            placer.getUniqueId(),
            entry.getTarget(),
            entry.getAllRewards(),
            location
        );
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        entry.setBoardLocation(location);
        entry.setStatus(BountyStatus.ACTIVE);
        plugin.getSignManager().updateSign(entry);
        plugin.getArmorStandManager().refresh(entry);
        notifyTarget(entry);
        save();
        return true;
    }

    public Optional<BountyEntry> getOpenBounty(UUID target) {
        return bounties.values().stream()
            .filter(BountyEntry::isOpen)
            .filter(entry -> entry.getTarget().equals(target))
            .max(Comparator.comparingLong(BountyEntry::getCreatedAt));
    }

    public Optional<BountyEntry> getActiveBounty(UUID target) {
        return bounties.values().stream()
            .filter(entry -> entry.getStatus() == BountyStatus.ACTIVE)
            .filter(entry -> entry.getTarget().equals(target))
            .max(Comparator.comparingLong(BountyEntry::getCreatedAt));
    }

    public Optional<BountyEntry> getById(String bountyId) {
        return Optional.ofNullable(bounties.get(bountyId));
    }

    public Optional<BountyEntry> findByBoardLocation(Location location) {
        if (location == null || location.getWorld() == null) {
            return Optional.empty();
        }
        return bounties.values().stream()
            .filter(entry -> sameBlock(entry.getRawBoardLocation(), location))
            .findFirst();
    }

    public List<BountyEntry> getActiveBounties(UUID target) {
        return bounties.values().stream()
            .filter(entry -> entry.getStatus() == BountyStatus.ACTIVE)
            .filter(entry -> target == null || entry.getTarget().equals(target))
            .sorted(Comparator.comparingLong(BountyEntry::getCreatedAt).reversed())
            .toList();
    }

    public Collection<BountyEntry> getAllBounties() {
        return List.copyOf(bounties.values());
    }

    public int countOpenBountiesByPoster(UUID poster) {
        return (int) bounties.values().stream()
            .filter(BountyEntry::isOpen)
            .filter(entry -> entry.getContributions().stream().anyMatch(contribution -> contribution.getPoster().equals(poster)))
            .count();
    }

    public boolean claimWithToken(Player hunter, BountyToken token, Location boardLocation) {
        BountyEntry entry = bounties.get(token.getBountyId());
        if (entry == null || !entry.isClaimable() || !entry.getTarget().equals(token.getTarget())) {
            return false;
        }
        if (!hunter.getUniqueId().equals(token.getHunter()) || !sameBlock(entry.getRawBoardLocation(), boardLocation)) {
            return false;
        }
        List<ItemStack> rewards = entry.getAllRewards();
        ItemUtils.giveOrDrop(hunter, rewards);
        entry.markClaimed(hunter.getUniqueId(), System.currentTimeMillis());
        plugin.getSignManager().updateSign(entry);
        plugin.getArmorStandManager().remove(entry);
        Bukkit.getPluginManager().callEvent(new BountyClaimedEvent(hunter.getUniqueId(), entry.getTarget(), rewards, token));
        announceClaim(hunter, entry, rewards);
        playClaimEffects(entry);
        save();
        return true;
    }

    public boolean claimProgrammatically(UUID hunter, UUID target) {
        Optional<BountyEntry> optional = getActiveBounty(target);
        if (optional.isEmpty()) {
            return false;
        }
        BountyEntry entry = optional.get();
        List<ItemStack> rewards = entry.getAllRewards();
        queueMailbox(hunter, rewards);
        BountyToken token = new BountyToken(entry.getId(), target, hunter, System.currentTimeMillis(), BountyToken.Type.KILL);
        entry.markClaimed(hunter, System.currentTimeMillis());
        plugin.getSignManager().updateSign(entry);
        plugin.getArmorStandManager().remove(entry);
        Bukkit.getPluginManager().callEvent(new BountyClaimedEvent(hunter, target, rewards, token));
        save();
        return true;
    }

    public boolean cancelOwn(Player player, UUID target, boolean force) {
        Optional<BountyEntry> optional = getOpenBounty(target);
        if (optional.isEmpty()) {
            return false;
        }
        BountyEntry entry = optional.get();
        if (force) {
            entry.setStatus(BountyStatus.CANCELLED);
            plugin.getSignManager().updateSign(entry);
            plugin.getArmorStandManager().remove(entry);
            save();
            return true;
        }
        List<ItemStack> refund = entry.getContributions().stream()
            .filter(contribution -> contribution.getPoster().equals(player.getUniqueId()))
            .flatMap(contribution -> contribution.getReward().stream())
            .toList();
        if (refund.isEmpty()) {
            return false;
        }
        entry.removeContributionsBy(player.getUniqueId());
        ItemUtils.giveOrDrop(player, refund);
        if (entry.getContributions().isEmpty()) {
            entry.setStatus(BountyStatus.CANCELLED);
            plugin.getArmorStandManager().remove(entry);
        }
        plugin.getSignManager().updateSign(entry);
        save();
        return true;
    }

    public boolean cancelProgrammatically(UUID poster, UUID target) {
        Optional<BountyEntry> optional = getOpenBounty(target);
        if (optional.isEmpty()) {
            return false;
        }
        BountyEntry entry = optional.get();
        List<ItemStack> refund = entry.getContributions().stream()
            .filter(contribution -> contribution.getPoster().equals(poster))
            .flatMap(contribution -> contribution.getReward().stream())
            .toList();
        if (refund.isEmpty()) {
            return false;
        }
        entry.removeContributionsBy(poster);
        queueMailbox(poster, refund);
        if (entry.getContributions().isEmpty()) {
            entry.setStatus(BountyStatus.CANCELLED);
            plugin.getArmorStandManager().remove(entry);
        }
        plugin.getSignManager().updateSign(entry);
        save();
        return true;
    }

    public void expireDueBounties() {
        long now = System.currentTimeMillis();
        for (BountyEntry entry : bounties.values()) {
            if (!entry.isOpen() || entry.getExpiresAt() > now) {
                continue;
            }
            List<ItemStack> allRewards = entry.getAllRewards();
            for (RewardContribution contribution : entry.getContributions()) {
                queueMailbox(contribution.getPoster(), contribution.getReward());
            }
            entry.setStatus(BountyStatus.EXPIRED);
            plugin.getSignManager().updateSign(entry);
            plugin.getArmorStandManager().remove(entry);
            Bukkit.getPluginManager().callEvent(new BountyExpiredEvent(entry.getTarget(), allRewards, entry.getExpiresAt()));
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (entry.getContributions().stream().anyMatch(contribution -> contribution.getPoster().equals(player.getUniqueId()))) {
                    plugin.getMessages().send(player, "expired.refund", Map.of("target", entry.getTargetName()));
                }
            }
        }
        save();
    }

    public void deliverMailbox(Player player) {
        List<ItemStack> items = mailboxes.remove(player.getUniqueId());
        if (items == null || items.isEmpty()) {
            return;
        }
        ItemUtils.giveOrDrop(player, items);
        plugin.getMessages().send(player, "mailbox.delivered", Map.of("reward", ItemUtils.describe(items)));
        save();
    }

    public int getMailboxCount() {
        return mailboxes.size();
    }

    public String formatExpiration(BountyEntry entry) {
        return DATE_FORMAT.format(Instant.ofEpochMilli(entry.getExpiresAt()));
    }

    private void queueMailbox(UUID owner, List<ItemStack> items) {
        mailboxes.computeIfAbsent(owner, ignored -> new ArrayList<>()).addAll(ItemUtils.cloneNonAir(items));
    }

    private long expirationMillis() {
        long days = Math.max(1, plugin.getConfig().getLong("bountyboard.expiration_days", 7));
        return days * 24L * 60L * 60L * 1000L;
    }

    private boolean sameBlock(Location left, Location right) {
        if (left == null || right == null || left.getWorld() == null || right.getWorld() == null) {
            return false;
        }
        return left.getWorld().equals(right.getWorld())
            && left.getBlockX() == right.getBlockX()
            && left.getBlockY() == right.getBlockY()
            && left.getBlockZ() == right.getBlockZ();
    }

    private void notifyTarget(BountyEntry entry) {
        Player target = Bukkit.getPlayer(entry.getTarget());
        if (target == null) {
            return;
        }
        plugin.getMessages().send(target, "board.info", Map.of(
            "target", entry.getTargetName(),
            "reward", ItemUtils.describe(entry.getAllRewards()),
            "status", entry.getStatus().name()
        ));
        target.playSound(target.getLocation(), Sound.BLOCK_BELL_USE, 0.7f, 0.8f);
    }

    private void announceClaim(Player hunter, BountyEntry entry, List<ItemStack> rewards) {
        if (!plugin.getConfig().getBoolean("bountyboard.announce_on_claim", true)) {
            return;
        }
        Bukkit.broadcastMessage(plugin.getMessages().get("claim.announce", Map.of(
            "hunter", hunter.getName(),
            "target", entry.getTargetName(),
            "reward", ItemUtils.describe(rewards)
        )));
    }

    private void playClaimEffects(BountyEntry entry) {
        Location location = entry.getRawBoardLocation();
        if (location == null || location.getWorld() == null) {
            return;
        }
        location.getWorld().playSound(location, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0f, 1.0f);
        Firework firework = location.getWorld().spawn(location.clone().add(0.5, 1.0, 0.5), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder().withColor(org.bukkit.Color.ORANGE).withFade(org.bukkit.Color.RED).withTrail().build());
        meta.setPower(1);
        firework.setFireworkMeta(meta);
    }
}
