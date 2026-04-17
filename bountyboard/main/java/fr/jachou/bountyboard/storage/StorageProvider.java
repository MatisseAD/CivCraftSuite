package fr.jachou.bountyboard.storage;

import fr.jachou.bountyboard.api.models.BountyEntry;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public interface StorageProvider {
    List<BountyEntry> loadBounties();

    Map<UUID, List<ItemStack>> loadMailboxes();

    void save(List<BountyEntry> bounties, Map<UUID, List<ItemStack>> mailboxes) throws IOException;
}
