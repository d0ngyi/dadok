import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { UserCheck, UserPlus } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { follow, unfollow } from '../api.js'
import { toast } from '../toast.js'

// 팔로우 버튼. 누르면 화면을 먼저 바꾸고(낙관적 업데이트) 서버 응답으로 팔로워 수를 맞춘다
// - onChange(followerCount, following): 프로필의 팔로워 수를 같이 바꾸고 싶을 때
export default function FollowButton({ userId, initial = false, size = 'md', onChange }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [following, setFollowing] = useState(initial)
  const [busy, setBusy] = useState(false)
  if (user?.id === userId) return null

  const toggle = async (e) => {
    e.preventDefault()
    e.stopPropagation()
    if (!user) {
      toast.info('팔로우하려면 로그인이 필요해요.', {
        action: { label: '로그인', onClick: () => navigate('/login', { state: { from: window.location.pathname } }) },
      })
      return
    }
    if (busy) return
    const next = !following
    setFollowing(next)
    setBusy(true)
    try {
      const { followerCount } = next ? await follow(userId) : await unfollow(userId)
      onChange?.(followerCount, next)
    } catch {
      setFollowing(!next)
      toast.error('팔로우를 반영하지 못했어요.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <button
      type="button"
      className={`follow-btn ${size} ${following ? 'on' : ''}`}
      onClick={toggle}
      aria-pressed={following}
    >
      {following ? <UserCheck size={size === 'sm' ? 13 : 15} /> : <UserPlus size={size === 'sm' ? 13 : 15} />}
      <span>{following ? '팔로잉' : '팔로우'}</span>
    </button>
  )
}
