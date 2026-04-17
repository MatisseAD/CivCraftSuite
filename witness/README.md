# Witness

Witness est le plugin de detection sociale des crimes pour la CivCraft Suite. Il enregistre un crime seulement si au moins un temoin eligible se trouve dans le rayon configure, puis cree un rapport physique sous forme de livre signe et met a jour le casier judiciaire du criminel.

## Build

```bash
mvn package
```

Le JAR genere est `target/Witness-1.0.0.jar`. Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, pour rester compatible avec la cible Spigot/Paper/Purpur 1.19.x a 1.21.x.

## Fonctionnalites livrees

- Detection de meurtres de joueur, agressions non fatales, incendies volontaires, et stubs configurables pour vol de coffre/destruction de bloc.
- Detection de temoins par rayon, permission `witness.immune`, permission `witness.notarget`, mode spectateur exclu, et ligne de vue configurable.
- Rapport de crime sous forme de livre signe avec identifiant persistant.
- Casier judiciaire YAML avec prescription configurable et commandes publiques/judge/admin.
- Zones publiques avec avis physique sur panneau.
- API publique et evenements Bukkit pour les autres plugins.
- Integrations optionnelles detectees au demarrage: ReanimateMC, BountyBoard, Reputation, Tribunal.

## Commandes principales

1. `/witness record <joueur> [--full]`
2. `/witness crimes`
3. `/witness report <id>`
4. `/witness pardon <joueur> <id>`
5. `/witness clearall <joueur>`
6. `/witness zone add <nom>`
7. `/witness reload`
8. `/witness debug`

## Roadmap prise en compte

- ReanimateMC: hook detecte et pret pour KO/bravery report quand l'API evenementielle du plugin est exposee.
- BountyBoard: depot manuel d'un livre sur un panneau pour preparer une prime via reflection, sans dependance obligatoire.
- Reputation et Tribunal: stubs conserves pour transmettre les penalites et rapports lorsque leurs API seront disponibles.
- SQLite: classe reservee au stockage haute charge; YAML est l'implementation active.

Note technique: la ligne de vue utilise le raycast Bukkit synchrone afin de rester thread-safe avec Spigot. Elle est limitee au rayon configure et peut etre desactivee dans `config.yml` pour les serveurs a architecture complexe.
