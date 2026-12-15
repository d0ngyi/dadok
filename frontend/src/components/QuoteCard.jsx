import { Link } from 'react-router-dom'
import { Share2, Trash2 } from 'lucide-react'
import BookCover from './BookCover.jsx'
import { bookNotesPath } from '../notes.js'

// 모은 문장 한 장. showBook 이 false 면 (책별 화면) 아래 책 정보는 생략
export default function QuoteCard({ quote, onShare, onDelete, showBook = true }) {
  const book = { title: quote.bookTitle, isbn: quote.isbn, author: quote.author, thumbnailUrl: quote.thumbnailUrl }
  return (
    <figure className="quote-card card">
      <blockquote>{quote.content}</blockquote>
      <figcaption>
        {showBook ? (
          <Link to={bookNotesPath(quote)} state={{ book }} className="quote-book">
            <BookCover book={book} />
            <span>
              <b>{quote.bookTitle}</b>
              {quote.page != null && <small>{quote.page}쪽</small>}
            </span>
          </Link>
        ) : (
          <span className="quote-book">{quote.page != null && <small>{quote.page}쪽</small>}</span>
        )}
        <span className="quote-actions">
          <button className="icon-btn" onClick={() => onShare(quote)} aria-label="공유 카드 만들기" title="공유 카드">
            <Share2 size={15} />
          </button>
          <button className="icon-btn danger" onClick={() => onDelete(quote)} aria-label="삭제" title="삭제">
            <Trash2 size={15} />
          </button>
        </span>
      </figcaption>
    </figure>
  )
}

// 공유 카드에 넣을 데이터 (QuotesPage, NoteBookPage 가 같이 쓴다)
export function quoteShareData(quote, nickname) {
  return {
    label: '문장 수집',
    title: quote.bookTitle,
    author: quote.author,
    thumbnailUrl: quote.thumbnailUrl,
    quote: quote.content,
    quoteLines: 4,
    footer: [nickname, quote.page != null ? `${quote.page}쪽` : null].filter(Boolean).join(' · '),
  }
}
