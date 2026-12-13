import { useCallback, useMemo, useState } from 'react'
import { Highlighter, Shuffle } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useQuotes } from '../hooks.js'
import { bookKeyOf } from '../notes.js'
import QuoteForm from '../components/QuoteForm.jsx'
import QuoteCard, { quoteShareData } from '../components/QuoteCard.jsx'
import ShareCardModal from '../components/ShareCardModal.jsx'
import LoginRequired from '../components/LoginRequired.jsx'
import { SkeletonCards } from '../components/Skeleton.jsx'

// /quotes : 문장 수집 - 책에서 밑줄 긋고 싶었던 문장을 모아 보는 곳
export default function QuotesPage() {
  const { user, authChecked, setUser } = useAuth()
  const { quotes, error, add, remove } = useQuotes(user)
  const [bookKey, setBookKey] = useState(null) // 책 필터 (null = 전체)
  const [sharing, setSharing] = useState(null) // 공유 카드로 만들 문장
  const [pickSeed, setPickSeed] = useState(() => Math.random()) // "다시 꺼내 보는 문장" 고르기용
  const onUnauthorized = useCallback(() => setUser(null), [setUser])

  // 책별 개수 (필터 칩)
  const books = useMemo(() => {
    const map = new Map()
    for (const q of quotes ?? []) {
      const key = bookKeyOf(q)
      const entry = map.get(key) ?? { key, title: q.bookTitle, count: 0 }
      entry.count += 1
      map.set(key, entry)
    }
    return [...map.values()].sort((a, b) => b.count - a.count)
  }, [quotes])

  const shown = bookKey ? (quotes ?? []).filter((q) => bookKeyOf(q) === bookKey) : (quotes ?? [])
  // 문장이 3개 이상 모이면 그중 하나를 크게 꺼내 보여 준다 (셔플 버튼으로 바꾸기)
  const featured = !bookKey && quotes?.length >= 3 ? quotes[Math.floor(pickSeed * quotes.length)] : null

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="quotes-page">
      <header className="notes-head">
        <div>
          <h1>문장 수집</h1>
          <p className="muted">
            {quotes?.length ? `지금까지 ${quotes.length}개의 문장을 모았어요.` : '밑줄 긋고 싶었던 문장을 한곳에 모아 두세요.'}
          </p>
        </div>
      </header>

      <QuoteForm onSubmit={add} onUnauthorized={onUnauthorized} />

      {featured && (
        <section className="quote-featured">
          <div className="quote-featured-head">
            <span>다시 꺼내 보는 문장</span>
            <button className="link-btn" onClick={() => setPickSeed(Math.random())}>
              <Shuffle size={13} /> 다른 문장
            </button>
          </div>
          <blockquote>{featured.content}</blockquote>
          <p>
            『{featured.bookTitle}』{featured.page != null && ` · ${featured.page}쪽`}
          </p>
        </section>
      )}

      {books.length > 1 && (
        <div className="chip-row">
          <button className={`chip ${bookKey ? '' : 'on'}`} onClick={() => setBookKey(null)}>
            전체 <span>{quotes.length}</span>
          </button>
          {books.map((b) => (
            <button key={b.key} className={`chip ${bookKey === b.key ? 'on' : ''}`} onClick={() => setBookKey(b.key)}>
              {b.title} <span>{b.count}</span>
            </button>
          ))}
        </div>
      )}

      {error && <p className="center error">{error}</p>}
      {!quotes && !error && <SkeletonCards count={6} masonry />}
      {quotes?.length === 0 && (
        <div className="empty">
          <Highlighter size={28} />
          <p>아직 모은 문장이 없어요. 위에서 첫 문장을 모아 보세요.</p>
        </div>
      )}

      <div className="masonry">
        {shown.map((quote) => (
          <div key={quote.id} className="masonry-item">
            <QuoteCard quote={quote} onShare={setSharing} onDelete={remove} />
          </div>
        ))}
      </div>

      {sharing && <ShareCardModal data={quoteShareData(sharing, user.nickname)} onClose={() => setSharing(null)} />}
    </div>
  )
}
