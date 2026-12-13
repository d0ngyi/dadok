import { useState } from 'react'
import { BookMarked, CalendarDays, CircleCheck, Globe, Lock, Pencil, Trash2 } from 'lucide-react'
import { today } from '../notes.js'

// 노트 한 장. showTitle 이 false 면 (책별 화면) 책 이름은 생략
// onToggleVisibility 가 있으면 공개/비공개 버튼, onUpdate 가 있으면 수정 버튼을 보여준다
export default function NoteCard({ note, onDelete, onUpdate, onToggleVisibility, showTitle = true }) {
  const [editing, setEditing] = useState(false)
  const [readDate, setReadDate] = useState(note.readDate)
  const [page, setPage] = useState(note.page ?? '')
  const [content, setContent] = useState(note.content)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  const startEdit = () => {
    setReadDate(note.readDate)
    setPage(note.page ?? '')
    setContent(note.content)
    setError('')
    setEditing(true)
  }

  const save = async (e) => {
    e.preventDefault()
    if (!content.trim()) return setError('기록 내용을 적어 주세요.')
    setSaving(true)
    setError('')
    try {
      await onUpdate(note.id, { readDate, page: page === '' ? null : Number(page), content: content.trim() })
      setEditing(false)
    } catch (err) {
      setError(err.message || '수정하지 못했어요.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <article className="note-card card">
      <header>
        {showTitle ? <h3>{note.bookTitle}</h3> : <span />}
        {!editing && (
          <div className="note-actions">
            {onToggleVisibility && (
              <button
                className={`visibility ${note.publicNote ? 'on' : ''}`}
                onClick={() => onToggleVisibility(note)}
                title={note.publicNote ? '누르면 나만 보기로 바뀌어요' : '누르면 공개로 바뀌어요'}
              >
                {note.publicNote ? <Globe size={13} /> : <Lock size={13} />}
                {note.publicNote ? '공개' : '나만 보기'}
              </button>
            )}
            {onUpdate && (
              <button className="icon-btn" onClick={startEdit} aria-label="수정">
                <Pencil size={15} />
              </button>
            )}
            <button className="icon-btn danger" onClick={() => onDelete(note.id)} aria-label="삭제">
              <Trash2 size={15} />
            </button>
          </div>
        )}
      </header>

      {editing ? (
        <form className="note-edit" onSubmit={save}>
          <div className="note-edit-row">
            <label>
              읽은 날짜
              <input type="date" value={readDate} max={today()} onChange={(e) => setReadDate(e.target.value)} required />
            </label>
            <label>
              페이지
              <input type="number" min="1" value={page} placeholder="선택" onChange={(e) => setPage(e.target.value)} />
            </label>
          </div>
          <textarea rows={4} maxLength={2000} value={content} onChange={(e) => setContent(e.target.value)} />
          {error && <p className="error">{error}</p>}
          <div className="form-actions">
            <button type="button" className="btn btn-ghost" onClick={() => setEditing(false)} disabled={saving}>
              취소
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? '저장 중…' : '저장'}
            </button>
          </div>
        </form>
      ) : (
        <>
          <div className="note-meta">
            <span><CalendarDays size={13} /> {note.readDate.replaceAll('-', '.')}</span>
            {note.page != null && <span><BookMarked size={13} /> {note.page}쪽</span>}
            {note.finished && <span className="finished-chip"><CircleCheck size={13} /> 완독</span>}
          </div>
          <p className="note-content">{note.content}</p>
        </>
      )}
    </article>
  )
}
