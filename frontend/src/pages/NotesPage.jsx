import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { BookOpen, Bookmark, Flame, Library, Plus, Search, X } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useMyNotes, useShelf, useWishlist } from '../hooks.js'
import { fetchStats } from '../api.js'
import { bookKeyOf, bookNotesPath, groupByBook } from '../notes.js'
import BookCover from '../components/BookCover.jsx'
import BookSearchInput from '../components/BookSearchInput.jsx'
import LoginRequired from '../components/LoginRequired.jsx'
import { toast } from '../toast.js'
import { confirm } from '../confirm.js'
import { SkeletonBooks } from '../components/Skeleton.jsx'

// /notes : 내 책장. 위에서 책을 추가하고, 책을 누르면 그 책의 기록 화면(/notes/book)으로
export default function NotesPage() {
  const { user, authChecked, setUser } = useAuth()
  const navigate = useNavigate()
  const onUnauthorized = useCallback(() => setUser(null), [setUser])
  const { notes, finishedMap, loading, error } = useMyNotes(user, onUnauthorized)
  const { shelf, add: addShelf, remove: removeShelf } = useShelf(user)
  const { wishes, remove: removeWishBook, forget: forgetWish } = useWishlist(user)

  const [keyword, setKeyword] = useState('')
  const [filter, setFilter] = useState('all') // all | reading | finished | wish
  const [streak, setStreak] = useState(null)

  // 책장에 추가할 책
  const [picked, setPicked] = useState(null)
  const [title, setTitle] = useState('')
  const [adding, setAdding] = useState(false)
  const [addError, setAddError] = useState('')
  const [duplicate, setDuplicate] = useState(null) // 이미 있는 책이면 바로가기 링크

  // 연속 기록 일수
  useEffect(() => {
    if (!user) return
    fetchStats(new Date().getFullYear())
      .then(setStreak)
      .catch(() => setStreak(null))
  }, [user, notes.length])

  const books = useMemo(() => groupByBook(notes, shelf), [notes, shelf])
  const finishedCount = books.filter((b) => finishedMap.has(b.key)).length
  const shown = useMemo(() => {
    const k = keyword.trim().toLowerCase()
    return books
      .filter((b) => !k || b.title.toLowerCase().includes(k))
      .filter((b) => {
        if (filter === 'finished') return finishedMap.has(b.key)
        if (filter === 'reading') return !finishedMap.has(b.key)
        return true
      })
  }, [books, keyword, filter, finishedMap])
  const shownWishes = useMemo(() => {
    const k = keyword.trim().toLowerCase()
    return wishes.filter((w) => !k || w.book.title.toLowerCase().includes(k))
  }, [wishes, keyword])

  const handleAdd = async (e) => {
    e.preventDefault()
    const bookTitle = picked?.title ?? title.trim()
    if (!bookTitle) return setAddError('책을 검색해서 골라 주세요.')

    // 이미 책장에 있는 책인지 먼저 확인 (같은 책 = ISBN 이 같거나, 직접 적은 책이면 이름이 같음)
    const key = bookKeyOf({ isbn: picked?.isbn, bookTitle })
    const existing = books.find((b) => b.key === key)
    if (existing) {
      setAddError(`“${existing.title}”은(는) 이미 책장에 있어요.`)
      setDuplicate(existing)
      return
    }
    setAdding(true)
    setAddError('')
    try {
      const saved = await addShelf(picked, bookTitle)
      toast('책장에 꽂았어요.')
      setPicked(null)
      setTitle('')
      // 추가한 책의 기록 화면으로 바로 이동 (책 정보를 같이 넘김)
      navigate(bookNotesPath(saved), { state: { book: picked ?? { title: bookTitle } } })
    } catch (err) {
      if (err.status === 401) onUnauthorized()
      else setAddError('책장에 추가하지 못했어요.')
    } finally {
      setAdding(false)
    }
  }

  // 읽고 싶은 책 → 읽는 중 (같은 '내 책'의 상태만 바뀐다)
  const startReading = async (wish) => {
    try {
      await addShelf(wish.book, wish.book.title)
      forgetWish(wish.id)
      toast('읽는 중으로 옮겼어요. 첫 기록을 남겨 보세요!')
    } catch (err) {
      if (err.status === 401) onUnauthorized()
      else toast.error('옮기지 못했어요.')
    }
  }

  const handleRemoveShelf = async (book) => {
    const ok = await confirm({
      title: '책장에서 뺄까요?',
      message: `『${book.title}』${book.notes.length ? ' · 이 책의 기록은 지워지지 않아서 책장에 계속 보여요.' : ''}`,
      confirmText: '빼기',
      danger: true,
    })
    if (!ok) return
    await removeShelf(book.shelfId)
      .then(() => toast.info('책장에서 뺐어요.'))
      .catch(() => toast.error('책장에서 빼지 못했어요.'))
  }

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="notes-page">
      <header className="notes-head">
        <div>
          <h1>{user.nickname} 님의 책장</h1>
          <p className="muted">읽는 책을 꽂아 두고, 책을 눌러 기록을 남겨 보세요.</p>
        </div>
        <div className="stats">
          {streak && (
            <div className={`streak ${streak.recordedToday ? 'on' : ''}`} title={`최장 ${streak.longestStreak}일`}>
              <b><Flame size={16} /> {streak.currentStreak}</b>
              <span>일 연속</span>
            </div>
          )}
          <div><b>{books.length}</b><span>책</span></div>
          <div><b>{finishedCount}</b><span>완독</span></div>
          <div><b>{notes.length}</b><span>기록</span></div>
        </div>
      </header>

      {/* 책장에 책 추가 */}
      <form className="shelf-add card" onSubmit={handleAdd}>
        <div className="shelf-add-input">
          <BookSearchInput
            selected={picked}
            onSelect={(book) => {
              setPicked(book)
              setAddError('')
              setDuplicate(null)
              if (!book) setTitle('')
            }}
            title={title}
            onTitleChange={(text) => {
              setTitle(text)
              setAddError('')
              setDuplicate(null)
            }}
            placeholder="책장에 꽂을 책을 검색하세요"
          />
        </div>
        <button className="btn btn-primary" disabled={adding}>
          <Plus size={16} /> {adding ? '추가하는 중…' : '책장에 추가'}
        </button>
        {addError && (
          <p className={`shelf-add-error ${duplicate ? 'notice' : 'error'}`}>
            {addError}
            {duplicate && (
              <Link to={bookNotesPath(duplicate)} state={{ book: duplicate }}> 기록 보러 가기 →</Link>
            )}
          </p>
        )}
      </form>

      <section>
        <div className="shelf-head">
          <div className="tabs">
            {[
              ['all', `전체 ${books.length}`],
              ['reading', `읽는 중 ${books.length - finishedCount}`],
              ['finished', `완독 ${finishedCount}`],
              ['wish', `읽고 싶은 책 ${wishes.length}`],
            ].map(([value, label]) => (
              <button key={value} className={filter === value ? 'active' : ''} onClick={() => setFilter(value)}>
                {label}
              </button>
            ))}
          </div>
          <div className="note-search">
            <Search size={16} />
            <input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="책장에서 찾기" />
          </div>
        </div>

        {filter === 'wish' ? (
          <>
            {wishes.length === 0 && (
              <div className="empty">
                <Bookmark size={28} />
                <p>책 상세 화면에서 "읽고 싶어요"를 눌러 담아 보세요.</p>
                <Link to="/" className="btn btn-ghost">책 찾으러 가기</Link>
              </div>
            )}
            <div className="shelf-grid">
              {shownWishes.map((wish) => (
                <div key={wish.id} className="shelf-item">
                  <Link to={`/books/${wish.book.isbn}`} state={{ book: wish.book }}>
                    <BookCover book={wish.book} />
                  </Link>
                  <button className="shelf-remove" onClick={() => removeWishBook(wish.id)} aria-label="읽고 싶은 책에서 빼기">
                    <X size={13} />
                  </button>
                  <h3>{wish.book.title}</h3>
                  <p>{wish.book.author}</p>
                  <button className="start-reading" onClick={() => startReading(wish)}>
                    <BookOpen size={13} /> 읽기 시작
                  </button>
                </div>
              ))}
            </div>
          </>
        ) : (
          <>
            {loading && <SkeletonBooks count={10} grid="shelf-grid" />}
            {error && <p className="center error">{error}</p>}
            {!loading && !error && books.length === 0 && (
              <div className="empty">
                <Library size={28} />
                <p>책장이 비어 있어요. 위에서 읽고 있는 책을 추가해 보세요.</p>
              </div>
            )}
            {!loading && books.length > 0 && shown.length === 0 && (
              <p className="center muted">조건에 맞는 책이 없어요.</p>
            )}

            <div className="shelf-grid">
              {shown.map((book) => (
                <div key={book.key} className="shelf-item">
                  <Link to={bookNotesPath(book)} state={{ book }}>
                    <BookCover book={book} />
                  </Link>
                  {book.notes.length > 0 && <div className="shelf-badge">{book.notes.length}</div>}
                  {finishedMap.has(book.key) && <div className="shelf-finished">완독</div>}
                  {book.shelfId && (
                    <button className="shelf-remove" onClick={() => handleRemoveShelf(book)} aria-label="책장에서 빼기">
                      <X size={13} />
                    </button>
                  )}
                  <Link to={bookNotesPath(book)} state={{ book }}><h3>{book.title}</h3></Link>
                  <p>
                    {finishedMap.has(book.key)
                      ? `완독 ${finishedMap.get(book.key).finishedDate.replaceAll('-', '.')}`
                      : book.notes.length
                        ? `마지막 기록 ${book.lastRead.replaceAll('-', '.')}`
                        : '아직 기록 없음'}
                  </p>
                </div>
              ))}
            </div>
          </>
        )}
      </section>
    </div>
  )
}
