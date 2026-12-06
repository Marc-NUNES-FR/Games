# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | 🇸🇪 | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Detta arkiv är tillägnat **spel och miniprojekt**: experiment, prototyper och små spel som utvecklas för kul.

Varje spel kommer att ligga i sin egen mapp med eget README, källkod och byggnadskonfiguration.

## 🚀 CI

Alla 9 workflows hämtade från [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — bygger debug + release APK vid varje push/PR (artifacts `games-*-apk`)
- `release-apk.yml` — release (APK + `Games-<tag>`-arkiv) vid `v*`-taggar
- `backup-apk.yml` — nattlig säkerhetskopiering av debug-APK:n till grenen `backup`
- `night-maintenance.yml` — orkestrering av nattliga uppgifter (02:00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — kräver en `crowdin.yml` och secret `CROWDIN_PERSONAL_TOKEN` före aktivering

Förutsättningar för att allt ska vara grönt: ett Android-Gradle-projekt i roten (build/release/backup-workflows) och en `crowdin.yml` + secret `CROWDIN_PERSONAL_TOKEN` (Crowdin-workflows).

## 📄 Licens

GPL-3.0 — se [LICENSE](LICENSE).
