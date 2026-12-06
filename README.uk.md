# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | 🇺🇦

---

Цей репозиторій присвячений **іграм та мініпроєктам**: експерименти, прототипи та маленькі ігри, створені заради задоволення.

Кожна гра матиме власну папку зі своїм README, вихідним кодом і конфігурацією збірки.

## 🚀 CI

Усі 9 робочих процесів, взяті з [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — збірка debug + release APK при кожному push/PR (артефакти `games-*-apk`)
- `release-apk.yml` — реліз (APK + архіви `Games-<tag>`) на тегах `v*`
- `backup-apk.yml` — нічне резервне копіювання debug-APK у гілку `backup`
- `night-maintenance.yml` — оркестрація нічних завдань (2:00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — потребують `crowdin.yml` і secret `CROWDIN_PERSONAL_TOKEN` перед активацією

Передумови, щоб усе було зеленим: проєкт Android Gradle у корені (workflows build/release/backup) та `crowdin.yml` + secret `CROWDIN_PERSONAL_TOKEN` (Crowdin-workflows).

## 📄 Ліцензія

GPL-3.0 — дивіться [LICENSE](LICENSE).
