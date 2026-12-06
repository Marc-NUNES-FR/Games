# 🎮 Games

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | 🇰🇷 | [🇺🇦](README.uk.md)

---

이 저장소는 **게임과 미니 프로젝트**를 위한 공간입니다: 재미로 만드는 실험, 프로토타입, 작은 게임들.

각 게임은 자체 README, 소스 코드, 빌드 구성과 함께 자신만의 폴더에서 관리됩니다.

## 🚀 CI

[Calculator](https://github.com/Marc-NUNES-FR/Calculator)에서 가져온 전체 9개 워크플로:

- `build-apk.yml` — 모든 push/PR마다 debug + release APK 빌드 (artifact `games-*-apk`)
- `release-apk.yml` — `v*` 태그에서 릴리스 (APK + `Games-<tag>` 아카이브)
- `backup-apk.yml` — 매일 밤 debug APK를 `backup` 브랜치에 백업
- `night-maintenance.yml` — 야간 작업 오케스트레이션 (2:00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — 활성화 전에 `crowdin.yml`과 secret `CROWDIN_PERSONAL_TOKEN` 필요

모든 워크플로를 초록색으로 유지하려면: 루트에 Android Gradle 프로젝트(build/release/backup 워크플로)와 `crowdin.yml` + secret `CROWDIN_PERSONAL_TOKEN`(Crowdin 워크플로)이 필요합니다.

## 📄 라이선스

GPL-3.0 — [LICENSE](LICENSE) 참고.
