import { useState } from 'react'
import { Loader2, Search, X } from 'lucide-react'
import { useBookSearch } from '../hooks.js'
import BookOptions from './BookOptions.jsx'

// 책 이름을 입력하면 카카오 책 검색 API로 후보를 보여 주는 입력창
// - 후보를 고르면 onSelect(book) : isbn, 표지까지 있는 책
// - 고르지 않고 그냥 적어도 됨 : onTitleChange(text) 로 제목만 전달
// - ↑↓ 로 후보 이동, Enter 로 선택, Esc 로 닫기
export default function BookSearchInput({ selected, onSelect, title, onTitleChange, placeholder = '책 이름으로 검색' }) {
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState(-1)
  const { results, loading } = useBookSearch(title, { enabled: !selected })

  const pick = (book) => {
    onSelect(book)
    setOpen(false)
    setActive(-1)
  }

  const handleKeyDown = (e) => {
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      setOpen(true)
      setActive((i) => Math.min(i + 1, results.length - 1))
    } else if (e.key === 'ArrowUp') {
      e.preventDefault()
      setActive((i) => Math.max(i - 1, -1))
    } else if (e.key === 'Enter') {
      // 폼이 제출되지 않도록 막고, 고른 후보가 있으면 선택
      e.preventDefault()
      if (open && active >= 0 && results[active]) pick(results[active])
    } else if (e.key === 'Escape') {
      setOpen(false)
    }
  }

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

  const showHint = open && !loading && title.trim().length >= 2 && results.length === 0

  return (
    <div className="book-search">
      <div className="book-search-input">
        <Search size={15} />
        <input
          value={title}
          onChange={(e) => {
            onTitleChange(e.target.value)
            setOpen(true)
            setActive(-1)
          }}
          onFocus={() => setOpen(true)}
          onBlur={() => setOpen(false)}
          onKeyDown={handleKeyDown}
          placeholder={placeholder}
          autoComplete="off"
        />
        {loading && <Loader2 size={15} className="spin" />}
      </div>

      {open && results.length > 0 && (
        <BookOptions results={results} active={active} onPick={pick} onHover={setActive} />
      )}
      {showHint && <p className="book-options-hint">검색 결과가 없어요. 이대로 적어도 추가할 수 있어요.</p>}
    </div>
  )
}
