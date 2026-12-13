import { useNavigate } from 'react-router-dom'
import BookCover from './BookCover.jsx'

export default function BookCard({ book }) {
  const navigate = useNavigate()
  const year = book.publishedDate ? book.publishedDate.slice(0, 4) : null

  return (
    <button
      className="book-card"
      // 상세 페이지로 이동하면서 책 정보를 같이 넘긴다 (state)
      onClick={() => navigate(`/books/${book.isbn}`, { state: { book } })}
    >
      <BookCover book={book} />
      <div className="book-card-body">
        <h3>{book.title}</h3>
        <p className="muted">{book.author || '저자 미상'}</p>
        <p className="muted small">
          {book.publisher}
          {year && ` · ${year}`}
        </p>
      </div>
    </button>
  )
}
