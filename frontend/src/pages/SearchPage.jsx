import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Search } from 'lucide-react'
import BookCard from '../components/BookCard.jsx'
import { searchBooks } from '../api.js'

export default function SearchPage() {
  // 검색어를 주소(?q=)에 저장해 두면, 상세 페이지에서 뒤로 가기 했을 때 결과가 유지된다.
  const [params, setParams] = useSearchParams()
  const query = params.get('q') ?? ''
  const [input, setInput] = useState(query)
  const [books, setBooks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!query) {
      setBooks([])
      return
    }
    setLoading(true)
    setError('')
    searchBooks(query)
      .then(setBooks)
      .catch(() => setError('검색 중 문제가 생겼어요. 백엔드 서버(8080)가 켜져 있는지 확인해 주세요.'))
      .finally(() => setLoading(false))
  }, [query])

  const handleSubmit = (e) => {
    e.preventDefault()
    if (input.trim()) setParams({ q: input.trim() })
  }

  return (
    <>
      <section className="hero">
        <span className="eyebrow">책을 읽고, 나누고, 다독이다</span>
        <h1>오늘은 어떤 책을<br />펼쳐볼까요?</h1>
        <p className="muted">읽은 책을 찾아 한 줄 평과 별점을 남겨 보세요.</p>
        <form className="search-bar" onSubmit={handleSubmit}>
          <Search size={18} />
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="책 제목, 저자, 출판사로 검색"
            autoFocus
          />
          <button className="btn btn-primary">찾기</button>
        </form>
      </section>

      {loading && <p className="center muted">검색하는 중…</p>}
      {error && <p className="center error">{error}</p>}
      {!loading && !error && query && books.length === 0 && (
        <p className="center muted">“{query}”에 해당하는 책을 찾지 못했어요.</p>
      )}

      {books.length > 0 && (
        <section>
          <h2 className="section-title">
            “{query}” 검색 결과 <span className="count">{books.length}</span>
          </h2>
          <div className="book-grid">
            {books.map((book) => (
              <BookCard key={book.isbn} book={book} />
            ))}
          </div>
        </section>
      )}
    </>
  )
}
