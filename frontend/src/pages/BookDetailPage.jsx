import { useCallback, useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { ArrowLeft, Bookmark, BookmarkCheck, NotebookPen, PenLine } from 'lucide-react'
import BookCover from '../components/BookCover.jsx'
import ReviewForm from '../components/ReviewForm.jsx'
import ReviewCard from '../components/ReviewCard.jsx'
import PublicNoteCard from '../components/PublicNoteCard.jsx'
import StarRating from '../components/StarRating.jsx'
import { useAuth } from '../App.jsx'
import { fetchBook, fetchBookReviews, fetchFeed } from '../api.js'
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
  // 넘겨받은 정보에 출판사·출간일이 없으면(메인 부채꼴 책, 인기 책 목록처럼 요약 정보만 있을 때)
  // 표지와 제목은 바로 보여 주고, 나머지는 서버에서 받아와 채운다
  const passed = state?.book?.isbn === isbn ? state.book : null
  const complete = passed && 'publisher' in passed
  const book = fetchedBook?.isbn === isbn ? fetchedBook : passed

  useEffect(() => {
    if (complete) return
    setBookError('')
    fetchBook(isbn)
      .then(setFetchedBook)
      .catch((err) => setBookError(err.status === 404 ? '책 정보를 찾을 수 없어요.' : err.message))
  }, [isbn, complete])
  const [reviewData, setReviewData] = useState(null) // { averageRating, reviewCount, reviews }
  const [publicNotes, setPublicNotes] = useState(null)
  const [tab, setTab] = useState('reviews') // 'reviews' | 'notes'
  const [writing, setWriting] = useState(false) // 리뷰 쓰기 폼 열기

  // 이 책의 리뷰 목록 + 평균 별점 불러오기 (리뷰를 새로 쓰면 다시 부른다)
  const loadReviews = useCallback(() => {
    if (!isbn) return
    fetchBookReviews(isbn).then(setReviewData).catch(() => setReviewData(null))
  }, [isbn])

  useEffect(() => {
    loadReviews()
    setWriting(false)
    if (isbn)
      fetchFeed('latest', isbn, 0, 30)
        .then((res) => setPublicNotes(res.items))
        .catch(() => setPublicNotes([]))
  }, [isbn, loadReviews])
  const { findWish, add, remove } = useWishlist(user)
  const { add: addShelf } = useShelf(user)
  const [wishBusy, setWishBusy] = useState(false)

  // 내가 이미 쓴 리뷰 (있으면 새 리뷰 폼 대신 안내)
  const myReview = user && reviewData?.reviews.find((r) => r.writerId === user.id)

  if (bookError && !book) {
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
                      const saved = await add(book)
                      if (saved.status === 'WISH') toast('읽고 싶은 책에 담았어요.')
                      else toast.info(saved.status === 'FINISHED' ? '이미 완독한 책이에요.' : '이미 읽고 있는 책이에요.')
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

      {/* 리뷰 / 독서노트를 탭으로 나눠서 한 번에 하나만 (예전엔 둘이 길게 이어져 있었다) */}
      <div className="book-tabs seg seg-animated" role="tablist" aria-label="이 책의 이야기">
        {[
          ['reviews', '리뷰', reviewData?.reviewCount],
          ['notes', '독자들의 기록', publicNotes?.length],
        ].map(([value, label, count]) => (
          <button key={value} role="tab" aria-selected={tab === value} className={tab === value ? 'on' : ''} onClick={() => setTab(value)}>
            {tab === value && <motion.span layoutId="book-tab" className="seg-pill" transition={{ type: 'spring', stiffness: 500, damping: 38 }} />}
            <span className="seg-label">{label}{count > 0 && <em>{count}</em>}</span>
          </button>
        ))}
      </div>

      {tab === 'reviews' && (
        <section className="review-section" role="tabpanel">
          <div className="review-top">
            {/* 평균 별점 */}
            {reviewData && reviewData.reviewCount > 0 ? (
              <div className="rating-summary">
                <b className="rating-big">{reviewData.averageRating.toFixed(1)}</b>
                <div>
                  <StarRating value={Math.round(reviewData.averageRating * 2)} size={20} />
                  <p className="muted small">독자 {reviewData.reviewCount}명의 평균 별점</p>
                </div>
              </div>
            ) : (
              <p className="muted small">{reviewData ? '아직 리뷰가 없어요. 첫 리뷰를 남겨 보세요!' : ''}</p>
            )}
            {user && myReview ? (
              <span className="my-review-hint">이미 리뷰를 남겼어요</span>
            ) : user ? (
              !writing && (
                <button className="btn btn-primary" onClick={() => setWriting(true)}>
                  <PenLine size={15} /> 리뷰 쓰기
                </button>
              )
            ) : (
              <Link className="btn btn-primary" to="/login" state={{ from: `/books/${isbn}` }}>로그인하고 리뷰 쓰기</Link>
            )}
          </div>

          {/* 리뷰 쓰기를 누르면 폼이 부드럽게 펼쳐진다 */}
          <AnimatePresence initial={false}>
            {writing && user && !myReview && (
              <motion.div
                key="form"
                initial={{ opacity: 0, height: 0 }}
                animate={{ opacity: 1, height: 'auto' }}
                exit={{ opacity: 0, height: 0 }}
                style={{ overflow: 'hidden' }}
              >
                <ReviewForm
                  book={book}
                  onCreated={() => {
                    setWriting(false)
                    loadReviews()
                  }}
                  onCancel={() => setWriting(false)}
                  onUnauthorized={() => setUser(null)}
                />
              </motion.div>
            )}
          </AnimatePresence>

          {reviewData?.reviews.length > 0 && (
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
          )}
          {!reviewData && <SkeletonCards count={2} />}
        </section>
      )}

      {tab === 'notes' && (
        <section className="review-section" role="tabpanel">
          {!publicNotes && <SkeletonCards count={4} masonry />}
          {publicNotes?.length === 0 && (
            <div className="empty slim">
              <p>아직 이 책의 공개 기록이 없어요.</p>
              {user && (
                <button className="btn btn-ghost" onClick={async () => {
                  await addShelf(book).catch(() => {})
                  navigate(bookNotesPath(book), { state: { book } })
                }}>
                  <NotebookPen size={15} /> 첫 기록 남기기
                </button>
              )}
            </div>
          )}
          {publicNotes?.length > 0 && (
            <div className="masonry book-notes-grid">
              {publicNotes.map((note) => (
                <div key={note.id} className="masonry-item">
                  <PublicNoteCard note={note} showBook={false} />
                </div>
              ))}
            </div>
          )}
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
