import { useCallback, useEffect, useMemo, useState } from 'react'
import { cancelFinished, deleteNote, fetchFinished, fetchNotes, markFinished } from './api.js'
import { bookKeyOf, sortNotes } from './notes.js'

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
      if (saved.finished) reloadFinished() // 완독으로 쓴 기록이면 완독 목록도 새로
    },
    [reloadFinished],
  )

  const removeNote = useCallback(async (id) => {
    if (!window.confirm('이 기록을 지울까요? 지운 기록은 되돌릴 수 없어요.')) return
    try {
      await deleteNote(id)
      setNotes((prev) => prev.filter((n) => n.id !== id))
    } catch {
      alert('지우지 못했어요.')
    }
  }, [])

  // 책 완독 처리 / 취소
  const finishBook = useCallback(
    async (book, finishedDate) => {
      try {
        await markFinished({ isbn: book.isbn ?? null, bookTitle: book.title, finishedDate })
        await reloadFinished()
      } catch (err) {
        handleError(err, '완독 처리를 하지 못했어요.')
      }
    },
    [reloadFinished, handleError],
  )

  const unfinishBook = useCallback(
    async (finished) => {
      if (!window.confirm('완독을 취소할까요?')) return
      try {
        await cancelFinished(finished.id)
        setFinishedList((prev) => prev.filter((f) => f.id !== finished.id))
      } catch (err) {
        handleError(err, '완독을 취소하지 못했어요.')
      }
    },
    [handleError],
  )

  return { notes, finishedMap, loading, error, addNote, removeNote, finishBook, unfinishBook }
}
