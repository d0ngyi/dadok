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
│   ├── BookSearchInput.jsx # 카카오 검색 자동완성 입력창
│   ├── NoteForm.jsx    # 독서노트 쓰기 폼
│   ├── NoteCard.jsx    # 독서노트 한 장
│   └── LoginRequired.jsx
└── pages/
    ├── SearchPage.jsx      # /           책 검색
    ├── NotesPage.jsx       # /notes      내 독서노트: 쓰기 + 내 책장
    ├── NoteBookPage.jsx    # /notes/book 한 책의 기록 모아 보기
    └── BookDetailPage.jsx  # /books/:isbn 책 상세 + 리뷰 작성
```

## 사용하는 API
| 기능 | 요청 |
|---|---|
| 책 검색 | GET /api/books/search?query= |
| 내 정보 | GET /api/users/me (로그인 안 했으면 401) |
| 리뷰 작성 | POST /api/reviews |
| 독서노트 목록 | GET /api/notes |
| 독서노트 쓰기 | POST /api/notes |
| 독서노트 삭제 | DELETE /api/notes/{id} |
| 완독 목록 | GET /api/notes/finished |
| 완독 처리 | POST /api/notes/finished |
| 완독 취소 | DELETE /api/notes/finished/{id} |
| 로그아웃 | POST /api/auth/logout |
| 카카오 로그인 | http://localhost:8080/oauth2/authorization/kakao 로 이동 |

`/api` 요청은 `vite.config.js`의 proxy 설정으로 8080 서버에 전달됩니다.

## 오픈소스
- React, React Router, Vite
- lucide-react (아이콘)
- Pretendard (글꼴)
