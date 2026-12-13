import { useState } from 'react'
import StarRating from './StarRating.jsx'
import { createReview } from '../api.js'

export default function ReviewForm({ book, onCreated, onUnauthorized }) {
  const [rating, setRating] = useState(0)
  const [oneLineReview, setOneLineReview] = useState('')
  const [content, setContent] = useState('')
  const [spoiler, setSpoiler] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!rating) return setError('별점을 선택해 주세요.')
    if (!oneLineReview.trim()) return setError('한 줄 평을 적어 주세요.')

    setSubmitting(true)
    setError('')
    try {
      const review = await createReview(book, {
        oneLineReview: oneLineReview.trim(),
        rating, // 1~10 (서버 저장 방식 그대로)
        content: content.trim() || null,
        spoiler,
      })
      onCreated(review)
      setRating(0)
      setOneLineReview('')
      setContent('')
      setSpoiler(false)
    } catch (err) {
      if (err.status === 401) onUnauthorized()
      else setError('리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="review-form card" onSubmit={handleSubmit}>
      <h3>이 책, 어떠셨나요?</h3>

      <label className="field">
        <span>별점</span>
        <StarRating value={rating} onChange={setRating} />
      </label>

      <label className="field">
        <span>한 줄 평</span>
        <input
          value={oneLineReview}
          onChange={(e) => setOneLineReview(e.target.value)}
          maxLength={100}
          placeholder="책을 덮고 처음 떠오른 문장을 적어 주세요"
        />
      </label>

      <label className="field">
        <span>리뷰 <small className="muted">(선택)</small></span>
        <textarea
          value={content}
          onChange={(e) => setContent(e.target.value)}
          rows={6}
          placeholder="인상 깊었던 장면, 마음에 남은 구절을 자유롭게 남겨 주세요"
        />
      </label>

      <label className="checkbox">
        <input type="checkbox" checked={spoiler} onChange={(e) => setSpoiler(e.target.checked)} />
        스포일러가 포함되어 있어요
      </label>

      {error && <p className="error">{error}</p>}

      <button className="btn btn-primary" disabled={submitting}>
        {submitting ? '저장하는 중…' : '리뷰 등록'}
      </button>
    </form>
  )
}
