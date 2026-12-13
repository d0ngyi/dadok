import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ArrowLeft, NotebookPen } from 'lucide-react'
import BookCover from '../components/BookCover.jsx'
import ReviewForm from '../components/ReviewForm.jsx'
import ReviewCard from '../components/ReviewCard.jsx'
import { useAuth } from '../App.jsx'
import { KAKAO_LOGIN_URL } from '../api.js'

export default function BookDetailPage() {
  const { state } = useLocation()
  const navigate = useNavigate()
  const { user, setUser } = useAuth()
  const [myReviews, setMyReviews] = useState([])

  // 검색 결과에서 넘겨받은 책 정보. 주소를 직접 입력해서 들어오면 없다.
  // (책 상세 조회 API를 만들면 isbn 으로 서버에서 가져오도록 바꿀 수 있다.)
  const book = state?.book
  if (!book) {
    return (
      <div className="center">
        <p className="muted">책 정보를 찾을 수 없어요. 검색에서 책을 다시 골라 주세요.</p>
        <Link to="/" className="btn btn-ghost">검색으로 돌아가기</Link>
      </div>
    )
  }

  return (
    <>
      <button className="back" onClick={() => navigate(-1)}>
        <ArrowLeft size={16} /> 검색 결과로
      </button>

      <section className="book-detail card">
        <BookCover book={book} size="lg" />
        <div className="book-info">
          <h1>{book.title}</h1>
          <p className="author">{book.author || '저자 미상'}</p>
          <dl className="meta">
            <div><dt>출판사</dt><dd>{book.publisher || '-'}</dd></div>
            <div><dt>출간일</dt><dd>{book.publishedDate || '-'}</dd></div>
            <div><dt>ISBN</dt><dd>{book.isbn}</dd></div>
          </dl>
          {book.description && <p className="description">{book.description}…</p>}
          {user && (
            <button
              className="btn btn-ghost note-link"
              onClick={() => navigate('/notes', { state: { book } })}
            >
              <NotebookPen size={15} /> 독서노트에 기록하기
            </button>
          )}
        </div>
      </section>

      <section className="review-section">
        <h2 className="section-title">리뷰</h2>

        {user ? (
          <ReviewForm
            book={book}
            onCreated={(review) => setMyReviews((prev) => [review, ...prev])}
            onUnauthorized={() => setUser(null)}
          />
        ) : (
          <div className="login-prompt card">
            <p>리뷰를 남기려면 로그인이 필요해요.</p>
            <a className="btn btn-kakao" href={KAKAO_LOGIN_URL}>카카오로 시작하기</a>
          </div>
        )}

        {myReviews.length > 0 && (
          <div className="review-list">
            {myReviews.map((review) => (
              <ReviewCard key={review.id} review={review} />
            ))}
          </div>
        )}

        <p className="muted small hint">
          다른 독자들의 리뷰 목록은 백엔드에 "책별 리뷰 조회 API"를 만들면 여기에 보여줄 수 있어요.
        </p>
      </section>
    </>
  )
}
