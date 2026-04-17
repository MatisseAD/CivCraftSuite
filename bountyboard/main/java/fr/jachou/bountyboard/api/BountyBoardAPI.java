package fr.jachou.bountyboard.api;

import fr.jachou.bountyboard.api.models.BountyEntry;
import java.util.List;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public interface BountyBoardAPI {
    BountyEntry placeBounty(UUID poster, UUID target, List<ItemStack> reward);

    boolean claimBounty(UUID hunter, UUID target);

    boolean cancelBounty(UUID poster, UUID target);

    List<BountyEntry> getActiveBounties(UUID target);

    boolean hasBounty(UUID target);

    int getBountyValue(UUID target);
}
