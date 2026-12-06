# 🎮 Games

> [🇫🇷](README.md) | 🇬🇧 | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

This repository hosts **games and side projects**: experiments, prototypes, and small games built for fun.

Each game will live in its own folder with its README, sources, and build configuration.

## 🚀 CI

All 9 workflows taken from [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — debug + release APK build on every push/PR (`games-*-apk` artifacts)
- `release-apk.yml` — release (APK + `Games-<tag>` archives) on `v*` tags
- `backup-apk.yml` — nightly backup of the debug APK to the `backup` branch
- `night-maintenance.yml` — orchestration of nightly tasks (2:00 AM UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — require a `crowdin.yml` and the `CROWDIN_PERSONAL_TOKEN` secret before activation

Prerequisites for everything to stay green: an Android Gradle project at the root (build/release/backup workflows) and a `crowdin.yml` + the `CROWDIN_PERSONAL_TOKEN` secret (Crowdin workflows).

## 📄 License

GPL-3.0 — see [LICENSE](LICENSE).
