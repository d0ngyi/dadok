import { Link } from 'react-router-dom'
import { CircleCheck } from 'lucide-react'
import BookCover from './BookCover.jsx'
import LikeButton from './LikeButton.jsx'
import CommentThread from './CommentThread.jsx'
import { Avatar, relativeDay } from './PublicNoteCard.jsx'

// 공개 기록 하나를 크게: 책 → 쓴 사람 → 글 전체 → 공감 → 댓글
// 댓글 창(NoteSheet)과 공유 링크 화면(/n/:id)에서 같이 쓴다
export default function NoteDetail({ note, onLikeChange, onCountChange, autoFocus }) {
  const book = { title: note.bookTitle, author: note.author, isbn: note.isbn, thumbnailUrl: note.thumbnailUrl }
  return (
    <article className="note-detail">
      {note.isbn ? (
        <Link to={`/books/${note.isbn}`} state={{ book }} className="nd-book">
          <BookCover book={book} />
          <span>
            <b>{note.bookTitle}</b>
            {note.author && <small>{note.author}</small>}
          </span>
        </Link>
      ) : (
        <div className="nd-book">
          <BookCover book={book} />
          <span><b>{note.bookTitle}</b></span>
        </div>
      )}

      <header className="nd-who">
        <Link to={`/users/${note.writerId}`} className="nd-writer">
          <Avatar name={note.writerNickname} size={36} />
          <span>
            <b>{note.writerNickname}</b>
            <small>
              {relativeDay(note.readDate)}의 기록
              {note.finished ? ' · 완독' : note.page != null ? ` · ${note.page}쪽까지` : ''}
            </small>
          </span>
        </Link>
        {note.finished && <span className="pn-tag done"><CircleCheck size={12} /> 완독</span>}
      </header>

      <p className="nd-text">{note.content}</p>

      <div className="nd-actions">
        <LikeButton note={note} onChange={onLikeChange} />
      </div>

      <CommentThread noteId={note.id} onCountChange={onCountChange} autoFocus={autoFocus} />
    </article>
  )
}
