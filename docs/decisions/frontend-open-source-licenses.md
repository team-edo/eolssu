# 앱 안의 오픈소스 라이선스 고지(AboutLibraries 플러그인)

- 브랜치: `feat(fe)/마이페이지-오픈소스-라이선스-고지-화면-추가`
- 상태: **제안** — 2026-12-07 오은서 제안. `develop` MR 리뷰 전이다.
- 코드: `frontend/shared/src/commonMain/kotlin/com/ssafy/eolssu/feature/profile/OpenSourceLicenses*.kt`

## 선택

마이페이지 하단 '자료 및 데이터 출처' 아래에 '오픈소스 라이선스' 줄을 두고, 앱에 포함된 라이브러리와 라이선스 전문을 앱 안 화면으로 보여 준다.

| 구분 | 내용 |
| --- | --- |
| 목록 생성 | Gradle 플러그인 `com.mikepenz.aboutlibraries.plugin` 15.3.0의 `exportLibraryDefinitions`가 `shared/src/commonMain/composeResources/files/aboutlibraries.json`을 만든다 |
| 갱신 | 빌드 때 자동으로 만들지 않는다. 의존성을 바꾸면 `./gradlew :shared:exportLibraryDefinitions`를 다시 실행해 JSON을 함께 커밋한다 |
| 화면 | `OpenSourceLicensesRoute`가 `Res.readBytes`로 JSON을 읽고, `parseOpenSourceLibraries`가 kotlinx.serialization으로 필요한 칸만 읽는다. 자료 출처 화면과 같은 카드 모양을 쓴다 |
| 런타임 라이브러리 | 더하지 않는다. AboutLibraries의 화면 모듈(`aboutlibraries-compose-m3`) 대신 기존 카드 모양으로 직접 그린다 |

## 근거

- 출시 빌드에 들어가는 직접 라이브러리 25개 중 24개가 Apache 2.0이고, Apache 2.0 제4조는 바이너리로 배포할 때 라이선스 사본을 함께 제공하도록 요구한다. 현재 자료 출처 화면은 음원·글꼴·그림 출처만 다룬다.
- 플러그인은 간접 의존성까지 목록에 넣으므로 손으로 적는 목록보다 빠지는 항목이 적다.
- 플러그인은 빌드에만 쓰이고 앱에는 JSON 파일 하나만 들어간다. 네 타깃(Android·iOS·JS·Wasm) 지원 확인이 필요한 런타임 라이브러리를 늘리지 않는다.
- 대안: 직접 라이브러리 25개를 `DataSources`처럼 코드에 적기 — 새 라이브러리는 없지만 간접 의존성이 빠지고 손으로 관리해야 해서 기각.
- 대안: `aboutlibraries-compose-m3`의 `LibrariesContainer` — 코드는 짧지만 앱 디자인과 다른 화면이 되고 런타임 라이브러리가 늘어 기각.

## 영향과 남은 일

- 2026-12-07 생성 결과: 네 타깃의 간접 의존성을 포함해 라이브러리 217개. 테스트 전용(`kotlin-test`·`ktor-client-mock`)과 디버그 전용(`ui-tooling`)은 들어가지 않았다. 라이선스는 Apache 2.0·BSD 3-Clause·MIT(전문 포함)와 Google SDK 이용 조건 두 가지(주소만 포함)다.
- 확인 범위: `:shared:wasmJsBrowserTest`의 profile·diagnostics 테스트 58개 통과, 웹(Wasm) 개발 서버에서 마이페이지 하단 메뉴 → 목록 → Apache 2.0 전문 펼치기를 확인했다. Android·iOS 화면은 확인하지 않았다.
- 의존성 변경 MR에서 JSON 갱신을 잊지 않도록 CI 확인을 둘지 팀이 정한다.
