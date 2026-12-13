import { Link, NavLink } from 'react-router-dom'
import { BarChart3, BookOpen, Compass, Highlighter, LogOut, NotebookPen } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { KAKAO_LOGIN_URL, logout } from '../api.js'

export default function Header() {
  const { user, setUser, authChecked } = useAuth()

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

        <nav className="header-right">
          {/* 둘러보기는 로그인 없이도 */}
          <NavLink to="/feed" className="nav-link" title="둘러보기">
            <Compass size={15} /> <span className="nav-label">둘러보기</span>
          </NavLink>
          {!authChecked ? null : user ? (
            <>
              <NavLink to="/notes" className="nav-link" title="독서노트">
                <NotebookPen size={15} /> <span className="nav-label">독서노트</span>
              </NavLink>
              <NavLink to="/quotes" className="nav-link" title="문장 수집">
                <Highlighter size={15} /> <span className="nav-label">문장</span>
              </NavLink>
              <NavLink to="/stats" className="nav-link" title="통계">
                <BarChart3 size={15} /> <span className="nav-label">통계</span>
              </NavLink>
              {/* 닉네임을 누르면 바꾸러 가기 */}
              <Link to="/welcome" className="greeting" title="닉네임 바꾸기">
                <b>{user.nickname}</b> 님
              </Link>
              <button className="btn btn-ghost" onClick={handleLogout} title="로그아웃">
                <LogOut size={15} /> <span className="nav-label">로그아웃</span>
              </button>
            </>
          ) : (
            <a className="btn btn-kakao" href={KAKAO_LOGIN_URL}>
              카카오로 시작하기
            </a>
          )}
        </nav>
      </div>
    </header>
  )
}
