import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { motion } from 'motion/react'
import { Compass, Flame, NotebookPen, PartyPopper, UsersRound, X } from 'lucide-react'
import { fetchFeed, fetchHighlights, fetchSuggestedReaders } from '../api.js'
import PublicNoteCard, { Avatar } from '../components/PublicNoteCard.jsx'
import FollowButton from '../components/FollowButton.jsx'
import { useAuth } from '../App.jsx'
import BookCover from '../components/BookCover.jsx'
import { SkeletonCards } from '../components/Skeleton.jsx'

// 팔로잉 탭은 로그인한 사람에게만
const TABS = [
  ['latest', '최신'],
  ['following', '팔로잉', true],
  ['popular', '인기'],
  ['finished', '완독'],
]
const PAGE_SIZE = 12 // 한 번에 불러오는 카드 수

// /feed : 둘러보기 - 독자들이 공개한 독서노트 (로그인 없이도 볼 수 있다)
export default function FeedPage() {
  const { user } = useAuth()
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

  // 로그아웃하면 팔로잉 탭에서 최신으로
  useEffect(() => {
    if (!user && sort === 'following') setSort('latest')
  }, [user, sort])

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

  const list = notes ?? []

  // 최신 탭에서는 날짜별로 묶어서 보여준다 (오늘 / 어제 / 이번 주 / 그 전). 다른 탭은 한 묶음
  const groups = sort === 'latest' ? groupByDay(list) : [['', list]]

  return (
    <div className="feed-page">
      <header className="feed-head">
        <h1>둘러보기</h1>
        <p className="muted">다른 독자들은 요즘 어떤 책을 읽고 있을까요?</p>
      </header>

      {/* 넓은 화면: 왼쪽은 기록, 오른쪽은 따라다니는 사이드바 */}
      <div className="feed-layout">
        <div className="feed-main">
          {/* 탭은 스크롤해도 위에 붙어 있게 */}
          <div className="feed-toolbar">
            <div className="seg seg-animated">
              {TABS.filter(([, , needLogin]) => !needLogin || user).map(([value, label]) => (
                <button key={value} className={sort === value ? 'on' : ''} onClick={() => setSort(value)}>
                  {/* 검은 배경이 고른 탭으로 미끄러져 간다 */}
                  {sort === value && <motion.span layoutId="feed-seg" className="seg-pill" transition={{ type: 'spring', stiffness: 500, damping: 38 }} />}
                  <span className="seg-label">{label}</span>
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
          {notes?.length === 0 && sort === 'following' && (
            <div className="empty">
              <UsersRound size={28} />
              <p>팔로우한 독자의 기록이 여기에 모여요.<br />마음에 드는 기록의 닉네임을 눌러 팔로우해 보세요.</p>
              <button className="btn btn-ghost" onClick={() => setSort('latest')}>최신 기록 보기</button>
            </div>
          )}
          {notes?.length === 0 && sort !== 'following' && (
            <div className="empty">
              <Compass size={28} />
              <p>{sort === 'finished' ? '아직 공개된 완독 기록이 없어요.' : '아직 공개된 독서노트가 없어요.'}</p>
              <Link to="/notes" className="btn btn-ghost">독서노트 쓰러 가기</Link>
            </div>
          )}

          {groups.map(([label, items]) => (
            <section key={label || 'all'} className="feed-group">
              {label && (
                <h2 className="feed-day">
                  {label} <span>{items.length}</span>
                </h2>
              )}
              <div className="masonry feed-grid">
                {items.map((note, i) => (
                  // 카드가 하나씩 차례로 떠오른다
                  <motion.div
                    key={note.id}
                    className="masonry-item"
                    initial={{ opacity: 0, y: 12 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ duration: 0.3, delay: Math.min(i, 8) * 0.03 }}
                  >
                    <PublicNoteCard note={note} onFilterBook={filterBook} />
                  </motion.div>
                ))}
              </div>
            </section>
          ))}

          {hasNext && (
            <div ref={sentinel} className="feed-more">
              <button className="btn btn-ghost" onClick={loadMore} disabled={loadingMore}>
                {loadingMore ? '불러오는 중…' : '더 보기'}
              </button>
            </div>
          )}
        </div>

        <aside className="feed-side" aria-label="요즘 인기">
          {highlights &&
            (highlights.trendingBooks.length > 0 ? (
              <TrendingBooks books={highlights.trendingBooks} onPick={filterBook} />
            ) : (
              <TrendingEmpty />
            ))}
          <SuggestedReaders />
          {highlights?.recentFinishers.length > 0 && <Finishers notes={highlights.recentFinishers} />}
          <WriteCta />
        </aside>
      </div>
    </div>
  )
}

// 읽은 날짜로 묶기: [['오늘', [...]], ['어제', [...]], ...] (빈 묶음은 뺀다)
function groupByDay(notes) {
  const order = ['오늘', '어제', '이번 주', '그 전']
  const buckets = Object.fromEntries(order.map((k) => [k, []]))
  const start = new Date().setHours(0, 0, 0, 0)
  for (const n of notes) {
    const days = Math.round((start - new Date(n.readDate + 'T00:00:00')) / 86400000)
    buckets[days <= 0 ? '오늘' : days === 1 ? '어제' : days < 7 ? '이번 주' : '그 전'].push(n)
  }
  return order.filter((k) => buckets[k].length).map((k) => [k, buckets[k]])
}

// 사이드바 맨 아래: 나도 기록하기
function WriteCta() {
  const { user } = useAuth()
  return (
    <section className="side-card write-cta">
      <NotebookPen size={20} />
      <b>오늘 읽은 한 페이지를 남겨 보세요</b>
      <p>공개로 남긴 기록은 여기에서 다른 독자들과 나눠요.</p>
      <Link to={user ? '/notes' : '/login'} className="btn btn-primary">{user ? '기록 남기기' : '시작하기'}</Link>
    </section>
  )
}

// 함께 읽는 독자: 최근 공개 기록이 많은 독자를 팔로우할 수 있게
function SuggestedReaders() {
  const { user } = useAuth()
  const [readers, setReaders] = useState(null)
  useEffect(() => {
    fetchSuggestedReaders(4).then(setReaders).catch(() => setReaders([]))
  }, [user?.id])
  if (!readers || readers.length === 0) return null
  return (
    <section className="side-card readers-card">
      <span className="eyebrow"><UsersRound size={14} /> 함께 읽는 독자</span>
      <ul className="reader-list">
        {readers.map((r) => (
          <li key={r.id}>
            <Link to={`/users/${r.id}`} className="reader">
              <Avatar name={r.nickname} size={34} />
              <span>
                <b>{r.nickname}</b>
                <small>기록 {r.recentNoteCount}개 · {r.lastBookTitle}</small>
              </span>
            </Link>
            <FollowButton userId={r.id} size="sm" />
          </li>
        ))}
      </ul>
    </section>
  )
}

// 인기 책이 아직 없을 때 오른쪽 칸
function TrendingEmpty() {
  return (
    <section className="side-card trend-card trend-empty">
      <span className="eyebrow"><Flame size={14} /> 요즘 많이 기록되는 책</span>
      <div>
        <NotebookPen size={26} />
        <p>이번 주에는 아직 순위가 없어요.<br />첫 공개 기록의 주인공이 되어 보세요.</p>
        <Link to="/notes" className="btn btn-ghost">기록 남기기</Link>
      </div>
    </section>
  )
}

// 요즘 많이 기록되는 책 TOP 5 (순위 목록)
function TrendingBooks({ books, onPick }) {
  return (
    <section className="side-card trend-card">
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
    <section className="side-card finish-side">
      <span className="eyebrow"><PartyPopper size={14} /> 이번 주 완독</span>
      <span className="avatar-stack">
        {names.slice(0, 6).map((name) => <Avatar key={name} name={name} size={30} />)}
      </span>
      <p>
        <b>{names.length}명</b>이 책을 끝까지 읽었어요
        <span className="muted"> {books.slice(0, 3).map((t) => `『${t}』`).join(' ')}{books.length > 3 ? ` 외 ${books.length - 3}권` : ''}</span>
      </p>
    </section>
  )
}
