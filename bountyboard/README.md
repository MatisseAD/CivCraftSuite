# BountyBoard

BountyBoard est un plugin Minecraft Spigot/Paper/Purpur pour la CivCraft Suite. Il ajoute des primes physiques: un joueur prepare une prime, place un panneau dans le monde, puis un chasseur rapporte un token de preuve au panneau pour recuperer la recompense.

## Build

```bash
mvn package
```

Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, afin de rester dans la cible du CDC pour Minecraft 1.19.x a 1.21.x. Le JAR genere est `target/BountyBoard-1.0.0.jar`.

## Boucle de jeu

1. Tenir les items de recompense en main.
2. Executer `/bb place <cible>`.
3. Taper `CONFIRMER` dans le chat.
4. Placer le panneau d'avis de recherche recu.
5. La mort de la cible genere un token de preuve dans l'inventaire du tueur.
6. Clic droit sur le panneau avec le token pour reclamer toute la recompense cumulee.

Les primes expirent apres le delai configure. Les recompenses expirees sont stockees dans un courrier persistant et rendues au commanditaire lors de sa prochaine connexion.

## Roadmap prise en compte

- ReanimateMC: detection optionnelle au demarrage et commande `/bb arrest <cible>` pour generer un token d'arrestation.
- Witness: stub optionnel conserve pour de futures primes automatiques apres crime detecte.
- Reputation: stub optionnel conserve pour de futurs ajustements sociaux ou reductions.
- Tribunal: stub optionnel conserve pour que les tokens d'arrestation puissent etre routes vers une procedure judiciaire.
- SQLite: classe reservee au stockage haute charge prevu dans la roadmap; le stockage YAML est l'implementation active par defaut.
