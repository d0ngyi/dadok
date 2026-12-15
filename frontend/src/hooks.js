import { useCallback, useEffect, useMemo, useState } from 'react'
import { updateNote,
  checkNickname,
  createQuote,
  deleteQuote,
  fetchQuotes,
  addToShelf,
  addWish,
  cancelFinished,
  deleteNote,
  fetchFinished,
  fetchNotes,
  fetchShelf,
  fetchWishlist,
  markFinished,
  removeFromShelf,
  removeWish,
  searchBooks,
  setNoteVisibility,
} from './api.js'
import { bookKeyOf, sortNotes } from './notes.js'
import { deleteWithUndo, toast } from './toast.js'
import { confirm } from './confirm.js'

// 내 독서노트 + 완독 목록을 불러오고, 추가/삭제/완독 처리까지 관리하는 커스텀 훅
// (독서노트 첫 화면과 책별 화면이 같이 쓴다)
export function useMyNotes(user, onUnauthorized) {
  const [notes, setNotes] = useState([])
  const [finishedList, setFinishedList] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const handleError = useCallback(
    (err, message) => {
      if (err.status === 401) onUnauthorized()
      else setError(message)
    },
    [onUnauthorized],
  )

  const reloadFinished = useCallback(
    () => fetchFinished().then(setFinishedList).catch((err) => handleError(err, '완독 정보를 불러오지 못했어요.')),
    [handleError],
  )

  useEffect(() => {
    if (!user) return
    setLoading(true)
    // 두 요청을 동시에 보내고 둘 다 끝나면 로딩 종료
    Promise.all([fetchNotes(), fetchFinished()])
      .then(([noteList, finished]) => {
        setNotes(sortNotes(noteList))
        setFinishedList(finished)
      })
      .catch((err) => handleError(err, '독서노트를 불러오지 못했어요.'))
      .finally(() => setLoading(false))
  }, [user, handleError])

  // 책 key → 완독 정보 (예: 'isbn:978...' → { id, finishedDate, ... })
  const finishedMap = useMemo(() => new Map(finishedList.map((f) => [bookKeyOf(f), f])), [finishedList])

  const addNote = useCallback(
    (saved) => {
      setNotes((prev) => sortNotes([saved, ...prev]))
      toast(saved.finished ? '완독 기록을 남겼어요. 축하해요!' : '기록을 남겼어요.')
      if (saved.finished) reloadFinished() // 완독으로 쓴 기록이면 완독 목록도 새로
    },
    [reloadFinished],
  )

  // 확인 창 없이 바로 지우고, 토스트의 "되돌리기"로 5초 안에 취소할 수 있다
  const removeNote = useCallback(
    (id) => {
      const target = notes.find((n) => n.id === id)
      if (!target) return
      deleteWithUndo({
        message: '기록을 지웠어요.',
        hide: () => setNotes((prev) => prev.filter((n) => n.id !== id)),
        restore: () => setNotes((prev) => sortNotes([target, ...prev])),
        commit: () => deleteNote(id),
      })
    },
    [notes],
  )

  // 책 완독 처리 / 취소
  const finishBook = useCallback(
    async (book, finishedDate) => {
      try {
        await markFinished({ isbn: book.isbn ?? null, bookTitle: book.title, finishedDate })
        await reloadFinished()
        toast('완독을 축하해요!')
      } catch (err) {
        handleError(err, '완독 처리를 하지 못했어요.')
      }
    },
    [reloadFinished, handleError],
  )

  const unfinishBook = useCallback(
    async (finished) => {
      if (!(await confirm({ title: '완독을 취소할까요?', confirmText: '완독 취소', danger: true }))) return
      try {
        await cancelFinished(finished.id)
        setFinishedList((prev) => prev.filter((f) => f.id !== finished.id))
        toast.info('완독을 취소했어요.')
      } catch (err) {
        handleError(err, '완독을 취소하지 못했어요.')
      }
    },
    [handleError],
  )

  // 기록 수정 (날짜·페이지·내용). 실패하면 에러를 던져 카드가 메시지를 보여 주게 한다
  const editNote = useCallback(
    async (id, body) => {
      try {
        const updated = await updateNote(id, body)
        setNotes((prev) => sortNotes(prev.map((n) => (n.id === updated.id ? updated : n))))
        toast('기록을 수정했어요.')
      } catch (err) {
        if (err.status === 401) onUnauthorized()
        throw err
      }
    },
    [onUnauthorized],
  )

  // 공개 ↔ 나만 보기
  const toggleVisibility = useCallback(
    async (note) => {
      try {
        const updated = await setNoteVisibility(note.id, !note.publicNote)
        setNotes((prev) => prev.map((n) => (n.id === updated.id ? updated : n)))
        toast.info(updated.publicNote ? '둘러보기에 공개했어요.' : '나만 보기로 바꿨어요.')
      } catch (err) {
        handleError(err, '공개 설정을 바꾸지 못했어요.')
      }
    },
    [handleError],
  )

  return { notes, finishedMap, loading, error, addNote, removeNote, editNote, finishBook, unfinishBook, toggleVisibility }
}

