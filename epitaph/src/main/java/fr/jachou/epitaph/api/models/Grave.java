package fr.jachou.epitaph.api.models;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Grave {
    private final UUID id;
    private final UUID ownerId;
    private final String ownerName;
    private Location location;
    private Location signLocation;
    private Location chestLocation;
    private UUID armorStandId;
    private Instant createdAt;
    private Instant chestExpiresAt;
    private GraveState state = GraveState.FRESH;
    private String deathCause = "Inconnue";
    private String lastWords = "";
    private final List<String> contextLines = new ArrayList<>();
    private final List<ItemStack> storedItems = new ArrayList<>();
    private int xpBottles;
    private boolean archived;
    private boolean judicial;
    private boolean permanent;
    private boolean chestExpired;

    public Grave(UUID id, UUID ownerId, String ownerName) {
        this.id = id;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public void setLocation(Location location) {
        this.location = location == null ? null : location.clone();
    }

    public Location getSignLocation() {
        return signLocation == null ? null : signLocation.clone();
    }

    public void setSignLocation(Location signLocation) {
        this.signLocation = signLocation == null ? null : signLocation.clone();
    }

    public Location getChestLocation() {
        return chestLocation == null ? null : chestLocation.clone();
    }

    public void setChestLocation(Location chestLocation) {
        this.chestLocation = chestLocation == null ? null : chestLocation.clone();
    }

    public UUID getArmorStandId() {
        return armorStandId;
    }

    public void setArmorStandId(UUID armorStandId) {
        this.armorStandId = armorStandId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getChestExpiresAt() {
        return chestExpiresAt;
    }

    public void setChestExpiresAt(Instant chestExpiresAt) {
        this.chestExpiresAt = chestExpiresAt;
    }

    public GraveState getState() {
        return state;
    }

    public void setState(GraveState state) {
        this.state = state;
    }

    public String getDeathCause() {
        return deathCause;
    }

    public void setDeathCause(String deathCause) {
        this.deathCause = deathCause == null ? "Inconnue" : deathCause;
    }

    public String getLastWords() {
        return lastWords;
    }

    public void setLastWords(String lastWords) {
        this.lastWords = lastWords == null ? "" : lastWords;
    }

    public List<String> getContextLines() {
        return Collections.unmodifiableList(contextLines);
    }

    public void setContextLines(List<String> lines) {
        contextLines.clear();
        if (lines != null) {
            contextLines.addAll(lines);
        }
    }

    public List<ItemStack> getStoredItems() {
        return storedItems;
    }

    public void setStoredItems(List<ItemStack> items) {
        storedItems.clear();
        if (items != null) {
            for (ItemStack item : items) {
                if (item != null) {
                    storedItems.add(item.clone());
                }
            }
        }
    }

    public int getXpBottles() {
        return xpBottles;
    }

    public void setXpBottles(int xpBottles) {
        this.xpBottles = Math.max(0, xpBottles);
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public boolean isJudicial() {
        return judicial;
    }

    public void setJudicial(boolean judicial) {
        this.judicial = judicial;
    }

    public boolean isPermanent() {
        return permanent;
    }

    public void setPermanent(boolean permanent) {
        this.permanent = permanent;
    }

    public boolean isChestExpired() {
        return chestExpired;
    }

    public void setChestExpired(boolean chestExpired) {
        this.chestExpired = chestExpired;
    }

    public boolean isActive() {
        return !archived && state != GraveState.GONE;
    }

    public DeathRecord toDeathRecord() {
        return new DeathRecord(id, ownerId, ownerName, createdAt, location, deathCause, lastWords, state, contextLines);
    }
}
