import { useState } from 'react'
import { Link } from 'react-router-dom'
import { CircleCheck } from 'lucide-react'
import BookCover from './BookCover.jsx'
import LikeButton from './LikeButton.jsx'

// 닉네임마다 늘 같은 색의 동그라미 (글자 코드를 더해서 색을 고른다)
const AVATAR_COLORS = ['#fde68a', '#bbf7d0', '#bfdbfe', '#fbcfe8', '#ddd6fe', '#fed7aa', '#a5f3fc']
export function Avatar({ name, size = 28 }) {
  const sum = [...name].reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  return (
    <span className="pn-avatar" style={{ width: size, height: size, background: AVATAR_COLORS[sum % AVATAR_COLORS.length] }}>
      {name.slice(0, 1)}
    </span>
  )
}

// '2026-12-13' → '오늘', '어제', '3일 전', 그보다 오래면 '12.01'
export function relativeDay(date) {
  const days = Math.round((new Date().setHours(0, 0, 0, 0) - new Date(date + 'T00:00:00')) / 86400000)
  if (days <= 0) return '오늘'
  if (days === 1) return '어제'
  if (days < 7) return `${days}일 전`
  return date.slice(5).replace('-', '.')
}

const CLAMP = 140 // 이보다 긴 글은 접어 두고 "더 보기"

// 다른 사람이 공개한 독서노트 한 장 (둘러보기, 책 상세에서 같이 쓴다)
// - showBook: 아래에 책 정보를 보여줄지 (책 상세 화면에서는 이미 그 책이라 생략)
// - onFilterBook: 있으면 책을 눌렀을 때 그 책의 기록만 모아 보기, 없으면 책 상세로 이동
export default function PublicNoteCard({ note, showBook = true, onFilterBook }) {
  const [expanded, setExpanded] = useState(false)
  const book = { title: note.bookTitle, author: note.author, isbn: note.isbn, thumbnailUrl: note.thumbnailUrl }
  const long = note.content.length > CLAMP

  const bookInner = (
    <>
      <BookCover book={book} />
      <span>
        <b>{note.bookTitle}</b>
        {note.author && <small>{note.author}</small>}
      </span>
    </>
  )
  const bookEl = onFilterBook ? (
    <button type="button" className="pn-book" onClick={() => onFilterBook(book)} title="이 책의 기록만 보기">
      {bookInner}
    </button>
  ) : note.isbn ? (
    <Link to={`/books/${note.isbn}`} state={{ book }} className="pn-book">{bookInner}</Link>
  ) : (
    <div className="pn-book">{bookInner}</div>
  )

  return (
    <article className="pn-card">
      <header className="pn-head">
        <Avatar name={note.writerNickname} />
        <b>{note.writerNickname}</b>
        <span className="pn-date">{relativeDay(note.readDate)}</span>
        {note.finished ? (
          <span className="pn-tag done"><CircleCheck size={12} /> 완독</span>
        ) : (
          note.page != null && <span className="pn-tag">{note.page}쪽</span>
        )}
      </header>

      <p className={`pn-text ${long && !expanded ? 'clamped' : ''}`}>{note.content}</p>
      {long && (
        <button type="button" className="pn-more" onClick={() => setExpanded((v) => !v)}>
          {expanded ? '접기' : '더 보기'}
        </button>
      )}

      <footer className="pn-foot">
        {showBook ? bookEl : <span />}
        <LikeButton note={note} />
      </footer>
    </article>
  )
}
