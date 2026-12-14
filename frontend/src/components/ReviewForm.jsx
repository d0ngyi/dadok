import { useState } from 'react'
import StarRating from './StarRating.jsx'
import { createReview, updateReview } from '../api.js'
import { toast } from '../toast.js'

// 리뷰 쓰기 폼. editing(기존 리뷰)을 넘기면 수정 폼이 된다
export default function ReviewForm({ book, editing, onCreated, onCancel, onUnauthorized }) {
  const [rating, setRating] = useState(editing ? Math.round(editing.rating * 2) : 0)
  const [oneLineReview, setOneLineReview] = useState(editing?.oneLineReview ?? '')
  const [content, setContent] = useState(editing?.content ?? '')
  const [spoiler, setSpoiler] = useState(editing?.spoiler ?? false)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!rating) return setError('별점을 선택해 주세요.')
    if (!oneLineReview.trim()) return setError('한 줄 평을 적어 주세요.')

    setSubmitting(true)
    setError('')
    try {
      const body = {
        oneLineReview: oneLineReview.trim(),
        rating, // 1~10 (서버 저장 방식 그대로)
        content: content.trim() || null,
        spoiler,
      }
      const review = editing ? await updateReview(editing.id, body) : await createReview(book, body)
      toast(editing ? '리뷰를 수정했어요.' : '리뷰를 남겼어요.')
      onCreated(review)
      if (!editing) {
        setRating(0)
        setOneLineReview('')
        setContent('')
        setSpoiler(false)
      }
    } catch (err) {
      if (err.status === 401) onUnauthorized()
      // 400(입력 오류), 409(이미 리뷰 있음)는 서버가 보낸 메시지를 그대로 보여준다
      else if (err.status === 400 || err.status === 409) setError(err.message)
      else setError('리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="review-form card" onSubmit={handleSubmit}>
      <h3>{editing ? '리뷰 수정' : '이 책, 어떠셨나요?'}</h3>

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

      <div className="form-actions">
        {onCancel && (
          <button type="button" className="btn btn-ghost" onClick={onCancel}>취소</button>
        )}
        <button className="btn btn-primary" disabled={submitting}>
          {submitting ? '저장하는 중…' : editing ? '수정 완료' : '리뷰 등록'}
        </button>
      </div>
    </form>
  )
}
