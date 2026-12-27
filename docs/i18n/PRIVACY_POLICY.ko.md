# MediTally 개인정보 처리방침

**개발자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**온라인 정책:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. 로컬 우선 의료 및 치과 청구 개인정보 보호
MediTally는 세부 청구서 산술 검증, 중복 CPT/CDT 감지, NCCI 스타일 부당 분할 검사, 온디바이스 OCR 추출을 안드로이드 기기에서 완전히 오프라인으로 수행합니다. 청구서, 세부 항목, 스캔된 포털 PDF는 기본적으로 로컬 Room 저장소에 유지됩니다.

## 2. 선택적 클라우드 동기화, 결제 및 Firebase AI Logic (Pro)
- **강제 로그인 없음:** 병원 청구서나 EOB를 감사하기 위해 계정이 전혀 필요 없습니다.
- **Google Play Billing:** 구독 및 평생 구매는 Google Play Billing 라이브러리를 통해 직접 처리되며, MediTally는 결제 카드 세부 정보를 수집하지 않고 로컬 라이선스 상태만 저장합니다.
- **선택적 Google 로그인:** 패밀리 클라우드 금고 동기화에 동의한 경우, 인증은 비공개 테넌트(`meditally-dfpmb`)로 범위가 지정된 Google Credential Manager를 사용하며 사용자가 소유한 Firestore 경로(`/users/{uid}/...`)에 청구 기록만 동기화합니다.
- **선택적 Gemini 2.5 Flash 분석:** Pro 모드에서 '청구서 분석'을 명시적으로 탭하면 선택한 청구 텍스트 또는 청구서 이미지 데이터가 Firebase AI Logic(`gemini-2.5-flash`)을 통해 전송되어 구조화된 CPT 요약 및 이의신청서 초안을 반환합니다.

## 3. 제3자 광고 추적기 없음
MediTally에는 광고 SDK나 제3자 행동 분석 도구가 전혀 포함되어 있지 않으며 개인 건강 또는 청구 정보를 판매하거나 공유하지 않습니다.

## 4. 데이터 내보내기 및 삭제
언제든지 데이터를 CSV, JSON, PDF로 내보내거나, 이의신청 보관함에서 청구를 영구적으로 삭제하거나, 이의신청 보관함 내('클라우드 데이터 삭제')에서 클라우드 금고 계정 및 Firestore 레코드를 삭제할 수 있습니다. 또한 `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 레코드 삭제를 요청할 수 있습니다.
