import { useCallback, useMemo, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router-dom'
import { ArrowLeft, CircleCheck, Highlighter, PartyPopper, Share2 } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useMyNotes, useQuotes, useShelf } from '../hooks.js'
import { bookKeyOf, today } from '../notes.js'
import NoteForm from '../components/NoteForm.jsx'
import NoteCard from '../components/NoteCard.jsx'
import QuoteForm from '../components/QuoteForm.jsx'
import QuoteCard, { quoteShareData } from '../components/QuoteCard.jsx'
import BookCover from '../components/BookCover.jsx'
import LoginRequired from '../components/LoginRequired.jsx'
import ShareCardModal from '../components/ShareCardModal.jsx'
import { SkeletonBookHead, SkeletonCards } from '../components/Skeleton.jsx'

// /notes/book?isbn=... 또는 /notes/book?title=... : 한 책에 쓴 기록 모아 보기
export default function NoteBookPage() {
  const { user, authChecked, setUser } = useAuth()
  const [params] = useSearchParams()
  const isbn = params.get('isbn')
  const title = params.get('title')
  const onUnauthorized = useCallback(() => setUser(null), [setUser])
  const { notes, finishedMap, loading, error, addNote, removeNote, editNote, finishBook, unfinishBook, toggleVisibility } = useMyNotes(
    user,
    onUnauthorized,
  )
  const { shelf } = useShelf(user)
  const { state } = useLocation()
  const [finishDate, setFinishDate] = useState(today())
  const [sharing, setSharing] = useState(false)

  // 이 책의 노트만 거른다
  const bookNotes = useMemo(
    () => notes.filter((n) => (isbn ? n.isbn === isbn : !n.isbn && n.bookTitle === title)),
    [notes, isbn, title],
  )
  const first = bookNotes[0]
  // 책장에 꽂아 둔 항목 (기록이 아직 없을 수 있다)
  const shelfItem = shelf.find((s) => (isbn ? s.isbn === isbn : !s.isbn && s.bookTitle === title))

  // 책 정보: 기록 → 책장 → 이전 화면에서 넘겨받은 책 순서로 찾는다
  const source = first ?? shelfItem
  const book = source
    ? { title: source.bookTitle, isbn: source.isbn, author: source.author, thumbnailUrl: source.thumbnailUrl }
    : state?.book
      ? { ...state.book, title: state.book.title }
      : null

  // 이 책의 완독 정보 (없으면 undefined = 읽는 중)
  const finished = book ? finishedMap.get(bookKeyOf({ isbn: book.isbn, bookTitle: book.title })) : undefined

  // 가장 많이 읽은 페이지 (진행 상황 표시용)
  const maxPage = Math.max(0, ...bookNotes.map((n) => n.page ?? 0))

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="notes-page">
      <Link to="/notes" className="back">
        <ArrowLeft size={16} /> 내 책장으로
      </Link>

      {loading && (
        <>
          <SkeletonBookHead />
          <SkeletonCards count={3} />
        </>
      )}
      {error && <p className="center error">{error}</p>}
      {!loading && !error && !book && <p className="center muted">책장에서 이 책을 찾을 수 없어요.</p>}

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
                {first && (
                  <span>
                    {bookNotes.at(-1).readDate.replaceAll('-', '.')} ~ {first.readDate.replaceAll('-', '.')}
                  </span>
                )}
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
              <button className="btn btn-primary" onClick={() => setSharing(true)}>
                <Share2 size={15} /> 공유 카드
              </button>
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

          {sharing && finished && (
            <ShareCardModal
              data={{
                label: '완독',
                title: book.title,
                author: book.author,
                thumbnailUrl: book.thumbnailUrl,
                quote: (bookNotes.find((n) => n.finished) ?? first)?.content ?? '다 읽었어요!',
                footer: `${user.nickname} · ${finished.finishedDate.replaceAll('-', '.')} 완독`,
              }}
              onClose={() => setSharing(false)}
            />
          )}

          <div className="notes-layout">
            <NoteForm fixedBook={book} onCreated={addNote} onUnauthorized={onUnauthorized} />
            <section className="timeline">
              {bookNotes.length === 0 && (
                <div className="empty">
                  <p>아직 이 책의 기록이 없어요. 왼쪽에서 첫 기록을 남겨 보세요.</p>
                </div>
              )}
              {bookNotes.map((note) => (
                <NoteCard
                  key={note.id}
                  note={note}
                  onDelete={removeNote}
                  onUpdate={editNote}
                  onToggleVisibility={toggleVisibility}
                  showTitle={false}
                />
              ))}
            </section>
          </div>

          <BookQuotes book={book} user={user} onUnauthorized={onUnauthorized} />
        </>
      )}
    </div>
  )
}

// 이 책에서 모은 문장 (문장 수집과 같은 데이터)
function BookQuotes({ book, user, onUnauthorized }) {
  const { quotes, add, remove } = useQuotes(user, book.isbn)
  const [sharing, setSharing] = useState(null)
  // ISBN 이 없는 (직접 적은) 책은 전체 목록에서 이름으로 거른다
  const mine = (quotes ?? []).filter((q) => (book.isbn ? true : !q.isbn && q.bookTitle === book.title))

  return (
    <section className="book-quotes">
      <h2 className="section-title">
        <Highlighter size={18} /> 이 책에서 모은 문장 {mine.length > 0 && <span className="count">{mine.length}</span>}
      </h2>
      <QuoteForm fixedBook={book} onSubmit={add} onUnauthorized={onUnauthorized} compact />
      {quotes && mine.length === 0 && <p className="muted small hint">마음에 남은 문장이 있다면 옮겨 적어 두세요.</p>}
      <div className="masonry">
        {mine.map((quote) => (
          <div key={quote.id} className="masonry-item">
            <QuoteCard quote={quote} onShare={setSharing} onDelete={remove} showBook={false} />
          </div>
        ))}
      </div>
      {sharing && <ShareCardModal data={quoteShareData(sharing, user.nickname)} onClose={() => setSharing(null)} />}
    </section>
  )
}
