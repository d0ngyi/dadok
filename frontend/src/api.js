// 백엔드(Spring)와 통신하는 함수들을 한 곳에 모아 둔 파일
// /api 로 시작하는 요청은 vite.config.js 의 프록시 설정 덕분에 localhost:8080 으로 전달된다.

// 카카오 로그인은 페이지 이동이라 프록시를 거치지 않고 서버 주소로 바로 보낸다.
export const KAKAO_LOGIN_URL = 'http://localhost:8080/oauth2/authorization/kakao'

// 쿠키에서 값 하나 꺼내기
function readCookie(name) {
  const found = document.cookie.split('; ').find((row) => row.startsWith(`${name}=`))
  return found ? decodeURIComponent(found.split('=')[1]) : null
}

// 응답을 공통으로 처리: 실패하면 상태 코드와 서버가 보낸 메시지를 담아서 에러를 던진다.
async function request(url, options = {}) {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers = { 'Content-Type': 'application/json', ...options.headers }

  // CSRF 보호: 데이터를 바꾸는 요청에는 서버가 쿠키로 준 토큰을 헤더로 같이 보낸다 (SecurityConfig 참고)
  if (method !== 'GET') {
    const token = readCookie('XSRF-TOKEN')
    if (token) headers['X-XSRF-TOKEN'] = token
  }

  const response = await fetch(url, {
    credentials: 'include', // 로그인 쿠키(JSESSIONID)를 같이 보낸다
    ...options,
    headers,
  })

  if (!response.ok) {
    // 서버(GlobalExceptionHandler)는 { status, message } 모양으로 에러를 보낸다
    let message = `요청 실패 (${response.status})`
    try {
      const body = await response.json()
      if (body?.message) message = body.message
    } catch {
      /* JSON 이 아니면 기본 메시지 */
    }
    const error = new Error(message)
    error.status = response.status
    throw error
  }

  const text = await response.text()
  return text ? JSON.parse(text) : null
}

// GET /api/users/me : 로그인한 사람 정보. 로그인 안 했으면 null
export async function fetchMe() {
  try {
    return await request('/api/users/me')
  } catch (error) {
    if (error.status === 401) return null
    throw error
  }
}

// GET /api/books/search?query=... : 카카오 책 검색
export function searchBooks(query) {
  return request(`/api/books/search?query=${encodeURIComponent(query)}`)
}

// POST /api/reviews : 리뷰 작성 (로그인 필요)
// book: 검색 결과의 책 정보, review: { oneLineReview, rating(1~10), content, spoiler }
export function createReview(book, review) {
  return request('/api/reviews', {
    method: 'POST',
    body: JSON.stringify({
      book: {
        title: book.title,
        author: book.author,
        isbn: book.isbn,
        publisher: book.publisher,
        publishedDate: book.publishedDate,
        description: book.description,
        thumbnailUrl: book.thumbnailUrl,
      },
      ...review,
    }),
  })
}

// POST /api/auth/logout : 로그아웃
export function logout() {
  return request('/api/auth/logout', { method: 'POST' })
}

// ===== 독서노트 (모두 로그인 필요) =====

// GET /api/notes : 내 독서노트 목록 (읽은 날짜 최신순)
export function fetchNotes() {
  return request('/api/notes')
}

// POST /api/notes : { bookTitle, readDate: 'YYYY-MM-DD', page, content }
export function createNote(note) {
  return request('/api/notes', { method: 'POST', body: JSON.stringify(note) })
}

// DELETE /api/notes/{id}
export function deleteNote(id) {
  return request(`/api/notes/${id}`, { method: 'DELETE' })
}

// ===== 완독 =====

// GET /api/notes/finished : 내가 완독한 책 목록
export function fetchFinished() {
  return request('/api/notes/finished')
}

// POST /api/notes/finished : { isbn, bookTitle, finishedDate: 'YYYY-MM-DD' }
export function markFinished(data) {
  return request('/api/notes/finished', { method: 'POST', body: JSON.stringify(data) })
}

// DELETE /api/notes/finished/{id} : 완독 취소
export function cancelFinished(id) {
  return request(`/api/notes/finished/${id}`, { method: 'DELETE' })
}

// ===== 독서 통계 / 연간 목표 =====

// GET /api/stats?year=2026
export function fetchStats(year) {
  return request(`/api/stats?year=${year}`)
}

// PUT /api/stats/goal : 목표를 저장하고 바뀐 통계를 돌려받는다
export function saveGoal(year, targetBooks) {
  return request('/api/stats/goal', { method: 'PUT', body: JSON.stringify({ year, targetBooks }) })
}

// ===== 읽고 싶은 책 =====

export function fetchWishlist() {
  return request('/api/wishlist')
}

