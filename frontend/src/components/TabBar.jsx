import { NavLink, useLocation } from 'react-router-dom'
import { motion } from 'motion/react'
import { CircleUserRound, Compass, Highlighter, LogIn, NotebookPen, Search } from 'lucide-react'
import { useAuth } from '../App.jsx'

// 휴대폰 화면 아래쪽 탭바 (넓은 화면에서는 CSS 로 숨긴다)
// 엄지손가락이 닿는 곳에 주요 메뉴를 두는 요즘 모바일 앱 방식
export default function TabBar() {
  const { user, authChecked } = useAuth()
  const { pathname } = useLocation()
  if (!authChecked) return null

  const tabs = user
    ? [
        ['/', '검색', Search],
        ['/feed', '둘러보기', Compass],
        ['/notes', '독서노트', NotebookPen],
        ['/quotes', '문장', Highlighter],
        // 통계·설정은 '나'(내 프로필) 안에서
        [`/users/${user.id}`, '나', CircleUserRound],
      ]
    : [
        ['/', '검색', Search],
        ['/feed', '둘러보기', Compass],
        ['/login', '로그인', LogIn],
      ]

  // /notes/book 처럼 아래 주소에 있어도 독서노트 탭을 켜 둔다 (홈 '/'은 정확히 같을 때만)
  const isActive = (to) => {
    if (to === '/') return pathname === '/' || pathname.startsWith('/books')
    if (to.startsWith('/users/')) return pathname === to || pathname === '/stats' || pathname === '/settings'
    return pathname.startsWith(to)
  }

  return (
    <nav className="tabbar" aria-label="주요 메뉴">
      {tabs.map(([to, label, Icon]) => {
        const active = isActive(to)
        return (
          <NavLink key={to} to={to} className={`tab ${active ? 'on' : ''}`} aria-current={active ? 'page' : undefined}>
            {/* 켜진 탭 뒤의 동그란 배경이 탭 사이를 부드럽게 미끄러져 간다 (motion 의 layoutId) */}
            {active && <motion.span layoutId="tab-pill" className="tab-pill" transition={{ type: 'spring', stiffness: 500, damping: 38 }} />}
            <Icon size={20} strokeWidth={active ? 2.4 : 2} />
            <span>{label}</span>
          </NavLink>
        )
      })}
    </nav>
  )
}
