# Share2Discord

<div align="center">
<img src="Image/Share2Discord.png" alt="Logo" /><p></p>
</div>

디시인사이드(`dcinside.com`) 및 X / Twitter(`x.com`, `twitter.com`) 링크를 안드로이드 공유(`ACTION_SEND`) 메뉴에서 받아 Discord 임베드 프리뷰용 프록시 링크(`fixdcinside`, `fxdcinside`, `vxtwitter`, `fxtwitter` 등)로 빠르게 변환해 전달하는 경량 안드로이드 유틸리티입니다.

## 주요 기능

- **공유 기반 링크 변환 (`ShareToDiscordActivity`)**: 디시인사이드 게시글/갤러리 및 X(Twitter) 게시물 링크를 공유할 때 프록시 도메인으로 즉시 치환하여 Discord로 전달합니다.
- **불필요한 추적 쿼리 및 부가 경로 정리**: `?s=`, `?a=` 등의 쿼리 스트링과 프래그먼트(`#`), X(Twitter)의 `/video/1` 같은 부가 세그먼트를 제거해 깔끔한 링크로 변환하며, 미등록 도메인이나 변환 실패 시에도 쿼리 제거 기능을 유지합니다.
- **이중 계층 설정 관리 (`ConfigManager`)**: 원격 설정(`config.json`)을 백그라운드에서 동기화하고, 오프라인 또는 초기 실행 시에는 앱 내 `assets/config.json` 폴백 값을 사용해 지연 없이 동작합니다.

## 기본 지원 도메인 (`config.json`)

| 원본 도메인 | 변환 프록시 도메인 |
|---|---|
| `m.dcinside.com` | `m.fixdcinside.com` / `m.fxdcinside.com` |
| `gall.dcinside.com` | `gall.fixdcinside.com` / `gall.fxdcinside.com` |
| `x.com` / `twitter.com` | `vxtwitter.com` / `fxtwitter.com` |

## 프록시 서버 출처 및 연결

- `fixdcinside` 프록시 도메인은 **[effx13/fixdcinside](https://github.com/effx13/fixdcinside)** 프로젝트를 참고합니다.
- `fxdcinside` 프록시 도메인은 **[KOZ39/fxdcinside.com](https://github.com/KOZ39/fxdcinside.com)** 프로젝트를 참고합니다.
- `vxtwitter` 프록시 도메인은 **[dylanpdx/BetterTwitFix](https://github.com/dylanpdx/BetterTwitFix)** 프로젝트를 참고합니다.
- `fxtwitter` 프록시 도메인은 **[FxEmbed/FxEmbed](https://github.com/FxEmbed/FxEmbed)** 프로젝트를 참고합니다.

## 빌드 및 배포 참고

- 앱 배포용 `.apk` / `.aab` 파일과 로컬 환경 설정(`local.properties` 등)은 `.gitignore`로 제외하고 소스 코드 위주로 관리합니다.
- 지원 도메인이나 프록시 서버 목록 변경 시 앱 재빌드 없이 루트 `config.json` 수정만으로 반영할 수 있습니다.
