import { useCallback, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { ArrowLeft, CircleCheck, PartyPopper } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useMyNotes } from '../hooks.js'
import { bookKeyOf, today } from '../notes.js'
import NoteForm from '../components/NoteForm.jsx'
import NoteCard from '../components/NoteCard.jsx'
import BookCover from '../components/BookCover.jsx'
import LoginRequired from '../components/LoginRequired.jsx'

// /notes/book?isbn=... 또는 /notes/book?title=... : 한 책에 쓴 기록 모아 보기
export default function NoteBookPage() {
  const { user, authChecked, setUser } = useAuth()
  const [params] = useSearchParams()
  const isbn = params.get('isbn')
  const title = params.get('title')
  const onUnauthorized = useCallback(() => setUser(null), [setUser])
  const { notes, finishedMap, loading, error, addNote, removeNote, finishBook, unfinishBook } = useMyNotes(
    user,
    onUnauthorized,
  )
  const [finishDate, setFinishDate] = useState(today())

  // 이 책의 노트만 거른다
  const bookNotes = useMemo(
    () => notes.filter((n) => (isbn ? n.isbn === isbn : !n.isbn && n.bookTitle === title)),
    [notes, isbn, title],
  )
  const first = bookNotes[0]
  const book = first
    ? { title: first.bookTitle, isbn: first.isbn, author: first.author, thumbnailUrl: first.thumbnailUrl }
    : null

  // 이 책의 완독 정보 (없으면 undefined = 읽는 중)
  const finished = first ? finishedMap.get(bookKeyOf(first)) : undefined

  // 가장 많이 읽은 페이지 (진행 상황 표시용)
  const maxPage = Math.max(0, ...bookNotes.map((n) => n.page ?? 0))

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="notes-page">
      <Link to="/notes" className="back">
        <ArrowLeft size={16} /> 내 책장으로
      </Link>

      {loading && <p className="center muted">불러오는 중…</p>}
      {error && <p className="center error">{error}</p>}
      {!loading && !error && !book && <p className="center muted">이 책의 기록이 없어요.</p>}

      {book && (
        <>
          <section className="note-book-head">
            <BookCover book={book} />
            <div>
              <h1>{book.title}</h1>
              {book.author && <p className="muted">{book.author}</p>}
              <div className="note-book-stats">
                <span><b>{bookNotes.length}</b> 개의 기록</span>
                {maxPage > 0 && <span><b>{maxPage}</b> 쪽까지 읽음</span>}
                <span>
                  {bookNotes.at(-1).readDate.replaceAll('-', '.')} ~ {first.readDate.replaceAll('-', '.')}
                </span>
              </div>
            </div>
          </section>

          {/* 완독 상태 */}
          {finished ? (
            <div className="finish-panel done">
              <PartyPopper size={20} />
              <p>
                <b>{finished.finishedDate.replaceAll('-', '.')}</b>에 완독했어요!
              </p>
              <button className="btn btn-ghost" onClick={() => unfinishBook(finished)}>완독 취소</button>
            </div>
          ) : (
            <div className="finish-panel">
              <CircleCheck size={20} />
              <p>다 읽으셨나요?</p>
              <input type="date" value={finishDate} max={today()} onChange={(e) => setFinishDate(e.target.value)} />
              <button className="btn btn-primary" onClick={() => finishBook(book, finishDate)}>완독 처리</button>
            </div>
          )}

          <div className="notes-layout">
            <NoteForm fixedBook={book} onCreated={addNote} onUnauthorized={onUnauthorized} />
            <section className="timeline">
              {bookNotes.map((note) => (
                <NoteCard key={note.id} note={note} onDelete={removeNote} showTitle={false} />
              ))}
            </section>
          </div>
        </>
      )}
    </div>
  )
}
