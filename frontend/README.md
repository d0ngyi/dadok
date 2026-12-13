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
├── index.css           # 미니멀 테마 (색은 :root 변수에서 변경)
├── components/
│   ├── Header.jsx      # 로고, 카카오 로그인/로그아웃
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
│   ├── PublicNoteCard.jsx # 공개 독서노트 한 장 (완독/인용구/일반 카드)
│   ├── LikeButton.jsx  # 공감(❤️) 버튼
│   └── LoginRequired.jsx
└── pages/
    ├── SearchPage.jsx      # /           책 검색
    ├── NotesPage.jsx       # /notes      내 책장: 책 추가 + 책장 (책을 누르면 기록 화면)
    ├── NoteBookPage.jsx    # /notes/book 한 책의 기록 모아 보기
    ├── StatsPage.jsx       # /stats      독서 통계 (연간 목표, 연속 기록, 월별 그래프)
    ├── FeedPage.jsx        # /feed       둘러보기 (공개 독서노트)
    ├── NicknamePage.jsx    # /welcome    닉네임 정하기 (처음 로그인하면 자동 이동)
    └── BookDetailPage.jsx  # /books/:isbn 책 상세 + 리뷰 작성·수정·삭제
```

## 사용하는 API
| 기능 | 요청 |
|---|---|
| 책 검색 | GET /api/books/search?query= |
| 책 한 권 정보 (새로고침·링크로 들어왔을 때) | GET /api/books/{isbn} |
| 내 정보 | GET /api/users/me (로그인 안 했으면 401) |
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
| 둘러보기 피드 (페이지 단위) | GET /api/feed?sort=latest·finished·popular&isbn=&page=0&size=12 → { items, page, hasNext } |
| 둘러보기 하이라이트 | GET /api/feed/highlights |
| 공감 / 취소 | POST·DELETE /api/feed/{noteId}/like |
| 닉네임 변경 / 중복 확인 | PATCH /api/users/me/nickname, GET /api/users/nickname/check |
| 내 책장 | GET·POST /api/shelf, DELETE /api/shelf/{id} |
| 문장 수집 | GET /api/quotes (?isbn=), POST /api/quotes, DELETE /api/quotes/{id} |
| 표지 이미지 프록시 (공유 카드용) | GET /api/images?url= |
| 로그아웃 | POST /api/auth/logout |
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
- Pretendard (글꼴)
