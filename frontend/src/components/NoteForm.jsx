import { useState } from 'react'
import { CircleCheck, Globe, Lock } from 'lucide-react'
import BookSearchInput from './BookSearchInput.jsx'
import { createNote } from '../api.js'
import { today } from '../notes.js'

// 독서노트 쓰기 폼
// fixedBook 이 있으면 (책별 상세 화면) 책은 고정하고 검색창을 숨긴다.
export default function NoteForm({ fixedBook, onCreated, onUnauthorized }) {
  // 책 상세 화면에서 넘어왔다면 그 책이 미리 골라져 있다
  const [picked, setPicked] = useState(null) // 검색으로 고른 책
  const [title, setTitle] = useState('')
  const [readDate, setReadDate] = useState(today())
  const [page, setPage] = useState('')
  const [finished, setFinished] = useState(false) // '완독' 버튼
  const [publicNote, setPublicNote] = useState(false) // 공개 여부 (기본은 나만 보기)
  const [content, setContent] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    const book = fixedBook?.isbn ? fixedBook : picked
    const bookTitle = fixedBook ? fixedBook.title : picked ? picked.title : title.trim()
    if (!bookTitle) return setError('책을 골라 주세요.')
    if (!content.trim()) return setError('기록을 적어 주세요.')

    setSaving(true)
    setError('')
    try {
      const saved = await createNote({
        // 검색으로 고른 책이면 책 정보를 같이 보낸다 → 서버가 Book 으로 저장하고 연결
        book: book?.isbn
          ? {
              title: book.title,
              author: book.author,
              isbn: book.isbn,
              publisher: book.publisher,
              publishedDate: book.publishedDate,
              description: book.description,
              thumbnailUrl: book.thumbnailUrl,
            }
          : null,
        bookTitle,
        readDate,
        page: page === '' ? null : Number(page),
        finished,
        publicNote,
        content: content.trim(),
      })
      onCreated(saved)
      setContent('')
      setPage('')
      setFinished(false)
    } catch (err) {
      if (err.status === 401) onUnauthorized?.()
      else setError('저장하지 못했어요. 잠시 후 다시 시도해 주세요.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="note-form card" onSubmit={handleSubmit}>
      <h3>새 기록</h3>
      {!fixedBook && (
        <div className="field">
          <span>책</span>
          <BookSearchInput
            selected={picked}
            onSelect={(book) => {
              setPicked(book)
              if (!book) setTitle('')
            }}
            title={title}
            onTitleChange={setTitle}
          />
        </div>
      )}
      <div className="field-stack">
        <label className="field">
          <span>읽은 날짜</span>
          <input type="date" value={readDate} max={today()} onChange={(e) => setReadDate(e.target.value)} required />
        </label>
        <div className="field">
          <span>페이지 <small className="muted">(선택)</small></span>
          <div className="page-input">
            <input
              type="number"
              min="0"
              value={page}
              onChange={(e) => setPage(e.target.value)}
              placeholder={finished ? '다 읽었어요' : '몇 쪽까지'}
            />
            {/* 누르면 이 기록이 '완독' 기록이 된다 → 책이 완독 처리됨 */}
            <button
              type="button"
              className={`finish-toggle ${finished ? 'on' : ''}`}
              onClick={() => setFinished((v) => !v)}
              aria-pressed={finished}
            >
              <CircleCheck size={15} /> 완독
            </button>
          </div>
        </div>
      </div>
      <label className="field">
        <span>기록</span>
        <textarea
          rows={7}
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="마음에 남은 문장, 떠오른 생각, 오늘의 감상"
        />
      </label>
      {error && <p className="error">{error}</p>}
      <div className="form-bottom">
        <button
          type="button"
          className={`visibility ${publicNote ? 'on' : ''}`}
          onClick={() => setPublicNote((v) => !v)}
          aria-pressed={publicNote}
        >
          {publicNote ? <Globe size={14} /> : <Lock size={14} />}
          {publicNote ? '공개' : '나만 보기'}
        </button>
        <button className="btn btn-primary" disabled={saving}>
          {saving ? '저장하는 중…' : '기록 남기기'}
        </button>
      </div>
    </form>
  )
}
