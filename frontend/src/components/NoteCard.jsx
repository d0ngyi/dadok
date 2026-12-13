import { BookMarked, CalendarDays, CircleCheck, Trash2 } from 'lucide-react'

// 노트 한 장. showTitle 이 false 면 (책별 화면) 책 이름은 생략
export default function NoteCard({ note, onDelete, showTitle = true }) {
  return (
    <article className="note-card card">
      <header>
        {showTitle ? <h3>{note.bookTitle}</h3> : <span />}
        <button className="icon-btn" onClick={() => onDelete(note.id)} aria-label="삭제">
          <Trash2 size={15} />
        </button>
      </header>
      <div className="note-meta">
        <span><CalendarDays size={13} /> {note.readDate.replaceAll('-', '.')}</span>
        {note.page != null && <span><BookMarked size={13} /> {note.page}쪽</span>}
        {note.finished && <span className="finished-chip"><CircleCheck size={13} /> 완독</span>}
      </div>
      <p className="note-content">{note.content}</p>
    </article>
  )
}
