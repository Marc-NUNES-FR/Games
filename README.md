# 🎮 Games

> 🇫🇷 | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Dépôt dédié aux **jeux et mini-projets** : expérimentations, prototypes et petits jeux développés pour le plaisir.

Chaque jeu vivra dans son propre dossier avec son README, ses sources et sa configuration de build.

## 🚀 CI

Les 9 workflows repris de [Calculator](https://github.com/Marc-NUNES-FR/Calculator) :

- `build-apk.yml` — build APK debug + release à chaque push/PR (artefacts `games-*-apk`)
- `release-apk.yml` — release (APK + archives `Games-<tag>`) sur tag `v*`
- `backup-apk.yml` — sauvegarde nocturne de l'APK debug sur la branche `backup`
- `night-maintenance.yml` — orchestration des tâches de nuit (2h00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — nécessitent un `crowdin.yml` et le secret `CROWDIN_PERSONAL_TOKEN` avant activation

Prérequis pour que tout soit au vert : un projet Android Gradle à la racine (workflows build/release/backup) et un `crowdin.yml` + le secret `CROWDIN_PERSONAL_TOKEN` (workflows Crowdin).

## 📄 Licence

GPL-3.0 — voir [LICENSE](LICENSE).
# Games

Collection de mini-jeux Android (Jetpack Compose), inspirée de l'app *1234 Player Games*.

## État — Partie 1 Player

Cette itération livre la partie **1 Player** : les 6 modes du menu d'accueil sont présents,
seul **1 Player** est actif avec ses 24 jeux :

| | | | |
|---|---|---|---|
| 5 Fruits | Reflex Race | Farkle | Triple |
| Guess the Person | Guess the Animal | Snakes | Nuts and Bolts |
| Color Blocks | Fruit Merge | Spider Solitaire | Golf |
| Throw | Oops | Find Match | Crash It |
| Pizza Memory | Cup Pong | Wheelie | Animal Stack |
| Basketball Hoops | Brainrot Stack | Archery | Gravity Run |

Les modes 2 Players, 3 Players, 4 Players, 2 vs 2 et Party Games sont verrouillés
et arriveront dans de prochaines itérations.

## Build

```bash
./gradlew assembleDebug
```

Le workflow `.github/workflows/build-apk.yml` compile un APK debug à chaque PR/push sur `main`
et le publie en artifact (`games-debug-apk`).

## Stack

- Kotlin + Jetpack Compose (Material 3)
- minSdk 24 / targetSdk 36
- Navigation Compose
- Aucune dépendance externe : tous les jeux sont dessinés en Canvas/Compose avec des emoji
