package fr.jachou.bountyboard.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public class RewardContribution {
    private final UUID poster;
    private final String posterName;
    private final long createdAt;
    private final List<ItemStack> reward;

    public RewardContribution(UUID poster, String posterName, List<ItemStack> reward, long createdAt) {
        this.poster = poster;
        this.posterName = posterName;
        this.reward = cloneItems(reward);
        this.createdAt = createdAt;
    }

    public UUID getPoster() {
        return poster;
    }

    public String getPosterName() {
        return posterName;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public List<ItemStack> getReward() {
        return cloneItems(reward);
    }

    public int getItemCount() {
        return reward.stream()
            .filter(item -> item != null && !item.getType().isAir())
            .mapToInt(ItemStack::getAmount)
            .sum();
    }

    private static List<ItemStack> cloneItems(List<ItemStack> source) {
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack item : source) {
            if (item != null && !item.getType().isAir()) {
                copy.add(item.clone());
            }
        }
        return Collections.unmodifiableList(copy);
    }
}