// 검색 결과의 책 정보를 그대로 보낸다
export function addWish(book) {
  return request('/api/wishlist', {
    method: 'POST',
    body: JSON.stringify({
      title: book.title,
      author: book.author,
      isbn: book.isbn,
      publisher: book.publisher,
      publishedDate: book.publishedDate,
      description: book.description,
      thumbnailUrl: book.thumbnailUrl,
    }),
  })
}

export function removeWish(id) {
  return request(`/api/wishlist/${id}`, { method: 'DELETE' })
}

// ===== 책별 리뷰 =====

// GET /api/reviews?isbn= : { averageRating, reviewCount, reviews: [...] }
export function fetchBookReviews(isbn) {
  return request(`/api/reviews?isbn=${encodeURIComponent(isbn)}`)
}

// ===== 노트 공개 설정 / 둘러보기 =====

// PATCH /api/notes/{id}/visibility
export function setNoteVisibility(id, publicNote) {
  return request(`/api/notes/${id}/visibility`, { method: 'PATCH', body: JSON.stringify({ publicNote }) })
}


// 공유 카드에 표지를 그리려면 우리 서버를 거친 주소를 써야 한다 (CORS)
export function proxiedImage(url) {
  return `/api/images?url=${encodeURIComponent(url)}`
}

// ===== 내 책장 =====

export function fetchShelf() {
  return request('/api/shelf')
}

// book: 검색에서 고른 책 (없으면 null), bookTitle: 직접 적은 이름
export function addToShelf(book, bookTitle) {
  return request('/api/shelf', {
    method: 'POST',
    body: JSON.stringify({
      book: book?.isbn
        ? {
            title: book.title,
            author: book.author,
            isbn: book.isbn,
            publisher: book.publisher,
            publishedDate: book.publishedDate,
            description: book.description,
            thumbnailUrl: book.thumbnailUrl,
          }
        : null,
      bookTitle: book?.title ?? bookTitle,
    }),
  })
}

export function removeFromShelf(id) {
  return request(`/api/shelf/${id}`, { method: 'DELETE' })
}

// GET /api/reviews/recent : 최근 리뷰 (메인 화면 슬라이드)
export function fetchRecentReviews() {
  return request('/api/reviews/recent')
}

// ===== 닉네임 =====

// PATCH /api/users/me/nickname → 바뀐 내 정보 { id, nickname, nicknameSet }
export function updateNickname(nickname) {
  return request('/api/users/me/nickname', { method: 'PATCH', body: JSON.stringify({ nickname }) })
}

// GET /api/users/nickname/check → { available, message }
export function checkNickname(nickname) {
  return request(`/api/users/nickname/check?nickname=${encodeURIComponent(nickname)}`)
}

// ===== 둘러보기 피드 =====

// GET /api/feed?sort=latest|finished|popular&isbn=&page=&size= → { items, page, hasNext }
export function fetchFeed(sort = 'latest', isbn, page = 0, size = 12) {
  const params = new URLSearchParams({ sort, page, size })
  if (isbn) params.set('isbn', isbn)
  return request(`/api/feed?${params}`)
}

// GET /api/feed/highlights → { todayNote, trendingBooks, recentFinishers }
export function fetchHighlights() {
  return request('/api/feed/highlights')
}

// 공감 누르기 / 취소 → { likeCount }
export function likeNote(noteId) {
  return request(`/api/feed/${noteId}/like`, { method: 'POST' })
}
export function unlikeNote(noteId) {
  return request(`/api/feed/${noteId}/like`, { method: 'DELETE' })
}

// ===== 책 한 권 / 리뷰 수정·삭제 / 노트 수정 =====

// GET /api/books/{isbn} : 책 상세 화면을 새로고침하거나 주소로 바로 들어왔을 때
export function fetchBook(isbn) {
  return request(`/api/books/${encodeURIComponent(isbn)}`)
}

// PUT /api/reviews/{id} : { oneLineReview, rating, content, spoiler }
export function updateReview(id, review) {
  return request(`/api/reviews/${id}`, { method: 'PUT', body: JSON.stringify(review) })
}

export function deleteReview(id) {
  return request(`/api/reviews/${id}`, { method: 'DELETE' })
}

// PUT /api/notes/{id} : { readDate, page, content }
export function updateNote(id, note) {
  return request(`/api/notes/${id}`, { method: 'PUT', body: JSON.stringify(note) })
}

// ===== 문장 수집 (모두 로그인 필요) =====

// GET /api/quotes (?isbn=) : 내가 모은 문장 (최신순). isbn 을 주면 그 책의 문장만
export function fetchQuotes(isbn) {
  return request(`/api/quotes${isbn ? `?isbn=${encodeURIComponent(isbn)}` : ''}`)
}

// POST /api/quotes : { book(검색한 책 또는 null), bookTitle, content, page }
export function createQuote(quote) {
  return request('/api/quotes', { method: 'POST', body: JSON.stringify(quote) })
}

// DELETE /api/quotes/{id}
export function deleteQuote(id) {
  return request(`/api/quotes/${id}`, { method: 'DELETE' })
}
