import { useState } from 'react'
import { Quote } from 'lucide-react'
import StarRating from './StarRating.jsx'

export default function ReviewCard({ review }) {
  const [revealed, setRevealed] = useState(!review.spoiler)
  const date = new Date(review.createdAt).toLocaleDateString('ko-KR')

  return (
    <article className="review-card card">
      <header className="review-head">
        <StarRating value={Math.round(review.rating * 2)} size={18} />
        <span className="muted small">
          {review.writerNickname} · {date}
        </span>
      </header>

      <p className="one-line">
        <Quote size={16} className="quote-icon" />
        {review.oneLineReview}
      </p>

      {review.content &&
        (revealed ? (
          <p className="review-content">{review.content}</p>
        ) : (
          <button className="spoiler" onClick={() => setRevealed(true)}>
            스포일러가 포함된 리뷰예요. 눌러서 보기
          </button>
        ))}
    </article>
  )
}
