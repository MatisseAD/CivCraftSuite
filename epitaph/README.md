# Epitaph

Epitaph est le module de tombes physiques de la CivCraft Suite. Il transforme une mort reelle en lieu de memoire: sepulture en blocs, pancarte, tete du joueur, coffre verrouille, dernier message, registre des morts et contexte venu des autres plugins quand ils sont presents.

## Build

```bash
mvn package
```

Le JAR genere est `target/Epitaph-1.0.0.jar`. Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, pour rester compatible avec Spigot/Paper/Purpur 1.19.x a 1.21.x.

## Fonctionnalites livrees

- Creation automatique d'une tombe physique sur mort Bukkit reelle, avec recherche de position sure.
- Structure de tombe: socle, pancarte RIP, tete du joueur via ArmorStand invisible, coffre optionnel et particules de fumee temporaires.
- Pancarte enrichie: nom, date, cause de mort et contexte majeur.
- Coffre funeraire verrouille au proprietaire et aux admins, expiration configurable, restitution par commande.
- Conversion optionnelle de l'XP droppee en bouteilles d'experience stockees.
- Derniers mots: dernier message de chat dans une fenetre configurable.
- Degradation configurable: FRESH, ANCIENT, RUIN, GONE, avec mise a jour visuelle.
- Livre des morts persistant, statistiques et historique par joueur.
- Cimetiere optionnel avec point de base, grille et teleportation de visite.
- API publique, providers de contexte et evenements Bukkit cancellables.
- Integrations optionnelles par reflection avec ReanimateMC, BountyBoard, Witness, Reputation et Tribunal.

## Commandes principales

1. `/epitaph`
2. `/epitaph find [joueur]`
3. `/epitaph visit <joueur>`
4. `/epitaph list [joueur]`
5. `/epitaph book [joueur]`
6. `/epitaph stats`
7. `/epitaph retrieve [tombe|joueur]`
8. `/epitaph remove <tombe|joueur>`
9. `/epitaph restore <tombe>`
10. `/epitaph cemetery set`
11. `/epitaph cemetery info`
12. `/epitaph reload`

## Roadmap prise en compte

- ReanimateMC: Epitaph ne cree une tombe que sur l'evenement de mort Bukkit, ce qui evite les K.O. non lethaux; un contexte "mort finale" est ajoute quand le plugin est present.
- BountyBoard: tentative de lecture de l'API publique via reflection pour afficher prime, chasseur et valeur.
- Witness: tentative de lecture de rapports recents et du nombre de temoins via reflection; les tombes peuvent servir de preuve durable.
- Reputation: snapshot du score et du rang au moment de la mort si l'API est disponible.
- Tribunal: metadata `tribunal.execution` et API `spawnGrave(Player, GraveContext)` pour tombes judiciaires en obsidienne et permanentes.
- SQLite: classe reservee pour un stockage haute charge; YAML est l'implementation active sans dependance obligatoire.
