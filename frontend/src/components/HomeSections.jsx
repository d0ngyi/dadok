import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { motion } from 'motion/react'
import { ArrowRight, BarChart3, BookOpen, Heart, Highlighter, MessagesSquare, NotebookPen, Quote } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { fetchFeed, fetchHighlights } from '../api.js'
import { useShelf } from '../hooks.js'
import { bookNotesPath } from '../notes.js'
import BookCover from './BookCover.jsx'
import PublicNoteCard, { Avatar, relativeDay } from './PublicNoteCard.jsx'

// 메인 화면 아래쪽 섹션들. 하이라이트(인기 책, 오늘의 기록)는 한 번만 불러와서 나눠 쓴다
export function useHighlights() {
  const [data, setData] = useState(null)
  useEffect(() => {
    fetchHighlights().then(setData).catch(() => setData(null))
  }, [])
  return data
}

// 첫 화면 오른쪽: 요즘 많이 기록되는 책 표지를 부채꼴로 겹쳐 놓은 그림
export function HeroCovers({ books }) {
  const navigate = useNavigate()
  const picks = books.slice(0, 5)
  if (picks.length < 3) return null
  // 가운데 책이 가장 앞, 양옆으로 갈수록 뒤로 + 기울어짐
  const layout = [
    { x: -150, r: -14, z: 1, y: 30 },
    { x: -78, r: -7, z: 2, y: 10 },
    { x: 0, r: 0, z: 3, y: 0 },
    { x: 78, r: 7, z: 2, y: 10 },
    { x: 150, r: 14, z: 1, y: 30 },
  ]
  const order = picks.length === 5 ? [3, 1, 0, 2, 4] : [1, 0, 2]
  const slots = picks.length === 5 ? layout : layout.slice(1, 4)
  return (
    <div className="hero-covers" aria-hidden="true">
      {order.map((bookIndex, slot) => {
        const book = picks[bookIndex]
        const { x, r, z, y } = slots[slot]
        return (
          <motion.button
            key={book.isbn}
            type="button"
            tabIndex={-1}
            className="hero-cover"
            style={{ zIndex: z }}
            initial={{ opacity: 0, x: 0, y: 40, rotate: 0 }}
            animate={{ opacity: 1, x, y, rotate: r }}
            whileHover={{ y: y - 14, rotate: r * 0.6, transition: { duration: 0.2 } }}
            transition={{ type: 'spring', stiffness: 120, damping: 16, delay: 0.1 + slot * 0.06 }}
            onClick={() => navigate(`/books/${book.isbn}`, { state: { book } })}
          >
            <BookCover book={book} />
          </motion.button>
        )
      })}
    </div>
  )
}

// 섹션 제목 + 오른쪽 "더 보기" 링크
function SectionHead({ icon: Icon, title, desc, to, more = '더 보기' }) {
  return (
    <div className="home-head">
      <div>
        <h2><Icon size={18} /> {title}</h2>
        {desc && <p>{desc}</p>}
      </div>
      {to && (
        <Link to={to} className="link-btn">
          {more} <ArrowRight size={14} />
        </Link>
      )}
    </div>
  )
}

// 요즘 공감 많은 기록: 독자들의 기록 카드 6장 (인기 책 표지는 이미 첫 화면 그림에 있어서 기록 쪽을 보여 준다)
export function PopularNotes({ excludeId }) {
  const [notes, setNotes] = useState(null)
  useEffect(() => {
    fetchFeed('popular', null, 0, 7)
      .then((res) => setNotes(res.items))
      .catch(() => setNotes([]))
  }, [])
  const list = (notes ?? []).filter((n) => n.id !== excludeId).slice(0, 6)
  if (list.length < 3) return null
  return (
    <section className="home-section">
      <SectionHead icon={Heart} title="요즘 공감 많은 기록" desc="다른 독자들이 마음을 보낸 기록이에요. 댓글로 이야기를 이어 보세요." to="/feed" more="둘러보기" />
      <div className="masonry home-notes">
        {list.map((note) => (
          <div key={note.id} className="masonry-item">
            <PublicNoteCard note={note} />
          </div>
        ))}
      </div>
    </section>
  )
}

