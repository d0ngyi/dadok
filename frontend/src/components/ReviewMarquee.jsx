import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Star } from 'lucide-react'
import { fetchRecentReviews } from '../api.js'
import BookCover from './BookCover.jsx'

// 메인 화면: 최근 리뷰가 3줄로 흘러가는 슬라이드
// 1줄 → 오른쪽, 2줄 → 왼쪽, 3줄 → 오른쪽. 마우스를 올리면 멈춘다.
const DIRECTIONS = ['right', 'left', 'right']
// 줄별 속도 (1 = 기본). 0.5 면 절반 속도 → 같은 거리를 가는 시간이 2배로 길어진다
// 세 줄이 서로 다른 속도로 흘러가야 단조롭지 않다
const SPEEDS = [1, 0.8, 0.5]
const MIN_PER_ROW = 6 // 리뷰가 적어도 화면이 비지 않도록 한 줄에 최소 이만큼 채운다

export default function ReviewMarquee() {
  const [reviews, setReviews] = useState([])

  useEffect(() => {
    fetchRecentReviews().then(setReviews).catch(() => setReviews([]))
  }, [])

  if (reviews.length === 0) return null

  // 리뷰를 3줄에 번갈아 나눈다 (리뷰가 적으면 줄마다 순서를 밀어서 전체를 쓴다)
  const rows = DIRECTIONS.map((_, rowIndex) => {
    let row =
      reviews.length >= 9
        ? reviews.filter((_, i) => i % 3 === rowIndex)
        : [...reviews.slice(rowIndex % reviews.length), ...reviews.slice(0, rowIndex % reviews.length)]
    while (row.length < MIN_PER_ROW) row = [...row, ...row]
    return row
  })

  return (
    <section className="marquee-section" aria-label="최근 리뷰">
      <h2 className="section-title">독자들의 최근 리뷰</h2>
      <div className="marquee">
        {rows.map((row, i) => (
          <div key={`${i}-${SPEEDS[i]}`} className={`marquee-row ${DIRECTIONS[i]}`} style={{ '--duration': `${(row.length * 6) / SPEEDS[i]}s` }}>
            {/* 같은 목록을 두 번 이어 붙여서 끊김 없이 반복되게 한다 */}
            <div className="marquee-track">
              {[...row, ...row].map((review, j) => (
                <MarqueeCard key={`${review.id}-${j}`} review={review} hidden={j >= row.length} />
              ))}
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}

function MarqueeCard({ review, hidden }) {
  const navigate = useNavigate()
  const book = review.book

  return (
    <button
      className="marquee-card"
      onClick={() => navigate(`/books/${book.isbn}`, { state: { book } })}
      aria-hidden={hidden} // 복제본은 화면 읽기 프로그램이 두 번 읽지 않게
      tabIndex={hidden ? -1 : 0}
    >
      <BookCover book={book} />
      <div className="marquee-body">
        <span className="marquee-rating">
          <Star size={13} /> {review.rating.toFixed(1)}
        </span>
        <p className="marquee-quote">{review.oneLineReview}</p>
        <span className="marquee-meta">
          {book.title} · {review.writerNickname}
        </span>
      </div>
    </button>
  )
}
