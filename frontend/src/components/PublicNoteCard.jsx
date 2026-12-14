import { useCallback, useState } from 'react'
import { Link } from 'react-router-dom'
import { CircleCheck, MessageCircle } from 'lucide-react'
import BookCover from './BookCover.jsx'
import LikeButton from './LikeButton.jsx'
import ReportButton from './ReportButton.jsx'
import NoteSheet from './NoteSheet.jsx'
import { useAuth } from '../App.jsx'

// 닉네임마다 늘 같은 색의 동그라미 (글자 코드를 더해서 색을 고른다)
const AVATAR_COLORS = ['#fde68a', '#bbf7d0', '#bfdbfe', '#fbcfe8', '#ddd6fe', '#fed7aa', '#a5f3fc']
export function Avatar({ name, size = 28 }) {
  const sum = [...name].reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  return (
    <span className="pn-avatar" style={{ width: size, height: size, background: AVATAR_COLORS[sum % AVATAR_COLORS.length], fontSize: Math.max(12, Math.round(size * 0.42)) }}>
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

// '2026-12-14T11:41:29' → '방금', '5분 전', '3시간 전', 그보다 오래면 relativeDay 와 같게
export function timeAgo(dateTime) {
  const minutes = Math.floor((Date.now() - new Date(dateTime)) / 60000)
  if (minutes < 1) return '방금'
  if (minutes < 60) return `${minutes}분 전`
  if (minutes < 60 * 24) return `${Math.floor(minutes / 60)}시간 전`
  return relativeDay(dateTime.slice(0, 10))
}

const CLAMP = 140 // 이보다 긴 글은 접어 두고 "더 보기"

// 다른 사람이 공개한 독서노트 한 장 (둘러보기, 책 상세, 프로필에서 같이 쓴다)
// - showBook: 위에 책 정보를 보여줄지 (책 상세 화면에서는 이미 그 책이라 생략)
// - onFilterBook: 있으면 책을 눌렀을 때 그 책의 기록만 모아 보기, 없으면 책 상세로 이동
export default function PublicNoteCard({ note: initial, showBook = true, onFilterBook }) {
  const { user } = useAuth()
  const [note, setNote] = useState(initial) // 공감·댓글 수가 바뀌면 여기에 반영
  const [likeKey, setLikeKey] = useState(0) // 댓글 창에서 공감을 바꾸면 카드의 공감 버튼을 새로 그린다
  const [expanded, setExpanded] = useState(false)
  const [hidden, setHidden] = useState(false) // 신고하면 내 화면에서 바로 숨긴다
  const [sheetOpen, setSheetOpen] = useState(false)
  const book = { title: note.bookTitle, author: note.author, isbn: note.isbn, thumbnailUrl: note.thumbnailUrl }
  const long = note.content.length > CLAMP

  const closeSheet = useCallback(() => setSheetOpen(false), [])
  const onSheetLike = useCallback((like) => {
    setNote((n) => ({ ...n, ...like }))
    setLikeKey((k) => k + 1)
  }, [])
  const onCardLike = useCallback((like) => setNote((n) => ({ ...n, ...like })), [])
  const onCountChange = useCallback((commentCount) => setNote((n) => ({ ...n, commentCount })), [])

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

  if (hidden) return null

  // 카드 순서: 책 → 글 → 쓴 사람 + 공감·댓글. 표지가 맨 위에 있어서 무슨 책 이야기인지 먼저 보인다
  return (
    <article className="pn-card">
      {showBook && <div className="pn-top">{bookEl}</div>}

      <p className={`pn-text ${long && !expanded ? 'clamped' : ''}`}>{note.content}</p>
      {long && (
        <button type="button" className="pn-more" onClick={() => setExpanded((v) => !v)}>
          {expanded ? '접기' : '더 보기'}
        </button>
      )}

      <footer className="pn-foot">
        <span className="pn-who">
          {/* 닉네임을 누르면 그 독자의 프로필로 */}
          <Link to={`/users/${note.writerId}`} className="pn-writer">
            <Avatar name={note.writerNickname} size={24} />
            <b>{note.writerNickname}</b>
          </Link>
          {/* 날짜는 이 기록 하나만 보는 링크 (공유하기 좋게) */}
          <Link to={`/n/${note.id}`} className="pn-date">{relativeDay(note.readDate)}</Link>
          {note.finished ? (
            <span className="pn-tag done"><CircleCheck size={12} /> 완독</span>
          ) : (
            note.page != null && <span className="pn-tag">{note.page}쪽</span>
          )}
        </span>
        <span className="pn-actions">
          {/* 신고는 카드에 마우스를 올렸을 때만 보인다 (화면이 덜 복잡해 보이게) */}
          {user?.id !== note.writerId && (
            <span className="pn-report">
              <ReportButton targetType="NOTE" targetId={note.id} onReported={() => setHidden(true)} />
            </span>
          )}
          <button
            type="button"
            className="comment-btn"
            onClick={() => setSheetOpen(true)}
            aria-label={`댓글 ${note.commentCount ?? 0}개 보기`}
          >
            <MessageCircle size={15} />
            {note.commentCount > 0 && <span>{note.commentCount}</span>}
          </button>
          <LikeButton key={likeKey} note={note} onChange={onCardLike} />
        </span>
      </footer>

      <NoteSheet note={note} open={sheetOpen} onClose={closeSheet} onLikeChange={onSheetLike} onCountChange={onCountChange} />
    </article>
  )
}
