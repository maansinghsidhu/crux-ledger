# 개인정보 처리방침 — CruxLedger

**발효일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**연락처:** maanindersinghsidhu@gmail.com  
**주소:** 89 Queens Head Road, Birmingham, UK  
**표준 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. 오프라인 우선 로컬 스토리지
CruxLedger는 Android Room 및 DataStore를 사용하여 등반 틱, 행보드 프로토콜, 설정, 무브 사진 주석을 기기에 로컬로 저장합니다. 계정이 필요하지 않으며, 타사 광고 SDK나 행동 트래커가 포함되어 있지 않습니다.

## 2. 권한 불필요 포토 피커
무브 사진 캔버스에 선택된 암벽 사진은 광범위한 기기 저장소 권한을 요청하지 않고 Android의 시스템 포토 피커 (`PickVisualMedia`)를 사용합니다. Pro AI 홀드 &amp; 무브 분석을 명시적으로 실행하지 않는 한 사진은 외부로 전송되지 않습니다.

## 3. 선택적 Pro 클라우드 동기화 &amp; AI 코치
- **Google 로그인 &amp; Cloud Firestore 동기화 (선택 사항):** Google Credential Manager를 통해 로그인하는 경우, 등반 틱 및 무브 마크업 메타데이터는 Cloud Firestore (`fleet-03-maani` / `crux-ledger`)의 테넌트 격리된 사용자 레코드 (`/users/{uid}/...`) 아래에 저장됩니다. 언제든지 로그아웃할 수 있습니다.
- **AI 홀드 &amp; 핵심 무브 코치 (Pro):** **무브 분석**을 탭하면 홀드 유형 분석 및 무브 코칭을 반환하기 위한 목적으로만 활성 사진과 홀드 좌표가 Firebase AI Logic (`gemini-2.5-flash`)으로 전송됩니다.

## 4. 구독 및 결제
인앱 구독 및 평생 이용권은 Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`)을 통해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.