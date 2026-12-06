# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | 🇪🇸 | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Este repositorio está dedicado a los **juegos y mini-proyectos**: experimentos, prototipos y pequeños juegos desarrollados por diversión.

Cada juego vivirá en su propia carpeta con su README, sus fuentes y su configuración de compilación.

## 🚀 CI

Los 9 workflows tomados de [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — compilación de APK debug + release en cada push/PR (artifacts `games-*-apk`)
- `release-apk.yml` — release (APK + archivos `Games-<tag>`) en tags `v*`
- `backup-apk.yml` — copia de seguridad nocturna del APK debug en la rama `backup`
- `night-maintenance.yml` — orquestación de las tareas nocturnas (2:00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — requieren un `crowdin.yml` y el secret `CROWDIN_PERSONAL_TOKEN` antes de activarse

Requisitos para que todo esté en verde: un proyecto Android Gradle en la raíz (workflows build/release/backup) y un `crowdin.yml` + el secret `CROWDIN_PERSONAL_TOKEN` (workflows Crowdin).

## 📄 Licencia

GPL-3.0 — ver [LICENSE](LICENSE).
