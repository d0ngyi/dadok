import { useState } from 'react'
import { Heart } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { KAKAO_LOGIN_URL, likeNote, unlikeNote } from '../api.js'
import { toast } from '../toast.js'

// 공감(❤️) 버튼. 누르면 화면을 먼저 바꾸고(낙관적 업데이트) 서버 응답으로 개수를 맞춘다
export default function LikeButton({ note }) {
  const { user } = useAuth()
  const [liked, setLiked] = useState(note.likedByMe)
  const [count, setCount] = useState(note.likeCount)
  const [busy, setBusy] = useState(false)

  const toggle = async (e) => {
    e.stopPropagation()
    if (!user) {
      toast.info('공감하려면 로그인이 필요해요.', {
        action: { label: '로그인', onClick: () => (window.location.href = KAKAO_LOGIN_URL) },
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
      <span>{count > 0 ? count : '공감'}</span>
    </button>
  )
}
