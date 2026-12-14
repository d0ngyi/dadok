# 다독다독 📚

> 책을 읽고, 기록하고, 나누는 곳

읽은 책을 검색해 한 줄 평과 별점을 남기고, 날마다 독서노트를 쓰고, 다른 독자들의 기록을 둘러보며 공감·댓글·팔로우로 이어지는 독서 커뮤니티예요.

## 화면

> 아래 사진의 책 표지는 예시용 그림이에요. 실제 사이트에서는 카카오 책 표지가 나와요.

![메인 화면](docs/images/home.png)

| 둘러보기 피드 | 기록과 댓글 |
|---|---|
| ![둘러보기](docs/images/feed.png) | ![댓글](docs/images/comments.png) |
| **내 책장** | **책 상세 · 리뷰** |
| ![책장](docs/images/shelf.png) | ![책 상세](docs/images/book.png) |
| **문장 수집** | **독서 통계** |
| ![문장](docs/images/quotes.png) | ![통계](docs/images/stats.png) |
| **독자 프로필** | **어두운 테마** |
| ![프로필](docs/images/profile.png) | ![어두운 테마](docs/images/home-dark.png) |

<p align="center">
  <img src="docs/images/mobile-feed.png" width="260" alt="휴대폰 둘러보기">
  &nbsp;&nbsp;
  <img src="docs/images/mobile-stats.png" width="260" alt="휴대폰 통계">
</p>
<p align="center">휴대폰 화면</p>

## 주요 기능

| 영역 | 기능 |
|---|---|
| 책 | 카카오 책 검색, 책 상세, 리뷰(한 줄 평·별점·스포일러 가리기) |
| 내 책장 | 읽고 싶은 책 → 읽는 중 → 완독, 책별 기록 모아 보기 |
| 독서노트 | 날짜·페이지·기록 쓰기, 공개/비공개, 완독 표시 |
| 문장 수집 | 마음에 든 문장 모으기, 검색, 공유 카드(이미지 저장) |
| 통계 | 연간 목표, 월별 그래프, 연속 기록, 독서 잔디 |
| 커뮤니티 | 둘러보기 피드(최신·완독·인기·팔로잉), 공감, 댓글, 팔로우, 알림, 독자 프로필, 신고(3명이면 자동 숨김) |
| 계정 | 이메일 가입(약관 동의·비밀번호 강도), 이메일 인증, 비밀번호 찾기, 카카오 로그인, 닉네임, 탈퇴 |
| 화면 | 밝은/어두운 테마, ⌘K 빠른 메뉴, 휴대폰 탭바, 27인치 넓은 화면 대응 |

## 기술 스택

- **백엔드**: Java 21, Spring Boot 4, Spring Security (세션 + CSRF 쿠키, OAuth2 카카오 로그인), Spring Data JPA, PostgreSQL, Gradle
- **프론트엔드**: React 19, Vite, React Router, motion, cmdk, lucide-react, Pretendard
- **외부 서비스**: 카카오 책 검색 API, 카카오 로그인, 메일(Brevo 웹 API 또는 Gmail SMTP)
- **배포**: Docker (프론트 + 백엔드를 jar 하나로), Railway

```
브라우저 ──► Spring Boot (8080)
              ├── /            React 화면 (배포 시 static 으로 같이 서빙)
              ├── /api/...     REST API ──► PostgreSQL
              └── /oauth2/...  카카오 로그인
                    └─► 카카오 책 검색 API · 메일(Brevo)
```
개발할 때는 React 를 Vite(5173)로 따로 띄우고, `/api` 요청만 8080 으로 넘겨요 (`frontend/vite.config.js`).

## 폴더 구조

```
dadok/
├── backend/                 # Spring Boot
│   └── src/main/java/com/dadok/
│       ├── auth/            # 이메일 가입·로그인, 이메일 인증, 비밀번호 찾기, 탈퇴, 메일 보내기
│       ├── security/        # 카카오 로그인 사용자 처리
│       ├── community/       # 댓글, 팔로우, 알림, 프로필, 독자 추천
│       ├── report/          # 신고
│       ├── controller/      # 책, 리뷰, 독서노트, 책장, 문장, 통계, 피드, 표지 이미지 프록시
│       ├── service/         # 위 기능들의 비즈니스 로직
│       ├── repository/      # JPA 리포지토리
│       ├── entity/          # DB 테이블
│       ├── dto/             # 요청·응답 모양
│       ├── client/          # 카카오 책 검색 API
│       ├── config/          # 보안, 화면 서빙(SpaConfig), 예전 데이터 옮기기
│       ├── seed/            # 체험(예시) 데이터 넣기, 예시 데이터 줄 서기
│       └── exception/       # 에러를 같은 JSON 모양으로
├── frontend/                # React + Vite (아래 자세히)
├── Dockerfile               # 배포용 (프론트 빌드 → jar 에 넣기 → 실행)
├── DEPLOY.md                # 배포 안내서 (Railway, 환경 변수, 카카오 콘솔, 메일)
└── README.md
```

