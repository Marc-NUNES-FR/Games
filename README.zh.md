# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | 🇨🇳 | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

---

本仓库专注于**游戏和小项目**：实验、原型以及为乐趣而开发的小游戏。

每个游戏都将放在自己的文件夹中，包含自己的 README、源码和构建配置。

## 🚀 CI

取自 [Calculator](https://github.com/Marc-NUNES-FR/Calculator) 的全部 9 个工作流：

- `build-apk.yml` — 每次推送/PR 时构建 debug + release APK（artifact `games-*-apk`）
- `release-apk.yml` — 在 `v*` 标签上发布（APK + `Games-<tag>` 归档）
- `backup-apk.yml` — 每晚将 debug APK 备份到 `backup` 分支
- `night-maintenance.yml` — 夜间任务编排（2:00 UTC）
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — 激活前需要 `crowdin.yml` 和 secret `CROWDIN_PERSONAL_TOKEN`

要让一切保持绿色，需要：根目录下有 Android Gradle 项目（build/release/backup 工作流），以及 `crowdin.yml` + secret `CROWDIN_PERSONAL_TOKEN`（Crowdin 工作流）。

## 📄 许可证

GPL-3.0 — 参见 [LICENSE](LICENSE)。
