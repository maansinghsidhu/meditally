# MediTally — 의료비 및 EOB 감사 앱 (`com.northfield.meditally`)

**MediTally**는 병원, 클리닉, 치과 청구서와 EOB(급여 설명서)를 대조하기 위해 **Northfield Software LTD**가 개발한 맞춤형 오프라인 우선 안드로이드 애플리케이션입니다.

## 핵심 기능
- **오프라인 EOB 산술 및 대조 엔진:** 정확한 정수 센트 계산 (`청구액 - 보험사 할인 - 보험 지급액 == 본인 부담액`)을 통해 인터넷 연결 없이 초과 청구를 즉시 찾아냅니다.
- **중복 CPT/CDT 및 NCCI 부당 분할 감지:** 동일 날짜의 정확한 중복 처치 코드, 단일 내원 수량 초과, NCCI 형식의 결합 쌍(`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274` 등) 및 네트워크 외 의료비 폭탄 방지법(No Surprises Act) 차액 청구 이상에 플래그를 지정합니다.
- **인터랙티브 Compose 캔버스 EOB 폭포수:** 열을 탭하고 스와이프하여 항목에 플래그를 지정하면 이의신청으로 절약된 금액이 라이브 애니메이션으로 표시됩니다.
- **오프라인 CPT/HCPCS/CDT 코드 교차검증 & NCCI 코드 결합성 검사기:** 30개 이상의 일반적인 병원, 응급실, 검사, 영상, 치과 코드를 쉬운 말로 검색하세요.
- **네이티브 안드로이드 슈퍼파워:** 공유 시트 / 열기 지원 PDF 및 이미지 리더(`PdfRenderer` + 온디바이스 ML Kit OCR), `이의제기됨으로 표시` 및 `7일 동안 스누즈` 액션이 포함된 리치 알림, Jetpack Glance 홈 화면 위젯.
- **MediTally Pro (Google Play Billing v8):** Firebase AI Logic을 통한 멀티모달 Gemini 2.5 Flash 청구서 및 EOB 추출, 브랜드화된 의료진 이의신청 PDF 패킷, 선택적 Google 로그인 및 테넌트 범위의 클라우드 Firestore 가족 금고 동기화 잠금 해제.

## 아키텍처 및 빌드
- **패키지 ID:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **기술 스택:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
