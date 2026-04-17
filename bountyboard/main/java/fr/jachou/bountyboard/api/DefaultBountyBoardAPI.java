package fr.jachou.bountyboard.api;

import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.managers.BountyManager;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

public class DefaultBountyBoardAPI implements BountyBoardAPI {
    private final BountyManager bountyManager;

    public DefaultBountyBoardAPI(BountyManager bountyManager) {
        this.bountyManager = bountyManager;
    }

    @Override
    public BountyEntry placeBounty(UUID poster, UUID target, List<ItemStack> reward) {
        OfflinePlayer posterPlayer = Bukkit.getOfflinePlayer(poster);
        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(target);
        String posterName = posterPlayer.getName() == null ? poster.toString() : posterPlayer.getName();
        String targetName = targetPlayer.getName() == null ? target.toString() : targetPlayer.getName();
        return bountyManager.createPendingBounty(poster, posterName, target, targetName, reward);
    }

    @Override
    public boolean claimBounty(UUID hunter, UUID target) {
        return bountyManager.claimProgrammatically(hunter, target);
    }

    @Override
    public boolean cancelBounty(UUID poster, UUID target) {
        return bountyManager.cancelProgrammatically(poster, target);
    }

    @Override
    public List<BountyEntry> getActiveBounties(UUID target) {
        return bountyManager.getActiveBounties(target);
    }

    @Override
    public boolean hasBounty(UUID target) {
        return bountyManager.getActiveBounty(target).isPresent();
    }

    @Override
    public int getBountyValue(UUID target) {
        return bountyManager.getActiveBounty(target)
            .map(BountyEntry::getTotalItemCount)
            .orElse(0);
    }
}
