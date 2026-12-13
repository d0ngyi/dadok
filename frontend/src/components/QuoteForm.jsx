import { useState } from 'react'
import { Highlighter } from 'lucide-react'
import BookSearchInput from './BookSearchInput.jsx'

const MAX = 300 // 서버(Quote.MAX_LENGTH)와 같은 값

// 문장 모으기 폼. fixedBook 이 있으면 (책별 기록 화면) 책은 고정하고 검색창을 숨긴다.
// onSubmit(body) 는 Promise 를 돌려주고, 실패하면 에러를 던진다 (useQuotes 의 add)
export default function QuoteForm({ fixedBook, onSubmit, onUnauthorized, compact = false }) {
  const [picked, setPicked] = useState(null)
  const [title, setTitle] = useState('')
  const [content, setContent] = useState('')
  const [page, setPage] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    const book = fixedBook?.isbn ? fixedBook : picked
    const bookTitle = fixedBook ? fixedBook.title : picked ? picked.title : title.trim()
    if (!bookTitle) return setError('어떤 책의 문장인지 골라 주세요.')
    if (!content.trim()) return setError('모을 문장을 적어 주세요.')

    setSaving(true)
    setError('')
    try {
      await onSubmit({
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
        content: content.trim(),
        page: page === '' ? null : Number(page),
      })
      // 같은 책에서 이어서 모으는 경우가 많아서 책은 그대로 두고 문장만 비운다
      setContent('')
      setPage('')
    } catch (err) {
      if (err.status === 401) onUnauthorized?.()
      else setError(err.message || '저장하지 못했어요.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className={`quote-form card ${compact ? 'compact' : ''}`} onSubmit={handleSubmit}>
      {!fixedBook && (
        <BookSearchInput
          selected={picked}
          onSelect={(book) => {
            setPicked(book)
            if (!book) setTitle('')
          }}
          title={title}
          onTitleChange={setTitle}
          placeholder="책 이름으로 검색해서 골라 주세요"
        />
      )}
      <div className="quote-input">
        <textarea
          rows={compact ? 2 : 3}
          maxLength={MAX}
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="밑줄 긋고 싶었던 문장을 옮겨 적어 보세요"
        />
        <span className="quote-count">{content.length}/{MAX}</span>
      </div>
      {error && <p className="error">{error}</p>}
      <div className="quote-form-bottom">
        <input
          type="number"
          min="0"
          className="quote-page"
          value={page}
          onChange={(e) => setPage(e.target.value)}
          placeholder="쪽 (선택)"
          aria-label="페이지"
        />
        <button className="btn btn-primary" disabled={saving}>
          <Highlighter size={15} /> {saving ? '모으는 중…' : '문장 모으기'}
        </button>
      </div>
    </form>
  )
}
