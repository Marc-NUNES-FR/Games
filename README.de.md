# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | 🇩🇪 | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Dieses Repository ist **Spielen und Mini-Projekten** gewidmet: Experimente, Prototypen und kleine Spiele, die aus Spaß entwickelt werden.

Jedes Spiel wird in seinem eigenen Ordner mit README, Quellcode und Build-Konfiguration liegen.

## 🚀 CI

Alle 9 Workflows übernommen von [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — Debug- + Release-APK-Build bei jedem Push/PR (Artefakte `games-*-apk`)
- `release-apk.yml` — Release (APK + `Games-<tag>`-Archive) bei `v*`-Tags
- `backup-apk.yml` — nächtliches Backup der Debug-APK auf den Branch `backup`
- `night-maintenance.yml` — Orchestrierung der nächtlichen Aufgaben (2:00 Uhr UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — benötigen eine `crowdin.yml` und das Secret `CROWDIN_PERSONAL_TOKEN` vor der Aktivierung

Voraussetzungen, damit alles grün bleibt: ein Android-Gradle-Projekt im Stammverzeichnis (Build-/Release-/Backup-Workflows) und eine `crowdin.yml` + das Secret `CROWDIN_PERSONAL_TOKEN` (Crowdin-Workflows).

## 📄 Lizenz

GPL-3.0 — siehe [LICENSE](LICENSE).
