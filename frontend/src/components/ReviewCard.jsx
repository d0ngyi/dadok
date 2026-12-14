import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Pencil, Quote, Share2, Trash2 } from 'lucide-react'
import StarRating from './StarRating.jsx'
import ShareCardModal from './ShareCardModal.jsx'
import ReviewForm from './ReviewForm.jsx'
import { deleteReview } from '../api.js'
import { deleteWithUndo } from '../toast.js'
import ReportButton from './ReportButton.jsx'

// 리뷰 한 개. book 을 넘기면 공유 카드에 표지/저자가 들어간다.
// isMine: 내가 쓴 리뷰면 공유 / 수정 / 삭제 버튼
// onChanged: 수정·삭제 뒤에 목록을 다시 불러오도록 부모에게 알림
export default function ReviewCard({ review, book, isMine = false, onChanged }) {
  const [revealed, setRevealed] = useState(!review.spoiler)
  const [sharing, setSharing] = useState(false)
  const [editing, setEditing] = useState(false)
  const [hidden, setHidden] = useState(false) // 지우고 5초 동안은 숨겨만 둔다 (되돌리기 가능)

  const handleDelete = () =>
    deleteWithUndo({
      message: '리뷰를 지웠어요.',
      hide: () => setHidden(true),
      restore: () => setHidden(false),
      commit: () => deleteReview(review.id).then(() => onChanged?.()),
    })

  if (hidden) return null

  // 수정 중이면 카드 대신 폼을 보여준다
  if (editing) {
    return (
      <ReviewForm
        book={book}
        editing={review}
        onCreated={() => {
          setEditing(false)
          onChanged?.()
        }}
        onCancel={() => setEditing(false)}
        onUnauthorized={() => setEditing(false)}
      />
    )
  }
  const date = new Date(review.createdAt).toLocaleDateString('ko-KR')

  return (
    <article className="review-card card">
      <header className="review-head">
        <StarRating value={Math.round(review.rating * 2)} size={18} />
        <span className="review-head-right">
          <span className="muted small">
            {/* 닉네임을 누르면 그 독자의 프로필로 */}
            <Link to={`/users/${review.writerId}`} className="review-writer">{review.writerNickname}</Link> · {date}
          </span>
          {isMine && (
            <>
              <button className="icon-btn show" onClick={() => setSharing(true)} aria-label="공유 카드 만들기" title="공유 카드">
                <Share2 size={15} />
              </button>
              <button className="icon-btn show" onClick={() => setEditing(true)} aria-label="수정" title="수정">
                <Pencil size={15} />
              </button>
              <button className="icon-btn show danger" onClick={handleDelete} aria-label="삭제" title="삭제">
                <Trash2 size={15} />
              </button>
            </>
          )}
          {!isMine && <ReportButton targetType="REVIEW" targetId={review.id} onReported={() => setHidden(true)} />}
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

      {sharing && (
        <ShareCardModal
          data={{
            label: '한 줄 평',
            title: review.bookTitle,
            author: book?.author,
            thumbnailUrl: book?.thumbnailUrl,
            quote: review.oneLineReview,
            rating: review.rating,
            footer: `${review.writerNickname} · ${date}`,
          }}
          onClose={() => setSharing(false)}
        />
      )}
    </article>
  )
}
