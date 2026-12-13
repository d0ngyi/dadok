import { createContext, useContext, useEffect, useState } from 'react'
import { Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import Header from './components/Header.jsx'
import Toaster from './components/Toaster.jsx'
import ErrorBoundary from './components/ErrorBoundary.jsx'
import SearchPage from './pages/SearchPage.jsx'
import BookDetailPage from './pages/BookDetailPage.jsx'
import NotesPage from './pages/NotesPage.jsx'
import NoteBookPage from './pages/NoteBookPage.jsx'
import StatsPage from './pages/StatsPage.jsx'
import FeedPage from './pages/FeedPage.jsx'
import NicknamePage from './pages/NicknamePage.jsx'
import QuotesPage from './pages/QuotesPage.jsx'
import { fetchMe } from './api.js'

// 로그인한 사용자 정보를 어느 컴포넌트에서든 꺼내 쓸 수 있게 하는 Context
const AuthContext = createContext(null)
export const useAuth = () => useContext(AuthContext)

export default function App() {
  const [user, setUser] = useState(null)       // { id, nickname } 또는 null
  const [authChecked, setAuthChecked] = useState(false)

  // 처음 열릴 때 "나 로그인 돼 있나?"를 서버에 물어본다.
  useEffect(() => {
    fetchMe()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setAuthChecked(true))
  }, [])

  // 닉네임을 아직 안 정한 사람은 어느 화면에 있든 닉네임 설정 화면으로 보낸다
  const navigate = useNavigate()
  const { pathname } = useLocation()
  useEffect(() => {
    if (user && !user.nicknameSet && pathname !== '/welcome') {
      navigate('/welcome', { replace: true })
    }
  }, [user, pathname, navigate])

  return (
    <AuthContext.Provider value={{ user, setUser, authChecked }}>
      <div className="app">
        <Header />
        <main className="container">
          <ErrorBoundary resetKey={pathname}>
          <Routes>
            <Route path="/" element={<SearchPage />} />
            <Route path="/books/:isbn" element={<BookDetailPage />} />
            <Route path="/notes" element={<NotesPage />} />
            <Route path="/notes/book" element={<NoteBookPage />} />
            <Route path="/quotes" element={<QuotesPage />} />
            <Route path="/stats" element={<StatsPage />} />
            <Route path="/feed" element={<FeedPage />} />
            <Route path="/welcome" element={<NicknamePage />} />
          </Routes>
          </ErrorBoundary>
        </main>
        <footer className="footer">
          <small>© 다독다독 · 도서 정보 제공 Kakao</small>
        </footer>
        <Toaster />
      </div>
    </AuthContext.Provider>
  )
}
