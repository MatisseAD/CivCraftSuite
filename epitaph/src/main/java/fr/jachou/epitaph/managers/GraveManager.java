package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.events.GraveSpawnedEvent;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveContext;
import fr.jachou.epitaph.api.models.GraveState;
import fr.jachou.epitaph.storage.StorageProvider;
import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class GraveManager {
    private final JavaPlugin plugin;
    private final StorageProvider storage;
    private final GraveBuilder graveBuilder;
    private final CemeteryManager cemeteryManager;
    private final Map<UUID, Grave> gravesById = new LinkedHashMap<>();

    public GraveManager(JavaPlugin plugin, StorageProvider storage, GraveBuilder graveBuilder, CemeteryManager cemeteryManager) {
        this.plugin = plugin;
        this.storage = storage;
        this.graveBuilder = graveBuilder;
        this.cemeteryManager = cemeteryManager;
    }

    public void load() {
        gravesById.clear();
        for (Grave grave : storage.loadGraves()) {
            gravesById.put(grave.getId(), grave);
        }
        plugin.getLogger().info("Loaded " + gravesById.size() + " graves.");
    }

    public void save() {
        storage.saveGraves(gravesById.values());
    }

    public Grave createGrave(Player player, Location source, GraveContext context, List<ItemStack> drops, int xpBottles) {
        Location target = cemeteryManager.shouldAutoRelocate()
                ? cemeteryManager.nextLocation(gravesById.size())
                : graveBuilder.findSafeLocation(source);
        if (target == null) {
            target = graveBuilder.findSafeLocation(source);
        }

        GraveSpawnedEvent event = new GraveSpawnedEvent(player, context, target);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return null;
        }

        Grave grave = new Grave(UUID.randomUUID(), player.getUniqueId(), player.getName());
        grave.setLocation(graveBuilder.findSafeLocation(event.getLocation()));
        grave.setDeathCause(context.getDeathCause());
        grave.setLastWords(context.getLastWords());
        grave.setContextLines(context.getContextLines());
        grave.setJudicial(context.isJudicialExecution());
        grave.setPermanent(context.isPermanent());
        grave.setStoredItems(drops);
        grave.setXpBottles(xpBottles);
        if (plugin.getConfig().getBoolean("epitaph.chest_enabled", true)) {
            long hours = plugin.getConfig().getLong("epitaph.chest_expiry_hours", 48L);
            grave.setChestExpiresAt(Instant.now().plus(hours, ChronoUnit.HOURS));
        }

        graveBuilder.build(grave);
        gravesById.put(grave.getId(), grave);
        save();
        return grave;
    }

    public Optional<Grave> getGrave(UUID graveId) {
        return Optional.ofNullable(gravesById.get(graveId));
    }

    public Optional<Grave> getGraveAt(Location location) {
        String key = LocationUtil.blockKey(location);
        if (key.isBlank()) {
            return Optional.empty();
        }
        return gravesById.values().stream()
                .filter(grave -> key.equals(LocationUtil.blockKey(grave.getLocation()))
                        || key.equals(LocationUtil.blockKey(grave.getSignLocation()))
                        || key.equals(LocationUtil.blockKey(grave.getChestLocation())))
                .findFirst();
    }

    public Optional<Grave> getActiveGrave(UUID ownerId) {
        return gravesById.values().stream()
                .filter(Grave::isActive)
                .filter(grave -> grave.getOwnerId().equals(ownerId))
                .max(Comparator.comparing(Grave::getCreatedAt));
    }

    public Collection<Grave> getActiveGraves() {
        return gravesById.values().stream()
                .filter(Grave::isActive)
                .toList();
    }

    public List<Grave> getHistory(UUID ownerId) {
        return gravesById.values().stream()
                .filter(grave -> grave.getOwnerId().equals(ownerId))
                .sorted(Comparator.comparing(Grave::getCreatedAt).reversed())
                .toList();
    }

    public List<Grave> getAllHistory() {
        return gravesById.values().stream()
                .sorted(Comparator.comparing(Grave::getCreatedAt).reversed())
                .toList();
    }

    public Optional<Grave> findByIdPrefixOrOwner(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String lowered = input.toLowerCase();
        for (Grave grave : gravesById.values()) {
            if (grave.getId().toString().toLowerCase().startsWith(lowered)
                    || grave.getOwnerName().equalsIgnoreCase(input)) {
                return Optional.of(grave);
            }
        }
        try {
            UUID id = UUID.fromString(input);
            return getGrave(id);
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    public boolean removeGrave(UUID graveId, boolean archive) {
        Grave grave = gravesById.get(graveId);
        if (grave == null) {
            return false;
        }
        syncChest(grave);
        graveBuilder.teardown(grave);
        grave.setArchived(true);
        if (!archive) {
            grave.setState(GraveState.GONE);
        }
        save();
        return true;
    }

    public boolean restoreGrave(UUID graveId) {
        Grave grave = gravesById.get(graveId);
        if (grave == null || grave.getLocation() == null) {
            return false;
        }
        grave.setArchived(false);
        if (grave.getState() == GraveState.GONE) {
            grave.setState(GraveState.RUIN);
        }
        graveBuilder.build(grave);
        save();
        return true;
    }

    public boolean retrieve(Grave grave, Player player) {
        if (grave == null || grave.isChestExpired()) {
            return false;
        }
        syncChest(grave);
        List<ItemStack> items = new ArrayList<>(grave.getStoredItems());
        if (grave.getXpBottles() > 0) {
            items.add(new ItemStack(Material.EXPERIENCE_BOTTLE, grave.getXpBottles()));
        }
        Map<Integer, ItemStack> overflow = new HashMap<>();
        for (ItemStack item : items) {
            overflow.putAll(player.getInventory().addItem(item.clone()));
        }
        for (ItemStack item : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
        grave.setStoredItems(List.of());
        grave.setXpBottles(0);
        graveBuilder.removeChest(grave);
        save();
        return true;
    }

    public void syncChest(Grave grave) {
        if (grave == null || grave.getChestLocation() == null || grave.getChestLocation().getWorld() == null) {
            return;
        }
        if (!(grave.getChestLocation().getBlock().getState() instanceof Chest chest)) {
            return;
        }
        Inventory inventory = chest.getBlockInventory();
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                items.add(item.clone());
            }
        }
        grave.setStoredItems(items);
        grave.setXpBottles(0);
    }

    public void expireChest(Grave grave) {
        if (grave == null || grave.isChestExpired()) {
            return;
        }
        grave.setStoredItems(List.of());
        grave.setXpBottles(0);
        grave.setChestExpired(true);
        graveBuilder.removeChest(grave);
        save();
    }

    public GraveBuilder getGraveBuilder() {
        return graveBuilder;
    }
}
