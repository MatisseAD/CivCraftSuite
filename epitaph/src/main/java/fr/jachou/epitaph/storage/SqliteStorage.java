package fr.jachou.epitaph.storage;

import fr.jachou.epitaph.api.models.Grave;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.List;

public class SqliteStorage implements StorageProvider {
    private final JavaPlugin plugin;

    public SqliteStorage(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<Grave> loadGraves() {
        plugin.getLogger().warning("SQLite storage is reserved for a future migration; using an empty dataset.");
        return List.of();
    }

    @Override
    public void saveGraves(Collection<Grave> graves) {
        plugin.getLogger().warning("SQLite storage is reserved for a future migration; graves were not persisted.");
    }
}
