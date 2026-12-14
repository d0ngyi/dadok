import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Search } from 'lucide-react'
import BookCard from '../components/BookCard.jsx'
import { searchBooks } from '../api.js'
import { useBookSearch } from '../hooks.js'
import BookOptions from '../components/BookOptions.jsx'
import ReviewMarquee from '../components/ReviewMarquee.jsx'
import { SkeletonBooks } from '../components/Skeleton.jsx'
import { ContinueReading, FeaturedPage, Features, HeroCovers, PopularNotes, useHighlights } from '../components/HomeSections.jsx'

export default function SearchPage() {
  // 검색어를 주소(?q=)에 저장해 두면, 상세 페이지에서 뒤로 가기 했을 때 결과가 유지된다.
  const [params, setParams] = useSearchParams()
  const query = params.get('q') ?? ''
  const [input, setInput] = useState(query)
  const [books, setBooks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()
  const highlights = useHighlights() // 인기 책, 오늘의 기록 (첫 화면 그림과 아래 섹션에 쓴다)
  const trending = highlights?.trendingBooks ?? []
  const showCovers = !query && trending.length >= 3

  // 자동완성: 입력하는 동안 후보 미리 보기 (검색 결과가 이미 나온 같은 검색어는 생략)
  const [suggestOpen, setSuggestOpen] = useState(false)
  const [active, setActive] = useState(-1)
  const { results: suggestions } = useBookSearch(input, { enabled: suggestOpen && input.trim() !== query })

  // 후보를 고르면 바로 책 상세로
  const openBook = (book) => {
    setSuggestOpen(false)
    navigate(`/books/${book.isbn}`, { state: { book } })
  }

  const handleKeyDown = (e) => {
    if (!suggestOpen || suggestions.length === 0) return
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      setActive((i) => Math.min(i + 1, suggestions.length - 1))
    } else if (e.key === 'ArrowUp') {
      e.preventDefault()
      setActive((i) => Math.max(i - 1, -1))
    } else if (e.key === 'Enter' && active >= 0) {
      e.preventDefault()
      openBook(suggestions[active])
    } else if (e.key === 'Escape') {
      setSuggestOpen(false)
    }
  }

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
    setSuggestOpen(false)
    if (input.trim()) setParams({ q: input.trim() })
  }

  return (
    <>
      <section className={`hero ${showCovers ? 'hero-split' : ''}`}>
        <div className="hero-copy">
        <span className="eyebrow">책을 읽고, 나누고, 다독이다</span>
        <h1>오늘은 어떤 책을<br />펼쳐볼까요?</h1>
        <p className="muted">읽은 책을 찾아 한 줄 평과 별점을 남겨 보세요.</p>
        <div className="search-wrap">
          <form className="search-bar" onSubmit={handleSubmit}>
            <Search size={18} />
            <input
              value={input}
              onChange={(e) => {
                setInput(e.target.value)
                setSuggestOpen(true)
                setActive(-1)
              }}
              onFocus={() => setSuggestOpen(true)}
              onBlur={() => setSuggestOpen(false)}
              onKeyDown={handleKeyDown}
              placeholder="책 제목, 저자, 출판사로 검색"
              autoComplete="off"
              autoFocus
            />
            <button className="btn btn-primary">찾기</button>
          </form>
          {suggestOpen && suggestions.length > 0 && (
            <BookOptions results={suggestions} active={active} onPick={openBook} onHover={setActive} />
          )}
        </div>
        </div>
        {showCovers && <HeroCovers books={trending} />}
      </section>

      {/* 검색하기 전: 최근 리뷰 슬라이드 → 읽고 있는 책 → 오늘의 한 페이지 → 공감 많은 기록 → (처음 온 사람) 소개 */}
      {!query && (
        <>
          <ReviewMarquee />
          <ContinueReading />
          <FeaturedPage note={highlights?.todayNote} />
          <PopularNotes excludeId={highlights?.todayNote?.id} />
          <Features />
        </>
      )}

      {loading && <SkeletonBooks count={10} />}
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
