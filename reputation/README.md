# Reputation

Reputation est le plugin de score social public de la CivCraft Suite. Il maintient un score de -100 a +100 pour chaque joueur, l'associe a des paliers configurables, l'affiche via nametags et panneaux physiques, puis applique des consequences concrètes comme les zones a seuil.

## Build

```bash
mvn package
```

Le JAR genere est `target/Reputation-1.0.0.jar`. Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, pour rester compatible avec la cible Spigot/Paper/Purpur 1.19.x a 1.21.x.

## Fonctionnalites livrees

- Scores bornes entre `min_score` et `max_score`, avec score de depart configurable.
- Paliers de reputation configurables dans `tiers.yml`.
- Nametags scoreboard optionnels, masquage possible des joueurs neutres.
- Historique horodate des modifications de score.
- Fiche `/rep <joueur>`, historique, top/flop cache, commandes admin.
- Panneaux physiques de reputation via `/rep sign <joueur>` ou panneau manuel `[rep]`.
- Zones protegees par chunk via `/rep zone set <seuil>` et `/rep zone remove`.
- Decroissance naturelle optionnelle.
- API publique et evenements Bukkit cancellables.
- Hooks optionnels vers Witness et BountyBoard par reflection, sans dependance obligatoire.

## Commandes principales

1. `/rep <joueur>`
2. `/rep top`
3. `/rep history <joueur>`
4. `/rep give <joueur> <points> [raison]`
5. `/rep set <joueur> <score> [raison]`
6. `/rep reset <joueur>`
7. `/rep sign <joueur>`
8. `/rep zone set <seuil>`
9. `/rep zone remove`
10. `/rep reload`
11. `/rep debug`

## Roadmap prise en compte

- Witness: ecoute dynamique de `ReportCreatedEvent` et `BraveryReportEvent` si Witness est present.
- BountyBoard: ecoute dynamique des reclamations de prime; preparation de prime automatique pour les joueurs entrant dans un palier avec `auto_bounty`.
- ReanimateMC: configuration et placeholders d'integration conserves, en attente d'evenements/API publics.
- Tribunal: configuration et stub conserves pour condamnations/acquittements futurs.
- SQLite: classe reservee au stockage haute charge; YAML est l'implementation active.

Note technique: les zones protegees sont basees sur le chunk courant pour rester simples et sans dependance a un plugin de region. Les serveurs qui veulent des regions polygonales pourront brancher cette logique sur WorldGuard ou une API CivCraft ulterieure.
