package fr.jachou.bountyboard.managers;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyToken;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class TokenManager {
    private final BountyBoardPlugin plugin;
    private final NamespacedKey markerKey;
    private final NamespacedKey bountyKey;
    private final NamespacedKey targetKey;
    private final NamespacedKey hunterKey;
    private final NamespacedKey issuedKey;
    private final NamespacedKey typeKey;

    public TokenManager(BountyBoardPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "proof_token");
        this.bountyKey = new NamespacedKey(plugin, "bounty_id");
        this.targetKey = new NamespacedKey(plugin, "target_uuid");
        this.hunterKey = new NamespacedKey(plugin, "hunter_uuid");
        this.issuedKey = new NamespacedKey(plugin, "issued_at");
        this.typeKey = new NamespacedKey(plugin, "token_type");
    }

    public ItemStack createToken(BountyEntry entry, UUID hunter, BountyToken.Type type) {
        BountyToken token = new BountyToken(entry.getId(), entry.getTarget(), hunter, System.currentTimeMillis(), type);
        Material material = resolveMaterial(type);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getMessages().raw(type == BountyToken.Type.ARREST ? "token.arrest-name" : "token.name", Map.of()));
            meta.setLore(plugin.getMessages().getList("token.lore", Map.of(
                "target", entry.getTargetName(),
                "hunter", plugin.getServer().getOfflinePlayer(hunter).getName() == null ? hunter.toString() : plugin.getServer().getOfflinePlayer(hunter).getName(),
                "bounty", entry.getId()
            )));
            PersistentDataContainer container = meta.getPersistentDataContainer();
            container.set(markerKey, PersistentDataType.INTEGER, 1);
            container.set(bountyKey, PersistentDataType.STRING, token.getBountyId());
            container.set(targetKey, PersistentDataType.STRING, token.getTarget().toString());
            container.set(hunterKey, PersistentDataType.STRING, token.getHunter().toString());
            container.set(issuedKey, PersistentDataType.LONG, token.getIssuedAt());
            container.set(typeKey, PersistentDataType.STRING, token.getType().name());
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<BountyToken> readToken(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (!container.has(markerKey, PersistentDataType.INTEGER)) {
            return Optional.empty();
        }
        String bountyId = container.get(bountyKey, PersistentDataType.STRING);
        String target = container.get(targetKey, PersistentDataType.STRING);
        String hunter = container.get(hunterKey, PersistentDataType.STRING);
        Long issuedAt = container.get(issuedKey, PersistentDataType.LONG);
        String type = container.get(typeKey, PersistentDataType.STRING);
        if (bountyId == null || target == null || hunter == null || issuedAt == null || type == null) {
            return Optional.empty();
        }
        return Optional.of(new BountyToken(
            bountyId,
            UUID.fromString(target),
            UUID.fromString(hunter),
            issuedAt,
            BountyToken.Type.valueOf(type)
        ));
    }

    public boolean isToken(ItemStack item) {
        return readToken(item).isPresent();
    }

    private Material resolveMaterial(BountyToken.Type type) {
        String path = type == BountyToken.Type.ARREST ? "integration.reanimatemc.arrest_token_item" : "bountyboard.token_item";
        String configured = plugin.getConfig().getString(path, type == BountyToken.Type.ARREST ? "EMERALD" : "PAPER");
        Material material = Material.matchMaterial(configured);
        return material == null ? Material.PAPER : material;
    }
}
