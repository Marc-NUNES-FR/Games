# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | 🇧🇷 | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

Este repositório é dedicado aos **jogos e mini-projetos**: experimentações, protótipos e pequenos jogos desenvolvidos por diversão.

Cada jogo viverá em sua própria pasta com o seu README, os seus fontes e a sua configuração de build.

## 🚀 CI

Os 9 workflows retirados de [Calculator](https://github.com/Marc-NUNES-FR/Calculator):

- `build-apk.yml` — build de APK debug + release a cada push/PR (artifacts `games-*-apk`)
- `release-apk.yml` — release (APK + arquivos `Games-<tag>`) em tags `v*`
- `backup-apk.yml` — backup noturno do APK debug na branch `backup`
- `night-maintenance.yml` — orquestração das tarefas noturnas (2h00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — exigem um `crowdin.yml` e o secret `CROWDIN_PERSONAL_TOKEN` antes da ativação

Pré-requisitos para que tudo fique verde: um projeto Android Gradle na raiz (workflows build/release/backup) e um `crowdin.yml` + o secret `CROWDIN_PERSONAL_TOKEN` (workflows Crowdin).

## 📄 Licença

GPL-3.0 — veja [LICENSE](LICENSE).
