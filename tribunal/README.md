# Tribunal

Tribunal est le plugin de justice par les joueurs de la CivCraft Suite. Il transforme les rapports Witness en dossiers, convoque l'accuse, selectionne un jury, gere les votes, rend un verdict et applique des sentences concretes.

## Build

```bash
mvn package
```

Le JAR genere est `target/Tribunal-1.0.0.jar`. Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, pour rester compatible avec Spigot/Paper/Purpur 1.19.x a 1.21.x.

## Fonctionnalites livrees

- Ouverture de dossier via `/tribunal file <accuse>` en scannant les livres de rapport Witness de l'inventaire.
- Convocation avec delai configurable et procedure par contumace.
- Elections de juges, candidatures, votes, mandats et destitution.
- Demarrage de proces, selection de jury, vote juré par commande ou laine rouge/verte.
- Phases de proces, citation de rapport, chat restreint accusation/defense.
- Verdict automatique selon la majorite du jury, avec override permissionné et loggable.
- Sentences: prison, amende, penalite reputation, execution, zone ban et travaux d'interet general.
- Grace, appel, prison persistante, salle Tribunal physique via `/tribunal setroom`.
- API publique, evenements Bukkit et stockage YAML.
- Integrations optionnelles avec Witness, BountyBoard, Reputation, ReanimateMC et Epitaph.

## Commandes principales

1. `/tribunal file <accuse>`
2. `/tribunal status <id>`
3. `/tribunal candidate`
4. `/tribunal vote <joueur>`
5. `/tribunal election start [heures]`
6. `/tribunal election close [nombre_juges]`
7. `/tribunal start <id>`
8. `/tribunal cite <rapport_id>`
9. `/tribunal plead <accusation|defense|deliberation>`
10. `/tribunal jury <coupable|innocent>`
11. `/tribunal verdict <id> [COUPABLE|INNOCENT|NULS|CONTUMACE]`
12. `/tribunal sentence <id> <type> [valeur]`
13. `/tribunal pardon <joueur>`
14. `/tribunal appeal <id>`
15. `/tribunal setroom`
16. `/tribunal reload`
17. `/tribunal debug`

## Roadmap prise en compte

- Witness: requis par defaut pour les dossiers; les livres Witness sont lus via leurs PersistentDataContainer keys.
- BountyBoard: annulation/creation de prime par reflection quand l'API est disponible.
- Reputation: application des bonus/malus de verdict, sentence et grace par reflection.
- ReanimateMC: execution judiciaire branchable; fallback propre sur mort Bukkit classique.
- Epitaph: stub conserve pour les tombes judiciaires futures.
- SQLite: classe reservee au stockage haute charge; YAML est l'implementation active pour conserver zero dependance obligatoire.

Note technique: les podiums physiques sont volontairement simples en v1: le pupitre juge utilise un lectern, et les bancs de jurés peuvent utiliser laine rouge/verte pour voter. Les blocs craftables dedies pourront etre ajoutes sans changer les modeles de proces.