// 오늘의 한 페이지: 공개 기록 하나를 크게 인용
export function FeaturedPage({ note }) {
  if (!note) return null
  const book = { title: note.bookTitle, author: note.author, isbn: note.isbn, thumbnailUrl: note.thumbnailUrl }
  return (
    <section className="home-section">
      <figure className="featured-page">
        <Quote size={28} className="featured-mark" />
        <blockquote>{note.content}</blockquote>
        <figcaption>
          <span className="featured-who">
            <Avatar name={note.writerNickname} size={28} />
            <span>
              <b>{note.writerNickname}</b>
              <small>{relativeDay(note.readDate)}의 기록</small>
            </span>
          </span>
          {note.isbn ? (
            <Link to={`/books/${note.isbn}`} state={{ book }} className="featured-book">
              <BookCover book={book} />
              <span>
                <b>{note.bookTitle}</b>
                {note.author && <small>{note.author}</small>}
              </span>
            </Link>
          ) : null}
        </figcaption>
      </figure>
    </section>
  )
}

// 로그인한 사람: 읽고 있는 책 이어서 기록하기
export function ContinueReading() {
  const { user } = useAuth()
  const { shelf } = useShelf(user)
  const reading = shelf.filter((s) => s.status === 'READING').slice(0, 6)
  if (!user || reading.length === 0) return null
  return (
    <section className="home-section">
      <SectionHead icon={BookOpen} title={`${user.nickname} 님이 읽고 있는 책`} desc="오늘 읽은 만큼 이어서 기록해 보세요." to="/notes" more="내 책장" />
      <div className="continue-row">
        {reading.map((s) => {
          const book = { title: s.bookTitle, author: s.author, isbn: s.isbn, thumbnailUrl: s.thumbnailUrl }
          return (
            <Link key={s.id} to={bookNotesPath(s)} className="continue-card">
              <BookCover book={book} />
              <span>
                <b>{s.bookTitle}</b>
                <small>{s.author || '읽는 중'}</small>
                <em><NotebookPen size={13} /> 기록하기</em>
              </span>
            </Link>
          )
        })}
      </div>
    </section>
  )
}

// 로그인 안 한 사람: 무엇을 할 수 있는지 + 시작하기
export function Features() {
  const { user } = useAuth()
  if (user) return null
  const items = [
    [NotebookPen, '읽은 만큼 기록', '날짜와 쪽수, 그날의 생각을 남기면 책별로 차곡차곡 모여요.'],
    [Highlighter, '마음에 남은 문장', '밑줄 긋고 싶었던 문장을 모아 두고 언제든 다시 꺼내 봐요.'],
    [BarChart3, '나의 독서 통계', '연간 목표, 연속 기록, 독서 잔디로 독서 습관을 확인해요.'],
    [MessagesSquare, '함께 읽는 즐거움', '마음에 드는 독자를 팔로우하고, 기록에 공감과 댓글을 남겨요.'],
  ]
  return (
    <section className="home-section">
      <div className="features">
        {items.map(([Icon, title, desc]) => (
          <div key={title} className="feature">
            <span className="feature-icon"><Icon size={20} /></span>
            <b>{title}</b>
            <p>{desc}</p>
          </div>
        ))}
      </div>
      <div className="home-cta">
        <div>
          <b>오늘부터 한 페이지씩</b>
          <p>가입은 30초, 카카오로도 바로 시작할 수 있어요.</p>
        </div>
        <Link to="/login" className="btn btn-primary">무료로 시작하기 <ArrowRight size={15} /></Link>
      </div>
    </section>
  )
}
