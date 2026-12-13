// 독서노트 화면들이 같이 쓰는 도우미 함수

// 오늘 날짜를 'YYYY-MM-DD' 로 (내 컴퓨터 시간 기준)
export function today() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

// 같은 책인지 판단하는 기준: 검색으로 고른 책은 ISBN, 직접 적은 책은 제목
export function bookKeyOf(note) {
  return note.isbn ? `isbn:${note.isbn}` : `title:${note.bookTitle}`
}

// 책별 상세 페이지 주소
export function bookNotesPath(note) {
  return note.isbn
    ? `/notes/book?isbn=${encodeURIComponent(note.isbn)}`
    : `/notes/book?title=${encodeURIComponent(note.bookTitle)}`
}

// 노트 목록을 책별로 묶는다 → [{ key, title, isbn, author, thumbnailUrl, notes, lastRead }]
export function groupByBook(notes) {
  const map = new Map()
  notes.forEach((n) => {
    const key = bookKeyOf(n)
    if (!map.has(key)) {
      map.set(key, {
        key,
        title: n.bookTitle,
        isbn: n.isbn,
        author: n.author,
        thumbnailUrl: n.thumbnailUrl,
        notes: [],
        lastRead: n.readDate,
      })
    }
    const group = map.get(key)
    group.notes.push(n)
    if (n.readDate > group.lastRead) group.lastRead = n.readDate
  })
  // 최근에 읽은 책이 앞으로
  return [...map.values()].sort((a, b) => b.lastRead.localeCompare(a.lastRead))
}

// 서버에서 받은 노트 목록 정렬 (읽은 날짜 최신순, 같은 날이면 나중에 쓴 것 먼저)
export function sortNotes(notes) {
  return [...notes].sort((a, b) => b.readDate.localeCompare(a.readDate) || b.id - a.id)
}
