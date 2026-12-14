import { Link, NavLink } from 'react-router-dom'
import { BarChart3, BookOpen, Compass, Highlighter, LogOut, Moon, NotebookPen, Search, Sun } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { logout } from '../api.js'
import NotificationBell from './NotificationBell.jsx'
import { Avatar } from './PublicNoteCard.jsx'

// 맨 위 헤더
// - 넓은 화면: 메뉴 전체
// - 휴대폰: 로고 + 빠른 검색 + 다크 모드 + 알림 + 내 프로필만 (메뉴는 아래쪽 탭바로)
export default function Header({ theme, toggleTheme, openCommand }) {
  const { user, setUser, authChecked } = useAuth()
  const isMac = typeof navigator !== 'undefined' && /Mac|iPhone|iPad/.test(navigator.platform)

  const handleLogout = async () => {
    await logout().catch(() => {})
    setUser(null)
  }

  return (
    <header className="header">
      <div className="container header-inner">
        <Link to="/" className="logo">
          <span className="logo-mark">
            <BookOpen size={18} strokeWidth={2.2} />
          </span>
          <strong>다독다독</strong>
        </Link>

        <nav className="header-right" aria-label="상단 메뉴">
          {/* ⌘K 빠른 메뉴 열기 */}
          <button type="button" className="cmdk-trigger" onClick={openCommand} aria-label="빠른 검색 열기">
            <Search size={15} />
            <span className="nav-label">검색</span>
            <kbd className="nav-label">{isMac ? '⌘' : 'Ctrl'} K</kbd>
          </button>

          <NavLink to="/feed" className="nav-link desktop-only" title="둘러보기">
            <Compass size={15} /> <span>둘러보기</span>
          </NavLink>
          {authChecked && user && (
            <>
              <NavLink to="/notes" className="nav-link desktop-only" title="독서노트">
                <NotebookPen size={15} /> <span>독서노트</span>
              </NavLink>
              <NavLink to="/quotes" className="nav-link desktop-only" title="문장 수집">
                <Highlighter size={15} /> <span>문장</span>
              </NavLink>
              <NavLink to="/stats" className="nav-link desktop-only" title="통계">
                <BarChart3 size={15} /> <span>통계</span>
              </NavLink>
            </>
          )}

          <button
            type="button"
            className="icon-btn show theme-btn"
            onClick={toggleTheme}
            aria-label={theme === 'dark' ? '밝은 화면으로 바꾸기' : '어두운 화면으로 바꾸기'}
            title={theme === 'dark' ? '밝은 화면' : '어두운 화면'}
          >
            {theme === 'dark' ? <Sun size={17} /> : <Moon size={17} />}
          </button>

          {!authChecked ? null : user ? (
            <>
              <NotificationBell />
              {/* 닉네임을 누르면 내 프로필 (설정은 프로필 안에). 좁은 화면에서는 동그라미만 */}
              <Link to={`/users/${user.id}`} className="greeting" title="내 프로필">
                <Avatar name={user.nickname} size={26} />
                <span className="nav-label"><b>{user.nickname}</b></span>
              </Link>
              <button className="btn btn-ghost desktop-only" onClick={handleLogout} title="로그아웃">
                <LogOut size={15} /> <span>로그아웃</span>
              </button>
            </>
          ) : (
            <Link className="btn btn-primary desktop-only" to="/login">
              로그인
            </Link>
          )}
        </nav>
      </div>
    </header>
  )
}
