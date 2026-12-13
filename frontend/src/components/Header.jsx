import { Link, NavLink } from 'react-router-dom'
import { BookOpen, LogOut, NotebookPen } from 'lucide-react'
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
          {!authChecked ? null : user ? (
            <>
              <NavLink to="/notes" className="nav-link">
                <NotebookPen size={15} /> 독서노트
              </NavLink>
              <span className="greeting">
                <b>{user.nickname}</b> 님
              </span>
              <button className="btn btn-ghost" onClick={handleLogout}>
                <LogOut size={15} /> 로그아웃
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
