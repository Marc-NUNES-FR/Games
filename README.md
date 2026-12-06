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
