import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { ArrowUp, Trash2 } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { addComment, deleteComment, fetchComments } from '../api.js'
import { toast } from '../toast.js'
import { Avatar, timeAgo } from './PublicNoteCard.jsx'

const MAX = 500 // 서버(NoteComment.MAX_LENGTH)와 같은 길이 제한

// 공개 기록 아래의 댓글 목록 + 입력창
// - 보기는 누구나, 쓰기는 로그인한 사람만
// - 지우기는 내가 쓴 댓글, 또는 내 기록에 달린 댓글 (서버가 deletable 로 알려 준다)
// - onCountChange(개수): 카드의 댓글 수를 맞추기 위해 부모에게 알려 준다
export default function CommentThread({ noteId, onCountChange, autoFocus = false }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [comments, setComments] = useState(null)
  const [text, setText] = useState('')
  const [sending, setSending] = useState(false)
  const inputRef = useRef(null)
  const listEnd = useRef(null)

  useEffect(() => {
    let alive = true
    fetchComments(noteId)
      .then((list) => alive && setComments(list))
      .catch(() => alive && setComments([]))
    return () => {
      alive = false
    }
  }, [noteId])

  useEffect(() => {
    if (autoFocus && user) inputRef.current?.focus()
  }, [autoFocus, user])

  const update = (next) => {
    setComments(next)
    onCountChange?.(next.length)
  }

  const submit = async (e) => {
    e?.preventDefault()
    const content = text.trim()
    if (!content || sending) return
    setSending(true)
    try {
      const saved = await addComment(noteId, content)
      update([...(comments ?? []), saved])
      setText('')
      // 새 댓글이 보이게 아래로
      requestAnimationFrame(() => listEnd.current?.scrollIntoView({ block: 'nearest', behavior: 'smooth' }))
    } catch (err) {
      toast.error(err.status === 404 ? '비공개로 바뀌었거나 지워진 기록이에요.' : err.message)
    } finally {
      setSending(false)
    }
  }

  const remove = async (id) => {
    const before = comments
    update(comments.filter((c) => c.id !== id)) // 먼저 지워 보이고
    try {
      await deleteComment(id)
    } catch {
      update(before) // 실패하면 되돌리기
      toast.error('댓글을 지우지 못했어요.')
    }
  }

  // Enter 로 보내기, Shift+Enter 는 줄바꿈 (한글 조합 중에는 보내지 않는다)
  const onKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey && !e.nativeEvent.isComposing) {
      e.preventDefault()
      submit()
    }
  }

  return (
    <section className="comments" aria-label="댓글">
      {comments === null ? (
        <p className="comments-empty">불러오는 중…</p>
      ) : comments.length === 0 ? (
        <p className="comments-empty">아직 댓글이 없어요. 첫 마음을 남겨 보세요.</p>
      ) : (
        <ul className="comment-list">
          <AnimatePresence initial={false}>
            {comments.map((c) => (
              <motion.li
                key={c.id}
                layout
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, height: 0, marginTop: 0 }}
                transition={{ duration: 0.2 }}
                className="comment"
              >
                <Link to={`/users/${c.writerId}`} className="comment-avatar" aria-label={`${c.writerNickname} 프로필`}>
                  <Avatar name={c.writerNickname} size={28} />
                </Link>
                <div className="comment-body">
                  <div className="comment-meta">
                    <Link to={`/users/${c.writerId}`}><b>{c.writerNickname}</b></Link>
                    <time dateTime={c.createdAt}>{timeAgo(c.createdAt)}</time>
                    {c.deletable && (
                      <button type="button" className="comment-del" onClick={() => remove(c.id)} aria-label="댓글 지우기">
                        <Trash2 size={13} />
                      </button>
                    )}
                  </div>
                  <p>{c.content}</p>
                </div>
              </motion.li>
            ))}
          </AnimatePresence>
          <li ref={listEnd} aria-hidden className="comment-end" />
        </ul>
      )}

      {user ? (
        <form className="comment-form" onSubmit={submit}>
          <Avatar name={user.nickname} size={28} />
          <textarea
            ref={inputRef}
            rows={1}
            value={text}
            maxLength={MAX}
            onChange={(e) => setText(e.target.value)}
            onKeyDown={onKeyDown}
            placeholder="따뜻한 한마디를 남겨 주세요"
            aria-label="댓글 입력"
          />
          <button className="comment-send" disabled={!text.trim() || sending} aria-label="댓글 보내기">
            <ArrowUp size={16} strokeWidth={2.5} />
          </button>
        </form>
      ) : (
        <button
          type="button"
          className="comment-login"
          onClick={() => navigate('/login', { state: { from: window.location.pathname } })}
        >
          로그인하고 댓글 남기기
        </button>
      )}
    </section>
  )
}
