package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveState;
import fr.jachou.epitaph.utils.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

public class GraveBuilder {
    private final JavaPlugin plugin;
    private final NamespacedKey graveIdKey;
    private final NamespacedKey ownerIdKey;

    public GraveBuilder(JavaPlugin plugin) {
        this.plugin = plugin;
        this.graveIdKey = new NamespacedKey(plugin, "grave_id");
        this.ownerIdKey = new NamespacedKey(plugin, "owner_id");
    }

    public Location findSafeLocation(Location source) {
        World world = source.getWorld();
        if (world == null) {
            return source;
        }
        int radius = plugin.getConfig().getInt("epitaph.safe_location_radius", 5);
        int startX = source.getBlockX();
        int startZ = source.getBlockZ();
        int startY = Math.min(world.getMaxHeight() - 3, Math.max(world.getMinHeight() + 1, source.getBlockY() + 2));

        for (int distance = 0; distance <= radius; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dz = -distance; dz <= distance; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) {
                        continue;
                    }
                    Location candidate = scanColumn(world, startX + dx, startZ + dz, startY);
                    if (candidate != null) {
                        return candidate;
                    }
                }
            }
        }
        return source.getBlock().getLocation();
    }

    public void build(Grave grave) {
        Location baseLocation = grave.getLocation();
        if (baseLocation == null || baseLocation.getWorld() == null) {
            return;
        }

        Block base = baseLocation.getBlock();
        base.setType(blockForState(grave), false);
        tag(base, grave);

        Block signBlock = base.getRelative(0, 1, 0);
        signBlock.setType(grave.isJudicial() ? Material.DARK_OAK_SIGN : Material.OAK_SIGN, false);
        updateSign(signBlock, grave);
        grave.setSignLocation(signBlock.getLocation());

        if (plugin.getConfig().getBoolean("epitaph.chest_enabled", true) && !grave.isChestExpired()) {
            Block chestBlock = base.getRelative(1, 0, 0);
            chestBlock.setType(Material.CHEST, false);
            tag(chestBlock, grave);
            if (chestBlock.getState() instanceof Chest chest) {
                chest.getBlockInventory().clear();
                int slot = 0;
                for (ItemStack item : grave.getStoredItems()) {
                    if (item != null && slot < chest.getBlockInventory().getSize()) {
                        chest.getBlockInventory().setItem(slot++, item.clone());
                    }
                }
                if (grave.getXpBottles() > 0 && slot < chest.getBlockInventory().getSize()) {
                    chest.getBlockInventory().setItem(slot, new ItemStack(Material.EXPERIENCE_BOTTLE, grave.getXpBottles()));
                }
                chest.update(true);
            }
            grave.setChestLocation(chestBlock.getLocation());
        }

        spawnHead(grave);
        if (plugin.getConfig().getBoolean("epitaph.particles_enabled", true) && grave.getState() == GraveState.FRESH) {
            startSmoke(grave);
        }
    }

    public void updateForState(Grave grave) {
        if (grave.getState() == GraveState.GONE) {
            teardown(grave);
            return;
        }
        Location baseLocation = grave.getLocation();
        if (baseLocation == null || baseLocation.getWorld() == null) {
            return;
        }
        Block base = baseLocation.getBlock();
        base.setType(blockForState(grave), false);
        tag(base, grave);
        if (grave.getSignLocation() != null) {
            updateSign(grave.getSignLocation().getBlock(), grave);
        }
    }

    public void removeChest(Grave grave) {
        Location chestLocation = grave.getChestLocation();
        if (chestLocation != null && chestLocation.getWorld() != null) {
            chestLocation.getBlock().setType(Material.AIR, false);
        }
        grave.setChestLocation(null);
    }

    public void teardown(Grave grave) {
        clearBlock(grave.getChestLocation());
        clearBlock(grave.getSignLocation());
        clearBlock(grave.getLocation());
        UUID armorStandId = grave.getArmorStandId();
        if (armorStandId != null) {
            Entity entity = Bukkit.getEntity(armorStandId);
            if (entity != null) {
                entity.remove();
            }
        }
    }

    public UUID readGraveId(Block block) {
        if (block == null) {
            return null;
        }
        BlockState state = block.getState();
        if (!(state instanceof TileState tileState)) {
            return null;
        }
        String raw = tileState.getPersistentDataContainer().get(graveIdKey, PersistentDataType.STRING);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private Location scanColumn(World world, int x, int z, int startY) {
        for (int y = startY; y >= world.getMinHeight() + 1; y--) {
            Block ground = world.getBlockAt(x, y - 1, z);
            Block feet = world.getBlockAt(x, y, z);
            Block head = world.getBlockAt(x, y + 1, z);
            if (ground.getType().isSolid() && canReplace(feet) && canReplace(head)) {
                return new Location(world, x, y, z);
            }
        }
        return null;
    }

    private boolean canReplace(Block block) {
        Material type = block.getType();
        return type.isAir() || block.isPassable() || type == Material.WATER || type == Material.LAVA;
    }

    private Material blockForState(Grave grave) {
        if (grave.isJudicial()) {
            return Material.OBSIDIAN;
        }
        if (grave.getState() == GraveState.ANCIENT) {
            return Material.MOSSY_STONE_BRICKS;
        }
        if (grave.getState() == GraveState.RUIN) {
            return Material.COBBLESTONE;
        }
        return Material.SMOOTH_STONE;
    }

    private void updateSign(Block signBlock, Grave grave) {
        if (!(signBlock.getState() instanceof Sign sign)) {
            return;
        }
        sign.setLine(0, grave.isJudicial() ? "[Justice]" : "RIP");
        sign.setLine(1, TextUtil.fit(grave.getOwnerName(), 15));
        sign.setLine(2, TextUtil.shortDate(grave.getCreatedAt()));
        sign.setLine(3, TextUtil.fit(grave.getDeathCause(), 15));
        sign.getPersistentDataContainer().set(graveIdKey, PersistentDataType.STRING, grave.getId().toString());
        sign.getPersistentDataContainer().set(ownerIdKey, PersistentDataType.STRING, grave.getOwnerId().toString());
        sign.update(true);
    }

    private void tag(Block block, Grave grave) {
        BlockState state = block.getState();
        if (state instanceof TileState tileState) {
            PersistentDataContainer container = tileState.getPersistentDataContainer();
            container.set(graveIdKey, PersistentDataType.STRING, grave.getId().toString());
            container.set(ownerIdKey, PersistentDataType.STRING, grave.getOwnerId().toString());
            tileState.update(true);
        }
    }

    private void spawnHead(Grave grave) {
        Location baseLocation = grave.getLocation();
        if (baseLocation == null || baseLocation.getWorld() == null) {
            return;
        }
        if (grave.getArmorStandId() != null && Bukkit.getEntity(grave.getArmorStandId()) != null) {
            return;
        }
        Location standLocation = baseLocation.clone().add(0.5, 1.35, 0.5);
        ArmorStand stand = baseLocation.getWorld().spawn(standLocation, ArmorStand.class, armorStand -> {
            armorStand.setInvisible(true);
            armorStand.setGravity(false);
            armorStand.setSmall(true);
            armorStand.setMarker(true);
            armorStand.setCustomName("Epitaph:" + grave.getOwnerName());
            armorStand.setCustomNameVisible(false);
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            if (skull.getItemMeta() instanceof SkullMeta meta) {
                meta.setOwningPlayer(Bukkit.getOfflinePlayer(grave.getOwnerId()));
                skull.setItemMeta(meta);
            }
            if (armorStand.getEquipment() != null) {
                armorStand.getEquipment().setHelmet(skull);
            }
            armorStand.getPersistentDataContainer().set(graveIdKey, PersistentDataType.STRING, grave.getId().toString());
        });
        grave.setArmorStandId(stand.getUniqueId());
    }

    private void startSmoke(Grave grave) {
        Location location = grave.getLocation();
        if (location == null || location.getWorld() == null) {
            return;
        }
        int seconds = plugin.getConfig().getInt("epitaph.particles_duration_seconds", 60);
        new BukkitRunnable() {
            private int ticks;

            @Override
            public void run() {
                if (ticks >= seconds) {
                    cancel();
                    return;
                }
                location.getWorld().spawnParticle(Particle.SMOKE_NORMAL, location.clone().add(0.5, 1.2, 0.5), 6, 0.2, 0.35, 0.2, 0.01);
                ticks++;
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void clearBlock(Location location) {
        if (location != null && location.getWorld() != null) {
            location.getBlock().setType(Material.AIR, false);
        }
    }
}