// 읽고 싶은 책 목록을 불러오고 담기/빼기를 관리하는 훅
export function useWishlist(user) {
  const [wishes, setWishes] = useState([])

  useEffect(() => {
    if (!user) {
      setWishes([])
      return
    }
    fetchWishlist().then(setWishes).catch(() => setWishes([]))
  }, [user])

  // isbn 으로 이미 담긴 책인지 찾기
  const findWish = useCallback((isbn) => wishes.find((w) => w.book.isbn === isbn), [wishes])

  // 담기. 이미 읽는 중이거나 완독한 책이면 서버가 그 상태를 그대로 돌려준다 (status 로 구분)
  const add = useCallback(async (book) => {
    const saved = await addWish(book)
    if (saved.status === 'WISH') setWishes((prev) => [saved, ...prev.filter((w) => w.id !== saved.id)])
    return saved
  }, [])

  const remove = useCallback(async (id) => {
    await removeWish(id)
    setWishes((prev) => prev.filter((w) => w.id !== id))
  }, [])

  // 읽기 시작해서 '읽는 중'이 된 책을 목록에서만 뺀다 (서버에서는 같은 줄의 상태가 바뀐 것)
  const forget = useCallback((id) => setWishes((prev) => prev.filter((w) => w.id !== id)), [])

  return { wishes, findWish, add, remove, forget }
}

// 책 검색 자동완성: 입력이 멈추고 0.3초 뒤에 카카오 검색
// - 늦게 도착한 예전 응답이 최신 결과를 덮어쓰지 않도록 막는다 (ignore 플래그)
// - ISBN 이 없거나 겹치는 책은 빼서 목록이 꼬이지 않게 한다
export function useBookSearch(query, { enabled = true, limit = 6 } = {}) {
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    const q = query.trim()
    if (!enabled || q.length < 2) {
      setResults([])
      setLoading(false)
      return
    }
    let ignore = false
    setLoading(true)
    const timer = setTimeout(() => {
      searchBooks(q)
        .then((books) => {
          if (ignore) return
          const seen = new Set()
          const unique = books.filter((b) => b.isbn && !seen.has(b.isbn) && seen.add(b.isbn))
          setResults(unique.slice(0, limit))
        })
        .catch(() => !ignore && setResults([]))
        .finally(() => !ignore && setLoading(false))
    }, 300)
    return () => {
      ignore = true // 다음 입력이 오면 이번 요청 결과는 무시
      clearTimeout(timer)
    }
  }, [query, enabled, limit])

  return { results, loading }
}

// 내 책장 (기록이 없어도 꽂아 둔 책)
export function useShelf(user) {
  const [shelf, setShelf] = useState([])

  useEffect(() => {
    if (!user) return
    fetchShelf().then(setShelf).catch(() => setShelf([]))
  }, [user])

  const add = useCallback(async (book, title) => {
    const saved = await addToShelf(book, title)
    setShelf((prev) => [saved, ...prev.filter((s) => s.id !== saved.id)])
    return saved
  }, [])

  const remove = useCallback(async (id) => {
    await removeFromShelf(id)
    setShelf((prev) => prev.filter((s) => s.id !== id))
  }, [])

  return { shelf, add, remove }
}

// 내가 모은 문장 목록 + 추가/삭제. isbn 을 주면 그 책의 문장만 (책별 기록 화면)
export function useQuotes(user, isbn) {
  const [quotes, setQuotes] = useState(null) // null = 아직 불러오는 중
  const [error, setError] = useState('')

  useEffect(() => {
    if (!user) return
    setQuotes(null)
    setError('')
    fetchQuotes(isbn)
      .then(setQuotes)
      .catch(() => setError('모은 문장을 불러오지 못했어요.'))
  }, [user, isbn])

  // 저장에 실패하면 에러를 던져서 폼이 메시지를 보여 주게 한다
  const add = useCallback(async (body) => {
    const saved = await createQuote(body)
    setQuotes((prev) => [saved, ...(prev ?? [])])
    toast('문장을 모았어요.')
    return saved
  }, [])

  // 바로 지우고 5초 안에 되돌릴 수 있게
  const remove = useCallback((quote) => {
    deleteWithUndo({
      message: '문장을 지웠어요.',
      hide: () => setQuotes((prev) => prev.filter((q) => q.id !== quote.id)),
      restore: () =>
        setQuotes((prev) =>
          [quote, ...prev].sort((a, b) => b.createdAt.localeCompare(a.createdAt) || b.id - a.id),
        ),
      commit: () => deleteQuote(quote.id),
    })
  }, [])

  return { quotes, error, add, remove }
}

// 닉네임을 입력하는 동안 0.4초 쉬었다가 서버에 "쓸 수 있는지" 물어본다 → { check, checking }
export function useNicknameCheck(nickname, enabled = true) {
  const [check, setCheck] = useState(null) // { available, message }
  const [checking, setChecking] = useState(false)

  useEffect(() => {
    const value = nickname.trim()
    if (!enabled || !value) {
      setCheck(null)
      setChecking(false)
      return
    }
    let ignore = false
    setChecking(true)
    const timer = setTimeout(() => {
      checkNickname(value)
        .then((result) => !ignore && setCheck(result))
        .catch(() => !ignore && setCheck(null))
        .finally(() => !ignore && setChecking(false))
    }, 400)
    return () => {
      ignore = true
      clearTimeout(timer)
    }
  }, [nickname, enabled])

  return { check, checking }
}
