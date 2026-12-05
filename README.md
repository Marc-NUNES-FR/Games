# 🎮 Games

> 🇫🇷 | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Dépôt dédié aux **jeux et mini-projets** : expérimentations, prototypes et petits jeux développés pour le plaisir.

Chaque jeu vivra dans son propre dossier avec son README, ses sources et sa configuration de build.

## 🚀 CI

Workflows GitHub Actions (repris de [Calculator](https://github.com/Marc-NUNES-FR/Calculator)) :

- `greetings.yml` — souhaite la bienvenue aux nouveaux contributeurs (issues et PR)
- `cleanup-workflow-runs.yml` — purge des anciens runs de workflows (manuel)
- `cleanup-merged-pr-branches.yml` — suppression des branches de PR fusionnées (manuel)
- `night-maintenance.yml` — lance les deux nettoyages chaque nuit à 2h00 UTC

Les workflows de build/release APK ne sont pas installés : ce dépôt ne contient pas encore de projet Android. Ils seront ajoutés au moment du premier jeu sous Gradle.

## 📄 Licence

GPL-3.0 — voir [LICENSE](LICENSE).
