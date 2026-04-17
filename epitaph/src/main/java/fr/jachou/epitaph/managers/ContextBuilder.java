package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.GraveContextProvider;
import fr.jachou.epitaph.api.models.GraveContext;
import fr.jachou.epitaph.api.models.LastWords;
import fr.jachou.epitaph.integrations.IntegrationManager;
import fr.jachou.epitaph.utils.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

public class ContextBuilder {
    private final LastWordsManager lastWordsManager;
    private final IntegrationManager integrationManager;
    private final List<GraveContextProvider> providers = new CopyOnWriteArrayList<>();

    public ContextBuilder(LastWordsManager lastWordsManager, IntegrationManager integrationManager) {
        this.lastWordsManager = lastWordsManager;
        this.integrationManager = integrationManager;
    }

    public GraveContext build(Player player, PlayerDeathEvent event) {
        GraveContext context = new GraveContext();
        context.setDeathCause(deathCause(player, event));

        Optional<LastWords> lastWords = lastWordsManager.getRecent(player.getUniqueId());
        lastWords.ifPresent(words -> {
            context.setLastWords(words.getMessage());
            context.addContextLine("Derniers mots: " + words.getMessage());
        });

        if (player.hasMetadata("tribunal.execution")) {
            context.setJudicialExecution(true);
            context.addContextLine("Execution judiciaire");
        }

        integrationManager.enrich(player, context);
        for (GraveContextProvider provider : providers) {
            provider.enrich(player, context);
        }
        return context;
    }

    public void addProvider(GraveContextProvider provider) {
        if (provider != null) {
            providers.add(provider);
        }
    }

    private String deathCause(Player player, PlayerDeathEvent event) {
        if (event.getDeathMessage() != null && !event.getDeathMessage().isBlank()) {
            String playerName = player.getName();
            return event.getDeathMessage().replace(playerName, "").trim();
        }
        EntityDamageEvent damageEvent = player.getLastDamageCause();
        if (damageEvent == null) {
            return "Mort inconnue";
        }
        return TextUtil.enumName(damageEvent.getCause().name());
    }

    public boolean isLastWordsFresh(LastWords words, int seconds) {
        return Duration.between(words.getSpokenAt(), Instant.now()).getSeconds() <= seconds;
    }
}
