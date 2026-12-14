import { useState } from 'react'
import { Heart } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useNavigate } from 'react-router-dom'
import { likeNote, unlikeNote } from '../api.js'
import { toast } from '../toast.js'

// 공감(❤️) 버튼. 누르면 화면을 먼저 바꾸고(낙관적 업데이트) 서버 응답으로 개수를 맞춘다
// - onChange({ likedByMe, likeCount }): 같은 기록을 보여 주는 다른 곳(카드 ↔ 댓글 창)과 숫자를 맞출 때
export default function LikeButton({ note, onChange }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [liked, setLiked] = useState(note.likedByMe)
  const [count, setCount] = useState(note.likeCount)
  const [busy, setBusy] = useState(false)

  const toggle = async (e) => {
    e.stopPropagation()
    if (!user) {
      toast.info('공감하려면 로그인이 필요해요.', {
        action: { label: '로그인', onClick: () => navigate('/login', { state: { from: window.location.pathname } }) },
      })
      return
    }
    if (busy) return
    const next = !liked
    setLiked(next)
    setCount((c) => c + (next ? 1 : -1))
    setBusy(true)
    try {
      const { likeCount } = next ? await likeNote(note.id) : await unlikeNote(note.id)
      setCount(likeCount)
      onChange?.({ likedByMe: next, likeCount })
    } catch {
      // 실패하면 원래대로 되돌리기
      setLiked(!next)
      setCount((c) => c + (next ? -1 : 1))
      toast.error('공감을 반영하지 못했어요.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <button className={`like-btn ${liked ? 'on' : ''}`} onClick={toggle} aria-pressed={liked} aria-label="공감">
      <Heart size={15} />
      {/* 0개일 때는 하트만 (카드마다 '공감' 글자가 반복되면 화면이 지저분해 보인다) */}
      {count > 0 && <span>{count}</span>}
    </button>
  )
}