<details>
<summary>frontend/src 자세히</summary>

```
src/
├── main.jsx            # 앱 시작점 (라우터 연결)
├── App.jsx             # 페이지 라우팅 + 로그인 상태(Context)
├── api.js              # 백엔드 API 호출 모음
├── notes.js            # 독서노트 도우미 (책별 묶기 등)
├── hooks.js            # useMyNotes: 노트 불러오기/추가/삭제
├── theme.js            # 밝은/어두운 화면 전환 (기기 설정 따라가기 + 직접 고르면 기억)
├── index.css           # 아래 styles/ 파일들을 순서대로 불러온다
├── styles/
│   ├── base.css        # 색 변수(밝은/어두운), 헤더, 버튼, 포커스, 탭바, ⌘K 메뉴, 토스트
│   ├── books.css       # 메인 검색, 책 카드·표지, 책 상세, 리뷰, 리뷰 슬라이드
│   ├── notes.css       # 독서노트, 책장, 책별 기록, 자동완성
│   ├── stats.css       # 독서 통계
│   ├── feed.css        # 둘러보기
│   ├── quotes.css      # 문장 수집
│   ├── account.css     # 로그인·회원가입(약관 동의, 비밀번호 강도), 비밀번호 찾기, 이메일 인증, 개인정보처리방침, 닉네임, 설정, 신고
│   └── community.css   # 댓글 창, 알림, 팔로우, 프로필, 독서 잔디
├── components/
│   ├── Header.jsx      # 로고, 빠른 검색, 다크 모드, 메뉴 (휴대폰에서는 줄어든다)
│   ├── TabBar.jsx      # 휴대폰 아래쪽 탭바
│   ├── CommandMenu.jsx # ⌘K / Ctrl+K 빠른 메뉴 (책 검색, 페이지 이동, 다크 모드)
│   ├── BookCard.jsx    # 검색 결과의 책 한 권
│   ├── BookCover.jsx   # 책 표지 (없으면 회색 대체 표지)
│   ├── StarRating.jsx  # 반 개 단위 별점 (1~10 저장)
│   ├── ReviewForm.jsx  # 리뷰 작성 폼
│   ├── ReviewCard.jsx  # 작성된 리뷰 (스포일러 가리기)
│   ├── BookSearchInput.jsx # 카카오 검색 자동완성 입력창 (↑↓ Enter 지원)
│   ├── BookOptions.jsx # 자동완성 후보 목록 (메인 검색과 같이 사용)
│   ├── NoteForm.jsx    # 독서노트 쓰기 폼
│   ├── NoteCard.jsx    # 독서노트 한 장
│   ├── MonthlyChart.jsx # 월별 막대 그래프 (표로 보기 지원)
│   ├── ShareCardModal.jsx # 공유 카드 미리보기/저장 (그리기는 src/shareCard.js)
│   ├── PublicNoteCard.jsx # 공개 독서노트 한 장 (닉네임 → 프로필, 날짜 → 기록 하나 보기, 댓글 버튼)
│   ├── LikeButton.jsx  # 공감(❤️) 버튼
│   ├── NoteSheet.jsx   # 기록 + 댓글을 옆(휴대폰은 아래)에서 밀려 나오는 창으로
│   ├── NoteDetail.jsx  # 기록 하나를 크게 (댓글 창, /n/:id 에서 같이 사용)
│   ├── CommentThread.jsx # 댓글 목록 + 입력창 (Enter 보내기, Shift+Enter 줄바꿈)
│   ├── FollowButton.jsx # 팔로우 / 팔로잉 버튼
│   ├── NotificationBell.jsx # 헤더의 알림 종 (공감·댓글·새 팔로워, 1분마다 확인)
│   ├── ReadingHeatmap.jsx # 독서 잔디 (최근 26주, 날마다 기록 수를 초록 진하기로)
│   ├── HomeSections.jsx # 메인 아래 섹션 (읽고 있는 책, 오늘의 한 페이지, 공감 많은 기록, 소개)
│   ├── PasswordStrength.jsx # 비밀번호 강도 막대 (4칸)
│   ├── VerifyBanner.jsx # 이메일 인증 전이면 헤더 아래에 안내 띠 (다시 보내기 / 닫기)
│   └── LoginRequired.jsx
└── pages/
    ├── SearchPage.jsx      # /           책 검색
    ├── NotesPage.jsx       # /notes      내 책장: 책 추가 + 책장 (책을 누르면 기록 화면)
    ├── NoteBookPage.jsx    # /notes/book 한 책의 기록 모아 보기
    ├── StatsPage.jsx       # /stats      독서 통계 (연간 목표, 연속 기록, 월별 그래프)
    ├── FeedPage.jsx        # /feed       둘러보기 (공개 독서노트)
    ├── ProfilePage.jsx     # /users/:id  독자 프로필 (독서 잔디, 읽는 중·완독한 책, 공개 기록, 팔로우)
    ├── NotePage.jsx        # /n/:id      공개 기록 하나 + 댓글 (알림·공유 링크)
    ├── NicknamePage.jsx    # /welcome    닉네임 정하기 (처음 로그인하면 자동 이동)
    ├── ForgotPasswordPage.jsx # /forgot-password 비밀번호 찾기 (재설정 메일 받기)
    ├── ResetPasswordPage.jsx  # /reset-password?token= 새 비밀번호 정하기 (30분, 한 번만)
    ├── VerifyEmailPage.jsx    # /verify-email?token=  이메일 인증 (24시간)
    ├── PrivacyPage.jsx        # /privacy    개인정보처리방침 (연락처 CONTACT_EMAIL 은 직접 채워 주세요)
    └── BookDetailPage.jsx  # /books/:isbn 책 상세 + 리뷰 작성·수정·삭제
```

