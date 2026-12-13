import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { Compass, Flame, PartyPopper, Sparkles, X } from 'lucide-react'
import { fetchFeed, fetchHighlights } from '../api.js'
import PublicNoteCard, { Avatar, relativeDay } from '../components/PublicNoteCard.jsx'
import LikeButton from '../components/LikeButton.jsx'
import BookCover from '../components/BookCover.jsx'
import { SkeletonCards } from '../components/Skeleton.jsx'

const TABS = [
  ['latest', '최신'],
  ['finished', '완독'],
  ['popular', '인기'],
]
const PAGE_SIZE = 12 // 한 번에 불러오는 카드 수

// /feed : 둘러보기 - 독자들이 공개한 독서노트 (로그인 없이도 볼 수 있다)
export default function FeedPage() {
  const [sort, setSort] = useState('latest')
  const [bookFilter, setBookFilter] = useState(null) // { isbn, title } 이 책의 기록만
  const [notes, setNotes] = useState(null)
  const [highlights, setHighlights] = useState(null)
  const [error, setError] = useState('')
  const [page, setPage] = useState(0) // 마지막으로 불러온 페이지 번호
  const [hasNext, setHasNext] = useState(false)
  const [loadingMore, setLoadingMore] = useState(false)
  const requestId = useRef(0) // 탭을 빨리 바꿀 때 늦게 도착한 옛 응답을 버리기 위한 번호
  const sentinel = useRef(null) // 목록 맨 아래 표시. 화면에 보이면 다음 페이지를 불러온다

  useEffect(() => {
    fetchHighlights().then(setHighlights).catch(() => setHighlights(null))
  }, [])

  // 탭이나 책 필터가 바뀌면 처음(0페이지)부터 다시
  useEffect(() => {
    const id = ++requestId.current
    setNotes(null)
    setError('')
    setHasNext(false)
    fetchFeed(sort, bookFilter?.isbn, 0, PAGE_SIZE)
      .then((res) => {
        if (id !== requestId.current) return
        setNotes(res.items)
        setPage(0)
        setHasNext(res.hasNext)
      })
      .catch(() => id === requestId.current && setError('피드를 불러오지 못했어요.'))
  }, [sort, bookFilter])

  // 다음 페이지를 불러와 뒤에 붙인다
  const loadMore = useCallback(() => {
    if (!hasNext || loadingMore) return
    const id = requestId.current
    setLoadingMore(true)
    fetchFeed(sort, bookFilter?.isbn, page + 1, PAGE_SIZE)
      .then((res) => {
        if (id !== requestId.current) return
        // 그사이 새 기록이 올라와 겹친 카드는 빼고 붙인다
        setNotes((prev) => {
          const seen = new Set(prev.map((n) => n.id))
          return [...prev, ...res.items.filter((n) => !seen.has(n.id))]
        })
        setPage(res.page)
        setHasNext(res.hasNext)
      })
      .catch(() => {})
      .finally(() => setLoadingMore(false))
  }, [sort, bookFilter, page, hasNext, loadingMore])

  // 무한 스크롤: 맨 아래 표시가 화면에 들어오면 loadMore
  useEffect(() => {
    const el = sentinel.current
    if (!el || !hasNext) return
    const observer = new IntersectionObserver((entries) => entries[0].isIntersecting && loadMore(), {
      rootMargin: '400px',
    })
    observer.observe(el)
    return () => observer.disconnect()
  }, [loadMore, hasNext])

  const filterBook = (book) => {
    setBookFilter({ isbn: book.isbn, title: book.title })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  // 필터 없이 최신 탭일 때만 맨 위 하이라이트(오늘의 기록, 인기 책, 이번 주 완독)를 보여준다
  const showHighlights = !bookFilter && sort === 'latest' && highlights
  const today = showHighlights ? highlights.todayNote : null
  const list = notes?.filter((n) => n.id !== today?.id) ?? []

  return (
    <div className="feed-page">
      <header className="feed-head">
        <div>
          <h1>둘러보기</h1>
          <p className="muted">다른 독자들은 요즘 어떤 책을 읽고 있을까요?</p>
        </div>
      </header>

      {showHighlights && (today || highlights.trendingBooks.length > 0) && (
        <section className="feed-bento">
          {today && <TodayHero note={today} onPick={filterBook} />}
          {highlights.trendingBooks.length > 0 && <TrendingBooks books={highlights.trendingBooks} onPick={filterBook} />}
        </section>
      )}
      {showHighlights && highlights.recentFinishers.length > 0 && <Finishers notes={highlights.recentFinishers} />}

      {/* 탭은 스크롤해도 위에 붙어 있게 */}
      <div className="feed-toolbar">
        <div className="seg">
          {TABS.map(([value, label]) => (
            <button key={value} className={sort === value ? 'on' : ''} onClick={() => setSort(value)}>
              {label}
            </button>
          ))}
        </div>
        {bookFilter && (
          <span className="feed-filter">
            『{bookFilter.title}』
            <button onClick={() => setBookFilter(null)} aria-label="필터 해제">
              <X size={14} />
            </button>
          </span>
        )}
      </div>

      {error && <p className="center error">{error}</p>}
      {!notes && !error && <SkeletonCards count={6} masonry />}
      {notes?.length === 0 && (
        <div className="empty">
          <Compass size={28} />
          <p>{sort === 'finished' ? '아직 공개된 완독 기록이 없어요.' : '아직 공개된 독서노트가 없어요.'}</p>
          <Link to="/notes" className="btn btn-ghost">독서노트 쓰러 가기</Link>
        </div>
      )}

      <div className="masonry feed-grid">
        {list.map((note) => (
          <div key={note.id} className="masonry-item">
            <PublicNoteCard note={note} onFilterBook={filterBook} />
          </div>
        ))}
      </div>

      {hasNext && (
        <div ref={sentinel} className="feed-more">
          <button className="btn btn-ghost" onClick={loadMore} disabled={loadingMore}>
            {loadingMore ? '불러오는 중…' : '더 보기'}
          </button>
        </div>
      )}
    </div>
  )
}

// 오늘의 기록: 큰 글씨의 어두운 카드
function TodayHero({ note, onPick }) {
  const book = { title: note.bookTitle, author: note.author, isbn: note.isbn, thumbnailUrl: note.thumbnailUrl }
  return (
    <article className="today-hero">
      <span className="eyebrow"><Sparkles size={14} /> 오늘의 기록</span>
      <p className="today-text">{note.content}</p>
      <footer>
        <button type="button" className="today-book" onClick={() => onPick(book)} title="이 책의 기록만 보기">
          <BookCover book={book} />
          <span>
            <b>{note.bookTitle}</b>
            <small>{note.writerNickname} · {relativeDay(note.readDate)}</small>
          </span>
        </button>
        <LikeButton note={note} />
      </footer>
    </article>
  )
}

// 요즘 많이 기록되는 책 TOP 5 (순위 목록)
function TrendingBooks({ books, onPick }) {
  return (
    <section className="trend-card">
      <span className="eyebrow"><Flame size={14} /> 요즘 많이 기록되는 책</span>
      <ol className="trend-list">
        {books.map((book, i) => (
          <li key={book.isbn}>
            <button type="button" onClick={() => onPick(book)}>
              <span className="trend-rank">{i + 1}</span>
              <BookCover book={book} />
              <span className="trend-info">
                <b>{book.title}</b>
                <small>기록 {book.noteCount} · 독자 {book.readerCount}명</small>
              </span>
            </button>
          </li>
        ))}
      </ol>
    </section>
  )
}

// 이번 주 완독한 독자들: 아바타를 겹쳐 쌓은 한 줄 띠
function Finishers({ notes }) {
  const names = [...new Set(notes.map((n) => n.writerNickname))]
  const books = [...new Set(notes.map((n) => n.bookTitle))]
  return (
    <section className="finish-strip">
      <PartyPopper size={18} className="finish-icon" />
      <span className="avatar-stack">
        {names.slice(0, 5).map((name) => <Avatar key={name} name={name} size={30} />)}
      </span>
      <p>
        이번 주 <b>{names.length}명</b>이 완독했어요
        <span className="muted"> · {books.slice(0, 3).map((t) => `『${t}』`).join(' ')}{books.length > 3 ? ` 외 ${books.length - 3}권` : ''}</span>
      </p>
    </section>
  )
}
