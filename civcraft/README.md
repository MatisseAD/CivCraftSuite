# CivCraft

CivCraft est le plugin core de la CivCraft Suite. Il orchestre les modules sans les rendre dependants de lui: detection, tableau de bord, diagnostic, API centrale et reload coordonne par reflection.

## Build

```bash
mvn package
```

Le JAR genere est `target/CivCraft-1.0.0.jar`. Le plugin compile en Java 17 contre `spigot-api` 1.20.1 avec `api-version: 1.19`, comme les autres modules de la suite.

## Modules geres

- BountyBoard
- Witness
- Reputation
- Tribunal
- Epitaph
- ReanimateMC, optionnel et externe

## Commandes

1. `/civcraft`
2. `/civcraft modules`
3. `/civcraft status [module]`
4. `/civcraft doctor`
5. `/civcraft reload <module|all>`
6. `/civcraft version`

## API

`CivCraftPlugin#getApi()` expose `CivCraftAPI`, egalement enregistre dans le `ServicesManager` Bukkit. L'API permet de consulter les modules, leurs APIs detectees, le snapshot de sante de la suite et de lancer un reload coordonne.

Le core n'active ou ne desactive pas les autres plugins a chaud. Bukkit/Paper gere mal ce flux selon les serveurs; CivCraft se limite donc volontairement au diagnostic et aux reloads explicites exposes par les modules.