</details>

## 내 컴퓨터에서 실행하기

### 준비물
- Java 21, Node.js (LTS), PostgreSQL
- [카카오 개발자](https://developers.kakao.com) 앱의 REST API 키 (책 검색 + 카카오 로그인)

### 1. DB 만들기
```bash
createdb dadok   # 또는 psql 에서 CREATE DATABASE dadok;
```

### 2. 비밀 설정 파일 만들기
`backend/src/main/resources/application-local.properties` 를 만들고 아래 항목을 채워요.
이 파일은 `.gitignore` 에 들어 있어서 GitHub 에 올라가지 않아요. **키와 비밀번호는 절대 코드나 채팅에 붙여 넣지 마세요.**

```properties
spring.datasource.username=내DB사용자
spring.datasource.password=내DB비밀번호
kakao.api-key=카카오REST API키
kakao.client-secret=카카오ClientSecret(쓰는 경우)

# (선택) 진짜 메일 보내기 - Gmail 앱 비밀번호
# spring.mail.host=smtp.gmail.com
# spring.mail.port=587
# spring.mail.username=보내는Gmail
# spring.mail.password=앱비밀번호16자리
# spring.mail.properties.mail.smtp.auth=true
# spring.mail.properties.mail.smtp.starttls.enable=true
```

### 3. 백엔드 실행 (8080)
```bash
cd backend
./gradlew bootRun
# 체험 데이터까지 넣으려면
./gradlew bootRun --args='--dadok.demo.enabled=true'
```
> `Port 8080 was already in use` 가 나오면 `lsof -i :8080` 으로 PID 를 찾아 `kill PID` 한 뒤 다시 실행해요.

### 4. 프론트엔드 실행 (5173)
```bash
cd frontend
npm install   # 처음 한 번만
npm run dev
```
브라우저에서 http://localhost:5173 으로 들어가요.

### 5. 테스트
```bash
cd backend && ./gradlew test
cd frontend && npm run build
```

## 체험(예시) 데이터

`dadok.demo.enabled=true` (배포에서는 환경 변수 `DADOK_DEMO_ENABLED=true`) 로 켜면 아래가 들어가요.

- 체험 계정 `demo@dadok.com` / `demo1234` (배포했다면 로그인해서 비밀번호를 바꿔 두세요)
- 예시 독자 12명, 책 48권 — 독자 기록은 책이 겹치지 않게 한 권에 하나씩
- 공개 기록·리뷰·댓글·공감·팔로우

진짜 사용자가 공개 기록이나 리뷰를 하나 쓸 때마다 가장 오래된 예시 글이 하나씩 숨겨져요 (`seed/DemoRetirement`).
끄려면 `dadok.demo.retire=false`. 자세한 내용은 [DEPLOY.md](DEPLOY.md#예시-데이터-줄-서기).

## 메일 (이메일 인증 · 비밀번호 찾기)

설정에 따라 이 순서로 골라요 (`auth/AccountMailer`).
1. `brevo.api-key` (환경 변수 `BREVO_API_KEY`) 가 있으면 **Brevo 웹 API** — Railway 처럼 SMTP 를 막는 곳에서도 동작
2. `spring.mail.host` 가 있으면 **SMTP** (Gmail 앱 비밀번호)
3. 둘 다 없으면 **개발 모드** — 메일 대신 서버 로그에 `[메일 - 개발 모드] … 링크: …` 가 찍혀요. 그 링크를 브라우저에 붙여 넣으면 돼요.

링크의 토큰은 DB 에 SHA-256 값만 저장하고, 한 번 쓰면 끝이에요. 인증 링크는 24시간, 재설정 링크는 30분 동안 쓸 수 있어요.

## 배포

[DEPLOY.md](DEPLOY.md) 를 순서대로 따라 하면 돼요. 요약하면:
1. GitHub 에 push → Railway 에서 저장소 연결 (루트의 `Dockerfile` 로 자동 빌드)
2. PostgreSQL 추가, 도메인 만들기
3. 환경 변수 입력 (`SPRING_DATASOURCE_*`, `KAKAO_API_KEY`, `APP_PUBLIC_URL`, `BREVO_API_KEY`, `APP_MAIL_FROM`)
4. 카카오 콘솔에 배포 주소와 Redirect URI 등록

배포용 설정은 `backend/src/main/resources/application-prod.properties` 에 있어요 (https 쿠키, 프록시 헤더, 포트).

## API
| 기능 | 요청 |
|---|---|
| 책 검색 | GET /api/books/search?query= |
| 책 한 권 정보 (새로고침·링크로 들어왔을 때) | GET /api/books/{isbn} |
| 내 정보 | GET /api/users/me → { id, nickname, nicknameSet, email, loginType: email·kakao, emailVerified } (로그인 안 했으면 401) |
| 리뷰 작성 (책당 1개) | POST /api/reviews |
| 리뷰 수정 / 삭제 | PUT·DELETE /api/reviews/{id} |
| 독서노트 목록 | GET /api/notes |
| 독서노트 쓰기 | POST /api/notes |
| 독서노트 수정 | PUT /api/notes/{id} |
| 독서노트 삭제 | DELETE /api/notes/{id} |
| 완독 목록 | GET /api/notes/finished |
| 완독 처리 | POST /api/notes/finished |
| 완독 취소 | DELETE /api/notes/finished/{id} |
| 독서 통계 | GET /api/stats?year= |
| 연간 목표 설정 | PUT /api/stats/goal |
| 읽고 싶은 책 | GET·POST /api/wishlist, DELETE /api/wishlist/{id} |
| 책별 리뷰 + 평균 별점 | GET /api/reviews?isbn= |
| 노트 공개 설정 | PATCH /api/notes/{id}/visibility |
| 둘러보기 피드 (페이지 단위) | GET /api/feed?sort=latest·finished·popular·following&isbn=&writerId=&page=0&size=12 → { items, page, hasNext } (following 은 로그인 필요) |
| 공개 기록 하나 | GET /api/feed/{noteId} (비공개·숨김이면 404) |
| 댓글 보기 / 쓰기 (500자까지) | GET·POST /api/feed/{noteId}/comments { content } |
| 댓글 지우기 (쓴 사람 또는 노트 주인) | DELETE /api/feed/comments/{commentId} → 204 |
| 독자 프로필 | GET /api/users/{id}/profile → { nickname, followerCount, followingCount, reading, finished, activity, ... } |
| 팔로우 / 취소 | POST·DELETE /api/users/{id}/follow → { followerCount } |
| 함께 읽는 독자 추천 | GET /api/users/suggested?limit=5 |
| 알림 (공감·댓글·팔로우 30개) | GET /api/users/me/notifications → { unreadCount, items } |
| 알림 모두 읽음 | POST /api/users/me/notifications/read → 204 |
| 둘러보기 하이라이트 | GET /api/feed/highlights |
| 공감 / 취소 | POST·DELETE /api/feed/{noteId}/like |
| 닉네임 변경 / 중복 확인 | PATCH /api/users/me/nickname, GET /api/users/nickname/check |
| 내 책장 | GET·POST /api/shelf, DELETE /api/shelf/{id} |
| 문장 수집 | GET /api/quotes (?isbn=), POST /api/quotes, DELETE /api/quotes/{id} |
| 표지 이미지 프록시 (공유 카드용) | GET /api/images?url= |
| 이메일 회원가입 (가입 후 바로 로그인 + 인증 메일) | POST /api/auth/signup { email, password, nickname, agreePrivacy, agreeAge } (두 동의가 모두 true 여야 함) |
| 이메일 인증 | POST /api/auth/verify-email { token } → 내 정보 |
| 인증 메일 다시 보내기 (1분에 한 번) | POST /api/users/me/verify-email/resend → 204 (너무 빠르면 429) |
| 비밀번호 찾기 메일 | POST /api/auth/password-reset/request { email } → 202 (가입 안 된 이메일이어도 같은 응답) |
| 새 비밀번호 정하기 | POST /api/auth/password-reset/confirm { token, newPassword } → 204 |
| 이메일 로그인 (5번 틀리면 10분 잠금 → 429) | POST /api/auth/login { email, password } |
| 로그아웃 | POST /api/auth/logout |
| 비밀번호 바꾸기 (이메일 회원만) | PATCH /api/users/me/password { currentPassword, newPassword } → 204 |
| 회원 탈퇴 (모든 기록 삭제) | DELETE /api/users/me { password } → 204 (카카오 회원은 password 생략) |
| 공개 글 신고 (3명이 신고하면 자동 숨김) | POST /api/reports { targetType: NOTE·REVIEW, targetId, reason: SPAM·ABUSE·SPOILER·OTHER } → 201 |
| 카카오 로그인 | `/oauth2/authorization/kakao` 로 이동 (개발 중에는 http://localhost:8080/oauth2/authorization/kakao) |

### 책 상태 하나로 관리
읽고 싶은 책, 읽는 중, 완독은 `shelf_book` 한 테이블의 `status`(WISH → READING → FINISHED)로 관리해요.
`/api/wishlist`, `/api/shelf`, `/api/notes/finished`는 같은 책을 상태만 바꿔서 보여줘요.
예전 `finished_book`, `wish_book` 데이터는 서버를 처음 켤 때 자동으로 옮겨지고, 원본은 `*_backup` 테이블에 남아요.

### CSRF 보호
서버가 `XSRF-TOKEN` 쿠키를 내려 주고, GET 이 아닌 요청(POST·PUT·PATCH·DELETE)에는 그 값을
`X-XSRF-TOKEN` 헤더로 같이 보내야 해요. `frontend/src/api.js` 의 `request()` 가 자동으로 붙여 줘요.
Postman 으로 테스트할 때는 먼저 GET 요청을 한 번 보내 쿠키를 받은 뒤, 같은 값을 헤더에 넣으세요.

### 에러 응답 모양
모든 에러는 `{ "status": 400, "message": "한 줄 리뷰를 적어 주세요.", "timestamp": "..." }` 모양으로 와요.
화면은 `message` 를 그대로 보여 줘요. 없는 주소는 404, 로그인이 필요하면 401 이에요.

## 화면 규칙
- 색은 `styles/base.css` 맨 위 변수만 쓴다. 새 색이 필요하면 밝은 값과 어두운 값을 둘 다 변수로 추가한다.
- 글씨는 12px(0.75rem)보다 작게 쓰지 않는다.
- `outline: none`을 쓰면 꼭 대신 보이는 포커스 표시를 만든다 (Tab 키로 이동하는 사람을 위해).
- 페이지는 `App.jsx`에서 `lazy()`로 불러온다. 새 페이지도 같은 방식으로 추가한다.

## 메일 (비밀번호 찾기 · 이메일 인증)
- 메일 서버 설정(`spring.mail.*`)이 없으면 **개발 모드**: 메일 대신 백엔드 로그에 `[메일 - 개발 모드] … 링크: http://localhost:5173/…` 가 찍혀요. 그 링크를 브라우저에 붙여 넣으면 돼요.
- 링크에 든 토큰은 DB에 SHA-256 값만 저장하고, 한 번 쓰면 끝이에요. 새로 받으면 예전 링크는 바로 막혀요.
- 실제로 메일을 보내려면 배포 문서의 Gmail 앱 비밀번호 설정을 따라 주세요.

## 오픈소스
- Spring Boot, Spring Security, Hibernate, PostgreSQL JDBC
- React, React Router, Vite
- lucide-react (아이콘), Pretendard (글꼴), motion (애니메이션), cmdk (⌘K 빠른 메뉴)
- 책 정보: [카카오 책 검색 API](https://developers.kakao.com/docs/latest/ko/daum-search/dev-guide#search-book)
