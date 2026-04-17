package fr.jachou.epitaph.api;

import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface GraveContextProvider {
    void enrich(Player player, GraveContext context);
}
