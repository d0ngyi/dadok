import { useEffect, useRef, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { motion } from 'motion/react'
import { BarChart3, BookCheck, BookOpen, NotebookPen, Settings, Sprout, UserRound } from 'lucide-react'
import { fetchFeed, fetchProfile } from '../api.js'
import { useAuth } from '../App.jsx'
import BookCover from '../components/BookCover.jsx'
import FollowButton from '../components/FollowButton.jsx'
import PublicNoteCard, { Avatar } from '../components/PublicNoteCard.jsx'
import ReadingHeatmap from '../components/ReadingHeatmap.jsx'
import { Bone, SkeletonCards } from '../components/Skeleton.jsx'

const PAGE_SIZE = 12

// /users/:id : 독자 프로필 - 누구나 볼 수 있다
// 독서 잔디, 읽는 중 / 완독한 책, 공개한 기록. 내 프로필이면 통계·설정으로 가는 버튼
export default function ProfilePage() {
  const { id } = useParams()
  const userId = Number(id)
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState('')
  const [followers, setFollowers] = useState(0)

  useEffect(() => {
    setProfile(null)
    setError('')
    fetchProfile(userId)
      .then((p) => {
        setProfile(p)
        setFollowers(p.followerCount)
      })
      .catch((e) => setError(e.status === 404 ? '찾을 수 없는 독자예요.' : '프로필을 불러오지 못했어요.'))
    // 로그인 상태가 바뀌면(로그인/로그아웃) '팔로우 중'이 달라지니 다시 불러온다
  }, [userId, user?.id])

  if (error) {
    return (
      <div className="empty">
        <UserRound size={28} />
        <p>{error}</p>
        <Link to="/feed" className="btn btn-ghost">둘러보기로</Link>
      </div>
    )
  }
  if (!profile) return <ProfileSkeleton />

  const since = new Date(profile.joinedAt)
  const stats = [
    ['공개 기록', profile.publicNoteCount],
    ['완독', profile.finishedCount],
    ['팔로워', followers],
    ['팔로잉', profile.followingCount],
  ]

  return (
    <div className="profile-page">
      <header className="profile-head">
        <Avatar name={profile.nickname} size={84} />
        <div className="profile-id">
          <h1>{profile.nickname}</h1>
          <p className="muted">{since.getFullYear()}년 {since.getMonth() + 1}월부터 함께 읽는 중</p>
          <dl className="profile-stats">
            {stats.map(([label, value]) => (
              <div key={label}>
                <dt>{label}</dt>
                <dd>{value}</dd>
              </div>
            ))}
          </dl>
        </div>
        <div className="profile-actions">
          {profile.me ? (
            <>
              <Link to="/stats" className="btn btn-ghost"><BarChart3 size={15} /> 독서 통계</Link>
              <Link to="/settings" className="btn btn-ghost"><Settings size={15} /> 설정</Link>
            </>
          ) : (
            <FollowButton userId={profile.id} initial={profile.followedByMe} onChange={(count) => setFollowers(count)} />
          )}
        </div>
      </header>

      <div className="profile-layout">
        <div className="profile-main">
          <section className="profile-card">
            <h2 className="profile-h"><Sprout size={17} /> 독서 잔디</h2>
            <ReadingHeatmap activity={profile.activity} label={profile.me ? '기록' : '공개 기록'} />
            {profile.me && <p className="profile-hint">다른 사람에게는 공개한 기록만 잔디로 보여요.</p>}
          </section>

          <ProfileNotes userId={profile.id} me={profile.me} />
        </div>

        <aside className="profile-side">
          <ShelfList icon={BookOpen} title="읽고 있는 책" items={profile.reading} empty="지금 읽고 있는 책이 없어요." />
          <ShelfGrid icon={BookCheck} title="완독한 책" items={profile.finished} total={profile.finishedCount} />
        </aside>
      </div>
    </div>
  )
}

// 이 독자가 공개한 기록 (더 보기로 이어서)
function ProfileNotes({ userId, me }) {
  const [notes, setNotes] = useState(null)
  const [page, setPage] = useState(0)
  const [hasNext, setHasNext] = useState(false)
  const [loading, setLoading] = useState(false)
  const current = useRef(userId)

  useEffect(() => {
    current.current = userId
    setNotes(null)
    fetchFeed('latest', null, 0, PAGE_SIZE, userId)
      .then((res) => {
        if (current.current !== userId) return
        setNotes(res.items)
        setPage(0)
        setHasNext(res.hasNext)
      })
      .catch(() => setNotes([]))
  }, [userId])

  const more = () => {
    setLoading(true)
    fetchFeed('latest', null, page + 1, PAGE_SIZE, userId)
      .then((res) => {
        setNotes((prev) => [...prev, ...res.items])
        setPage(res.page)
        setHasNext(res.hasNext)
      })
      .finally(() => setLoading(false))
  }

  return (
    <section className="profile-notes">
      <h2 className="profile-h"><NotebookPen size={17} /> 공개한 기록</h2>
      {!notes && <SkeletonCards count={4} masonry />}
      {notes?.length === 0 && (
        <div className="empty slim">
          <p>{me ? '아직 공개한 기록이 없어요. 기록을 쓸 때 “공개”로 두면 여기에 모여요.' : '아직 공개한 기록이 없어요.'}</p>
          {me && <Link to="/notes" className="btn btn-ghost">기록 쓰러 가기</Link>}
        </div>
      )}
      {notes?.length > 0 && (
        <div className="masonry profile-grid">
          {notes.map((note, i) => (
            <motion.div
              key={note.id}
              className="masonry-item"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.25, delay: Math.min(i % PAGE_SIZE, 8) * 0.03 }}
            >
              <PublicNoteCard note={note} />
            </motion.div>
          ))}
        </div>
      )}
      {hasNext && (
        <div className="feed-more">
          <button className="btn btn-ghost" onClick={more} disabled={loading}>{loading ? '불러오는 중…' : '더 보기'}</button>
        </div>
      )}
    </section>
  )
}

