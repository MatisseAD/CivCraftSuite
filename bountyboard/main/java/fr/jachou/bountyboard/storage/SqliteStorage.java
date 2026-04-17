package fr.jachou.bountyboard.storage;

import fr.jachou.bountyboard.api.models.BountyEntry;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public class SqliteStorage implements StorageProvider {
    @Override
    public List<BountyEntry> loadBounties() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public Map<UUID, List<ItemStack>> loadMailboxes() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public void save(List<BountyEntry> bounties, Map<UUID, List<ItemStack>> mailboxes) throws IOException {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }
}
