import { useCallback, useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, Bookmark, BookmarkCheck, NotebookPen } from 'lucide-react'
import BookCover from '../components/BookCover.jsx'
import ReviewForm from '../components/ReviewForm.jsx'
import ReviewCard from '../components/ReviewCard.jsx'
import PublicNoteCard from '../components/PublicNoteCard.jsx'
import StarRating from '../components/StarRating.jsx'
import { useAuth } from '../App.jsx'
import { KAKAO_LOGIN_URL, fetchBook, fetchBookReviews, fetchFeed } from '../api.js'
import { useShelf, useWishlist } from '../hooks.js'
import { bookNotesPath } from '../notes.js'
import { toast } from '../toast.js'
import { SkeletonBookHead, SkeletonCards } from '../components/Skeleton.jsx'

export default function BookDetailPage() {
  const { state } = useLocation()
  const navigate = useNavigate()
  const { user, setUser } = useAuth()
  // 주소(/books/:isbn)의 ISBN. 이전 화면에서 책 정보를 넘겨받았으면 그걸 먼저 쓰고,
  // 새로고침하거나 링크로 바로 들어와서 없으면 서버(GET /api/books/{isbn})에서 가져온다
  const { isbn } = useParams()
  const [fetchedBook, setFetchedBook] = useState(null)
  const [bookError, setBookError] = useState('')
  const book = state?.book?.isbn === isbn ? state.book : fetchedBook

  useEffect(() => {
    if (state?.book?.isbn === isbn) return
    setBookError('')
    fetchBook(isbn)
      .then(setFetchedBook)
      .catch((err) => setBookError(err.status === 404 ? '책 정보를 찾을 수 없어요.' : err.message))
  }, [isbn, state])
  const [reviewData, setReviewData] = useState(null) // { averageRating, reviewCount, reviews }
  const [publicNotes, setPublicNotes] = useState([])

  // 이 책의 리뷰 목록 + 평균 별점 불러오기 (리뷰를 새로 쓰면 다시 부른다)
  const loadReviews = useCallback(() => {
    if (!isbn) return
    fetchBookReviews(isbn).then(setReviewData).catch(() => setReviewData(null))
  }, [isbn])

  useEffect(() => {
    loadReviews()
    if (isbn)
      fetchFeed('latest', isbn, 0, 20)
        .then((res) => setPublicNotes(res.items))
        .catch(() => setPublicNotes([]))
  }, [isbn, loadReviews])
  const { findWish, add, remove } = useWishlist(user)
  const { add: addShelf } = useShelf(user)
  const [wishBusy, setWishBusy] = useState(false)

  // 내가 이미 쓴 리뷰 (있으면 새 리뷰 폼 대신 안내)
  const myReview = user && reviewData?.reviews.find((r) => r.writerId === user.id)

  if (bookError) {
    return (
      <div className="center">
        <p className="muted">{bookError}</p>
        <Link to="/" className="btn btn-ghost">검색으로 돌아가기</Link>
      </div>
    )
  }
  if (!book) return <SkeletonBookHead />

  return (
    <>
      <button className="back" onClick={() => navigate(-1)}>
        <ArrowLeft size={16} /> 뒤로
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
            <div className="book-actions">
              <WishButton
                wish={findWish(book.isbn)}
                busy={wishBusy}
                onToggle={async (wish) => {
                  setWishBusy(true)
                  try {
                    if (wish) {
                      await remove(wish.id)
                      toast.info('읽고 싶은 책에서 뺐어요.')
                    } else {
                      await add(book)
                      toast('읽고 싶은 책에 담았어요.')
                    }
                  } catch (err) {
                    if (err.status === 401) setUser(null)
                    else toast.error('저장하지 못했어요.')
                  } finally {
                    setWishBusy(false)
                  }
                }}
              />
              <button
                className="btn btn-ghost"
                onClick={async () => {
                  // 책장에 꽂고(이미 있으면 그대로) 그 책의 기록 화면으로
                  await addShelf(book).catch(() => {})
                  navigate(bookNotesPath(book), { state: { book } })
                }}
              >
                <NotebookPen size={15} /> 독서노트에 기록하기
              </button>
            </div>
          )}
        </div>
      </section>

      <section className="review-section">
        <h2 className="section-title">
          리뷰 {reviewData && <span className="count">{reviewData.reviewCount}</span>}
        </h2>

        {/* 평균 별점 */}
        {reviewData && reviewData.reviewCount > 0 && (
          <div className="rating-summary card">
            <b className="rating-big">{reviewData.averageRating.toFixed(1)}</b>
            <div>
              <StarRating value={Math.round(reviewData.averageRating * 2)} size={22} />
              <p className="muted small">독자 {reviewData.reviewCount}명의 평균 별점</p>
            </div>
          </div>
        )}

        {user && myReview ? (
          <p className="my-review-hint">이 책에 이미 리뷰를 남겼어요. 아래 내 리뷰에서 수정하거나 지울 수 있어요.</p>
        ) : user ? (
          <ReviewForm book={book} onCreated={loadReviews} onUnauthorized={() => setUser(null)} />
        ) : (
          <div className="login-prompt card">
            <p>리뷰를 남기려면 로그인이 필요해요.</p>
            <a className="btn btn-kakao" href={KAKAO_LOGIN_URL}>카카오로 시작하기</a>
          </div>
        )}

        {reviewData?.reviews.length > 0 ? (
          <div className="review-list">
            {reviewData.reviews.map((review) => (
              <ReviewCard
                key={review.id}
                review={review}
                book={book}
                isMine={user?.id === review.writerId}
                onChanged={loadReviews}
              />
            ))}
          </div>
        ) : (
          reviewData ? <p className="muted small hint">아직 리뷰가 없어요. 첫 리뷰를 남겨 보세요!</p> : <SkeletonCards count={2} />
        )}
      </section>

      {publicNotes.length > 0 && (
        <section className="review-section">
          <h2 className="section-title">
            독자들의 독서노트 <span className="count">{publicNotes.length}</span>
          </h2>
          <div className="review-list">
            {publicNotes.map((note) => (
              <PublicNoteCard key={note.id} note={note} showBook={false} />
            ))}
          </div>
        </section>
      )}
    </>
  )
}

// 읽고 싶어요 버튼 (담겨 있으면 채워진 아이콘)
function WishButton({ wish, busy, onToggle }) {
  return (
    <button className={`btn ${wish ? 'btn-wish-on' : 'btn-ghost'}`} disabled={busy} onClick={() => onToggle(wish)}>
      {wish ? <BookmarkCheck size={15} /> : <Bookmark size={15} />}
      {wish ? '읽고 싶은 책에 담김' : '읽고 싶어요'}
    </button>
  )
}
