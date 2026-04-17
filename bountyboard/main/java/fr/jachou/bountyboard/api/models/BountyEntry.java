package fr.jachou.bountyboard.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public class BountyEntry {
    private final String id;
    private final UUID target;
    private String targetName;
    private BountyStatus status;
    private final long createdAt;
    private long expiresAt;
    private Location boardLocation;
    private UUID claimedBy;
    private long claimedAt;
    private final List<RewardContribution> contributions = new ArrayList<>();

    public BountyEntry(String id, UUID target, String targetName, BountyStatus status, long createdAt, long expiresAt) {
        this.id = id;
        this.target = target;
        this.targetName = targetName;
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public String getId() {
        return id;
    }

    public UUID getTarget() {
        return target;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public BountyStatus getStatus() {
        return status;
    }

    public void setStatus(BountyStatus status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Optional<Location> getBoardLocation() {
        return Optional.ofNullable(boardLocation == null ? null : boardLocation.clone());
    }

    public Location getRawBoardLocation() {
        return boardLocation;
    }

    public void setBoardLocation(Location boardLocation) {
        this.boardLocation = boardLocation == null ? null : boardLocation.clone();
    }

    public UUID getClaimedBy() {
        return claimedBy;
    }

    public long getClaimedAt() {
        return claimedAt;
    }

    public void markClaimed(UUID hunter, long claimedAt) {
        this.claimedBy = hunter;
        this.claimedAt = claimedAt;
        this.status = BountyStatus.CLAIMED;
    }

    public void addContribution(RewardContribution contribution) {
        contributions.add(contribution);
    }

    public boolean removeContributionsBy(UUID poster) {
        return contributions.removeIf(contribution -> contribution.getPoster().equals(poster));
    }

    public List<RewardContribution> getContributions() {
        return Collections.unmodifiableList(contributions);
    }

    public List<ItemStack> getAllRewards() {
        List<ItemStack> rewards = new ArrayList<>();
        for (RewardContribution contribution : contributions) {
            rewards.addAll(contribution.getReward());
        }
        return rewards;
    }

    public int getTotalItemCount() {
        return contributions.stream().mapToInt(RewardContribution::getItemCount).sum();
    }

    public boolean isClaimable() {
        return status == BountyStatus.ACTIVE;
    }

    public boolean isOpen() {
        return status == BountyStatus.PENDING || status == BountyStatus.ACTIVE;
    }

    public String getFirstPosterName() {
        return contributions.isEmpty() ? "System" : contributions.get(0).getPosterName();
    }
}
