# DC2Discord

디시인사이드(`dcinside.com`) 링크를 안드로이드 공유(`ACTION_SEND`) 메뉴에서 받아 Discord 임베드 프리뷰용 프록시 링크(`fixdcinside` / `fxdcinside`)로 빠르게 변환해 전달하는 경량 안드로이드 유틸리티입니다.

## 주요 기능

- **공유 기반 링크 변환 (`ShareToDiscordActivity`)**: 디시인사이드 게시글/갤러리 링크를 공유할 때 프록시 도메인으로 즉시 치환하여 Discord 등으로 전달합니다.
- **이중 계층 설정 관리 (`ConfigManager`)**: 원격 설정(`config.json`)을 백그라운드에서 동기화하고, 오프라인 또는 초기 실행 시에는 앱 내 `assets/config.json` 폴백 값을 사용해 지연 없이 동작합니다.

## 프록시 서버 출처 및 연결

- 본 프로젝트는 프록시 도메인 변환을 활용하며, 원본 `fixdcinside` 서버 프로젝트는 **[effx13/fixdcinside](https://github.com/effx13/fixdcinside)** (제작자: **effx13**)에서 관리됩니다.
- 프록시 도메인 사양이나 서버 동작에 대한 자세한 내용은 [effx13/fixdcinside](https://github.com/effx13/fixdcinside) 저장소를 참고하세요.

## 빌드 및 배포 참고

- 앱 배포용 `.apk` / `.aab` 파일과 로컬 환경 설정(`local.properties` 등)은 `.gitignore`로 제외하고 소스 코드 위주로 관리합니다.
- 프록시 도메인 목록 변경 시 `config.json` 설정을 통해 유연하게 대응할 수 있습니다.