const toBook = (s) => ({ title: s.title, author: s.author, isbn: s.isbn, thumbnailUrl: s.thumbnailUrl })

// 읽고 있는 책: 표지 + 제목 목록
function ShelfList({ icon: Icon, title, items, empty }) {
  return (
    <section className="profile-card">
      <h2 className="profile-h"><Icon size={17} /> {title} <span className="count">{items.length}</span></h2>
      {items.length === 0 ? (
        <p className="profile-hint">{empty}</p>
      ) : (
        <ul className="shelf-list">
          {items.map((s, i) => (
            <li key={`${s.title}-${i}`}>
              <BookLink item={s}>
                <BookCover book={toBook(s)} />
                <span>
                  <b>{s.title}</b>
                  {s.author && <small>{s.author}</small>}
                </span>
              </BookLink>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

// 완독한 책: 표지만 촘촘하게
function ShelfGrid({ icon: Icon, title, items, total }) {
  return (
    <section className="profile-card">
      <h2 className="profile-h"><Icon size={17} /> {title} <span className="count">{total}</span></h2>
      {items.length === 0 ? (
        <p className="profile-hint">아직 완독한 책이 없어요.</p>
      ) : (
        <ul className="shelf-covers">
          {items.map((s, i) => (
            <li key={`${s.title}-${i}`} title={`${s.title}${s.finishedDate ? ` · ${s.finishedDate.replaceAll('-', '.')} 완독` : ''}`}>
              <BookLink item={s}>
                <BookCover book={toBook(s)} />
              </BookLink>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

function BookLink({ item, children }) {
  if (!item.isbn) return <span className="shelf-book">{children}</span>
  return (
    <Link to={`/books/${item.isbn}`} state={{ book: toBook(item) }} className="shelf-book">
      {children}
    </Link>
  )
}

function ProfileSkeleton() {
  return (
    <div className="profile-page" aria-busy="true" aria-label="불러오는 중">
      <header className="profile-head">
        <Bone className="sk-avatar" style={{ width: 84, height: 84, borderRadius: 999 }} />
        <div className="profile-id" style={{ flex: 1 }}>
          <Bone className="sk-line" style={{ width: 180, height: 26 }} />
          <Bone className="sk-line sm" style={{ width: 140 }} />
          <Bone className="sk-line" style={{ width: 280 }} />
        </div>
      </header>
      <SkeletonCards count={4} masonry />
    </div>
  )
}
