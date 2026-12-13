import { useCallback, useMemo, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { FileText, Search } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useMyNotes } from '../hooks.js'
import { bookNotesPath, groupByBook } from '../notes.js'
import NoteForm from '../components/NoteForm.jsx'
import BookCover from '../components/BookCover.jsx'
import LoginRequired from '../components/LoginRequired.jsx'

// /notes : 내 독서노트 첫 화면 = 왼쪽 쓰기 + 오른쪽 내 책장(책별로 묶음)
export default function NotesPage() {
  const { user, authChecked, setUser } = useAuth()
  const { state } = useLocation()
  const onUnauthorized = useCallback(() => setUser(null), [setUser])
  const { notes, finishedMap, loading, error, addNote } = useMyNotes(user, onUnauthorized)
  const [keyword, setKeyword] = useState('')
  const [filter, setFilter] = useState('all') // all | reading | finished

  const books = useMemo(() => groupByBook(notes), [notes])
  const finishedCount = books.filter((b) => finishedMap.has(b.key)).length
  const shown = useMemo(() => {
    const k = keyword.trim().toLowerCase()
    return books
      .filter((b) => !k || b.title.toLowerCase().includes(k))
      .filter((b) => {
        if (filter === 'finished') return finishedMap.has(b.key)
        if (filter === 'reading') return !finishedMap.has(b.key)
        return true
      })
  }, [books, keyword, filter, finishedMap])

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="notes-page">
      <header className="notes-head">
        <div>
          <h1>{user.nickname} 님의 독서노트</h1>
          <p className="muted">읽은 날, 읽은 만큼, 떠오른 생각을 남겨 두세요.</p>
        </div>
        <div className="stats">
          <div><b>{books.length}</b><span>책</span></div>
          <div><b>{finishedCount}</b><span>완독</span></div>
          <div><b>{notes.length}</b><span>기록</span></div>
        </div>
      </header>

      <div className="notes-layout">
        <NoteForm initialBook={state?.book} onCreated={addNote} onUnauthorized={onUnauthorized} />

        <section>
          <div className="shelf-head">
            <h2 className="section-title">내 책장</h2>
            <div className="note-search">
              <Search size={16} />
              <input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="책 이름으로 찾기" />
            </div>
          </div>

          <div className="tabs">
            {[
              ['all', `전체 ${books.length}`],
              ['reading', `읽는 중 ${books.length - finishedCount}`],
              ['finished', `완독 ${finishedCount}`],
            ].map(([value, label]) => (
              <button key={value} className={filter === value ? 'active' : ''} onClick={() => setFilter(value)}>
                {label}
              </button>
            ))}
          </div>

          {loading && <p className="center muted">불러오는 중…</p>}
          {error && <p className="center error">{error}</p>}
          {!loading && !error && notes.length === 0 && (
            <div className="empty">
              <FileText size={28} />
              <p>아직 기록이 없어요. 첫 독서노트를 남겨 보세요.</p>
            </div>
          )}
          {!loading && books.length > 0 && shown.length === 0 && (
            <p className="center muted">조건에 맞는 책이 없어요.</p>
          )}

          <div className="shelf-grid">
            {shown.map((book) => (
              <Link key={book.key} to={bookNotesPath(book.notes[0])} className="shelf-item">
                <BookCover book={book} />
                <div className="shelf-badge">{book.notes.length}</div>
                {finishedMap.has(book.key) && <div className="shelf-finished">완독</div>}
                <h3>{book.title}</h3>
                <p>
                  {finishedMap.has(book.key)
                    ? `완독 ${finishedMap.get(book.key).finishedDate.replaceAll('-', '.')}`
                    : `마지막 기록 ${book.lastRead.replaceAll('-', '.')}`}
                </p>
              </Link>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
