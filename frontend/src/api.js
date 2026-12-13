// 백엔드(Spring)와 통신하는 함수들을 한 곳에 모아 둔 파일
// /api 로 시작하는 요청은 vite.config.js 의 프록시 설정 덕분에 localhost:8080 으로 전달된다.

// 카카오 로그인은 페이지 이동이라 프록시를 거치지 않고 서버 주소로 바로 보낸다.
export const KAKAO_LOGIN_URL = 'http://localhost:8080/oauth2/authorization/kakao'

// 응답을 공통으로 처리: 실패하면 상태 코드를 담아서 에러를 던진다.
async function request(url, options = {}) {
  const response = await fetch(url, {
    credentials: 'include', // 로그인 쿠키(JSESSIONID)를 같이 보낸다
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  })

  if (!response.ok) {
    const error = new Error(`요청 실패 (${response.status})`)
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
