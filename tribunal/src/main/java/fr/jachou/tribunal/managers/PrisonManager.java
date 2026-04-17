package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.PrisonTerm;
import fr.jachou.tribunal.utils.LocationUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class PrisonManager {
    private final TribunalPlugin plugin;
    private final Map<UUID, PrisonTerm> terms = new ConcurrentHashMap<>();

    public PrisonManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(Map<UUID, PrisonTerm> loadedTerms) {
        terms.clear();
        terms.putAll(loadedTerms);
    }

    public void imprison(Player player, String trialId, int minutes) {
        long now = System.currentTimeMillis();
        PrisonTerm term = new PrisonTerm(player.getUniqueId(), trialId, now, now + minutes * 60L * 1000L);
        terms.put(player.getUniqueId(), term);
        Location cell = LocationUtil.deserialize(plugin.getConfig().getString("sentences.prison.cell_location"));
        if (cell != null) {
            player.teleport(cell);
        }
        plugin.getTrialManager().save();
    }

    public boolean pardon(UUID player) {
        PrisonTerm term = terms.get(player);
        if (term == null || term.isPardoned()) {
            return false;
        }
        term.setPardoned(true);
        plugin.getTrialManager().save();
        return true;
    }

    public boolean isImprisoned(UUID player) {
        PrisonTerm term = terms.get(player);
        return term != null && !term.isPardoned() && term.getExpiresAt() > System.currentTimeMillis();
    }

    public long getRemainingSeconds(UUID player) {
        PrisonTerm term = terms.get(player);
        if (term == null || term.isPardoned()) {
            return 0L;
        }
        return Math.max(0L, (term.getExpiresAt() - System.currentTimeMillis()) / 1000L);
    }

    public Optional<PrisonTerm> getTerm(UUID player) {
        return Optional.ofNullable(terms.get(player));
    }

    public Map<UUID, PrisonTerm> getTerms() {
        return new HashMap<>(terms);
    }

    public void tick() {
        boolean changed = terms.values().removeIf(term -> term.isPardoned() || term.getExpiresAt() <= System.currentTimeMillis());
        if (changed) {
            plugin.getTrialManager().save();
        }
    }
}
