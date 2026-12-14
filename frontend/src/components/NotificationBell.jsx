import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { Bell, Heart, MessageCircle, UserPlus } from 'lucide-react'
import { fetchNotifications, markNotificationsRead } from '../api.js'
import { Avatar, timeAgo } from './PublicNoteCard.jsx'

const POLL_MS = 60_000 // 1분마다 새 알림 확인 (창을 다시 볼 때도 확인)

const TEXT = {
  LIKE: (n) => <><b>{n.actorNickname}</b> 님이 내 기록에 공감했어요</>,
  COMMENT: (n) => <><b>{n.actorNickname}</b> 님이 댓글을 남겼어요</>,
  FOLLOW: (n) => <><b>{n.actorNickname}</b> 님이 나를 팔로우해요</>,
}
const ICON = { LIKE: Heart, COMMENT: MessageCircle, FOLLOW: UserPlus }

// 헤더의 알림 종 🔔 : 내 기록에 달린 공감·댓글, 새 팔로워
export default function NotificationBell() {
  const navigate = useNavigate()
  const [data, setData] = useState(null) // { unreadCount, items }
  const [open, setOpen] = useState(false)
  const ref = useRef(null)

  const load = useCallback(() => {
    fetchNotifications().then(setData).catch(() => {})
  }, [])

  useEffect(() => {
    load()
    const timer = setInterval(() => document.visibilityState === 'visible' && load(), POLL_MS)
    window.addEventListener('focus', load)
    return () => {
      clearInterval(timer)
      window.removeEventListener('focus', load)
    }
  }, [load])

  // 바깥을 누르거나 Esc 를 누르면 닫기
  useEffect(() => {
    if (!open) return
    const close = (e) => ref.current && !ref.current.contains(e.target) && setOpen(false)
    const onKey = (e) => e.key === 'Escape' && setOpen(false)
    document.addEventListener('mousedown', close)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('mousedown', close)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  const toggle = () => {
    const next = !open
    setOpen(next)
    // 열어 본 순간 모두 읽음 처리 (목록의 '새 알림' 점은 이번에 열린 동안은 남겨 둔다)
    if (next && data?.unreadCount > 0) {
      setData((d) => ({ ...d, unreadCount: 0 }))
      markNotificationsRead().catch(() => {})
    }
    if (!next) setData((d) => d && { ...d, items: d.items.map((i) => ({ ...i, unread: false })) })
  }

  const go = (item) => {
    setOpen(false)
    navigate(item.type === 'FOLLOW' ? `/users/${item.actorId}` : `/n/${item.noteId}`)
  }

  const unread = data?.unreadCount ?? 0

  return (
    <div className="bell" ref={ref}>
      <button
        type="button"
        className="icon-btn show bell-btn"
        onClick={toggle}
        aria-label={unread > 0 ? `알림 ${unread}개 새로 옴` : '알림'}
        aria-expanded={open}
        title="알림"
      >
        <Bell size={17} />
        {unread > 0 && <span className="bell-dot">{unread > 9 ? '9+' : unread}</span>}
      </button>

      <AnimatePresence>
        {open && (
          <motion.div
            className="bell-pop"
            role="dialog"
            aria-label="알림"
            initial={{ opacity: 0, y: -6, scale: 0.98 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: -6, scale: 0.98 }}
            transition={{ duration: 0.15 }}
          >
            <div className="bell-head"><b>알림</b></div>
            {!data || data.items.length === 0 ? (
              <div className="bell-empty">
                <Bell size={22} />
                <p>아직 알림이 없어요.<br />공개로 남긴 기록에 공감이나 댓글이 달리면 여기에서 알려 드려요.</p>
              </div>
            ) : (
              <ul className="bell-list">
                {data.items.map((item, i) => {
                  const Icon = ICON[item.type]
                  return (
                    <li key={`${item.type}-${item.actorId}-${item.createdAt}-${i}`}>
                      <button type="button" className={item.unread ? 'unread' : ''} onClick={() => go(item)}>
                        <span className="bell-avatar">
                          <Avatar name={item.actorNickname} size={34} />
                          <span className={`bell-kind ${item.type.toLowerCase()}`}><Icon size={10} strokeWidth={3} /></span>
                        </span>
                        <span className="bell-text">
                          <span>{TEXT[item.type](item)}</span>
                          {item.comment && <q>{item.comment}</q>}
                          {!item.comment && item.noteExcerpt && <small className="bell-excerpt">{item.noteExcerpt}</small>}
                          <time dateTime={item.createdAt}>{timeAgo(item.createdAt)}</time>
                        </span>
                      </button>
                    </li>
                  )
                })}
              </ul>
            )}
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  )
}
