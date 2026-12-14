# 다독다독 프론트엔드 (React + Vite)

## 실행 방법
1. Node.js (LTS) 설치: https://nodejs.org
2. 백엔드(Spring Boot)를 먼저 실행 → http://localhost:8080
3. 이 폴더에서
   ```bash
   npm install   # 처음 한 번만
   npm run dev
   ```
4. 브라우저에서 http://localhost:5173 접속

## 구조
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

## 사용하는 API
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

### 책 상태 하나로 관리
읽고 싶은 책, 읽는 중, 완독은 이제 `shelf_book` 한 테이블의 `status`(WISH → READING → FINISHED)로 관리해요.
`/api/wishlist`, `/api/shelf`, `/api/notes/finished`는 주소는 그대로이고, 같은 책을 상태만 바꿔서 보여줘요.
서버를 처음 켜면 예전 `finished_book`, `wish_book` 데이터가 자동으로 옮겨지고, 원본은 `finished_book_backup`, `wish_book_backup`에 남아요.
| 카카오 로그인 | http://localhost:8080/oauth2/authorization/kakao 로 이동 |

`/api` 요청은 `vite.config.js`의 proxy 설정으로 8080 서버에 전달됩니다.

### CSRF 보호
서버가 `XSRF-TOKEN` 쿠키를 내려 주고, GET 이 아닌 요청(POST·PUT·PATCH·DELETE)에는 그 값을
`X-XSRF-TOKEN` 헤더로 같이 보내야 합니다. `src/api.js` 의 `request()` 가 자동으로 붙여 줍니다.
Postman 으로 테스트할 때는 먼저 GET 요청을 한 번 보내 쿠키를 받은 뒤, 같은 값을 헤더에 넣으세요.

### 에러 응답 모양
모든 에러는 `{ "status": 400, "message": "한 줄 리뷰를 적어 주세요.", "timestamp": "..." }` 형태로 옵니다.
화면은 `message` 를 그대로 보여 줍니다.

## 오픈소스
- React, React Router, Vite
- lucide-react (아이콘)
- Pretendard (글꼴, npm 패키지로 프로젝트 안에 포함)
- motion (페이지 전환, 탭 배경이 미끄러지는 애니메이션, 카드 등장)
- cmdk (⌘K 빠른 메뉴)

## 화면 규칙
- 색은 `styles/base.css` 맨 위 변수만 쓴다. 새 색이 필요하면 밝은 값과 어두운 값을 둘 다 변수로 추가한다.
- 글씨는 12px(0.75rem)보다 작게 쓰지 않는다.
- `outline: none`을 쓰면 꼭 대신 보이는 포커스 표시를 만든다 (Tab 키로 이동하는 사람을 위해).
- 페이지는 `App.jsx`에서 `lazy()`로 불러온다. 새 페이지도 같은 방식으로 추가한다.

## 메일 (비밀번호 찾기 · 이메일 인증)
- 메일 서버 설정(`spring.mail.*`)이 없으면 **개발 모드**: 메일 대신 백엔드 로그에 `[메일 - 개발 모드] … 링크: http://localhost:5173/…` 가 찍혀요. 그 링크를 브라우저에 붙여 넣으면 돼요.
- 링크에 든 토큰은 DB에 SHA-256 값만 저장하고, 한 번 쓰면 끝이에요. 새로 받으면 예전 링크는 바로 막혀요.
- 실제로 메일을 보내려면 배포 문서의 Gmail 앱 비밀번호 설정을 따라 주세요.
