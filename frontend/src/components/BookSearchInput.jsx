import { useEffect, useRef, useState } from 'react'
import { Loader2, Search, X } from 'lucide-react'
import { searchBooks } from '../api.js'

// 책 이름을 입력하면 카카오 책 검색 API로 후보를 보여 주는 입력창
// - 후보를 고르면 onSelect(book) : isbn, 표지까지 있는 책
// - 고르지 않고 그냥 적어도 됨 : onTitleChange(text) 로 제목만 전달
export default function BookSearchInput({ selected, onSelect, title, onTitleChange }) {
  const [results, setResults] = useState([])
  const [open, setOpen] = useState(false)
  const [loading, setLoading] = useState(false)
  const boxRef = useRef(null)

  // 입력이 멈추고 0.3초 뒤에 검색 (글자 하나마다 API를 부르지 않도록 = debounce)
  useEffect(() => {
    const query = title.trim()
    if (selected || query.length < 2) {
      setResults([])
      return
    }
    setLoading(true)
    const timer = setTimeout(() => {
      searchBooks(query)
        .then((books) => setResults(books.slice(0, 6)))
        .catch(() => setResults([]))
        .finally(() => setLoading(false))
    }, 300)
    return () => clearTimeout(timer) // 다음 글자가 들어오면 이전 예약은 취소
  }, [title, selected])

  // 바깥을 클릭하면 후보 목록 닫기
  useEffect(() => {
    const close = (e) => boxRef.current && !boxRef.current.contains(e.target) && setOpen(false)
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [])

  // 책을 고른 상태: 표지와 제목을 보여 주고, X 로 취소
  if (selected) {
    return (
      <div className="picked-book">
        {selected.thumbnailUrl ? <img src={selected.thumbnailUrl} alt="" /> : <div className="picked-blank" />}
        <div>
          <b>{selected.title}</b>
          <span>{selected.author}</span>
        </div>
        <button type="button" className="icon-btn show" onClick={() => onSelect(null)} aria-label="다시 고르기">
          <X size={15} />
        </button>
      </div>
    )
  }

  return (
    <div className="book-search" ref={boxRef}>
      <div className="book-search-input">
        <Search size={15} />
        <input
          value={title}
          onChange={(e) => {
            onTitleChange(e.target.value)
            setOpen(true)
          }}
          onFocus={() => setOpen(true)}
          placeholder="책 이름으로 검색"
        />
        {loading && <Loader2 size={15} className="spin" />}
      </div>

      {open && results.length > 0 && (
        <ul className="book-options">
          {results.map((book) => (
            <li key={book.isbn}>
              <button
                type="button"
                onClick={() => {
                  onSelect(book)
                  setOpen(false)
                }}
              >
                {book.thumbnailUrl ? <img src={book.thumbnailUrl} alt="" /> : <div className="picked-blank" />}
                <div>
                  <b>{book.title}</b>
                  <span>{[book.author, book.publisher].filter(Boolean).join(' · ')}</span>
                </div>
              </button>
            </li>
          ))}
        </ul>
      )}
      {open && !loading && title.trim().length >= 2 && results.length === 0 && (
        <p className="book-options-hint">검색 결과가 없어요. 이대로 적어도 저장할 수 있어요.</p>
      )}
    </div>
  )
}
