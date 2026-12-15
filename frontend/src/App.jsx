import { Suspense, createContext, lazy, useContext, useEffect, useState } from 'react'
import { Link, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { MotionConfig, motion } from 'motion/react'
import Header from './components/Header.jsx'
import TabBar from './components/TabBar.jsx'
import CommandMenu from './components/CommandMenu.jsx'
import { useTheme } from './theme.js'
import Toaster from './components/Toaster.jsx'
import ConfirmDialog from './components/ConfirmDialog.jsx'
import VerifyBanner from './components/VerifyBanner.jsx'
import ErrorBoundary from './components/ErrorBoundary.jsx'
import { fetchMe } from './api.js'

// 페이지는 처음 들어갈 때 불러온다 (첫 화면이 가벼워진다)
const SearchPage = lazy(() => import('./pages/SearchPage.jsx'))
const BookDetailPage = lazy(() => import('./pages/BookDetailPage.jsx'))
const NotesPage = lazy(() => import('./pages/NotesPage.jsx'))
const NoteBookPage = lazy(() => import('./pages/NoteBookPage.jsx'))
const StatsPage = lazy(() => import('./pages/StatsPage.jsx'))
const FeedPage = lazy(() => import('./pages/FeedPage.jsx'))
const NicknamePage = lazy(() => import('./pages/NicknamePage.jsx'))
const QuotesPage = lazy(() => import('./pages/QuotesPage.jsx'))
const LoginPage = lazy(() => import('./pages/LoginPage.jsx'))
const SettingsPage = lazy(() => import('./pages/SettingsPage.jsx'))
const ProfilePage = lazy(() => import('./pages/ProfilePage.jsx'))
const NotePage = lazy(() => import('./pages/NotePage.jsx'))
const ForgotPasswordPage = lazy(() => import('./pages/ForgotPasswordPage.jsx'))
const ResetPasswordPage = lazy(() => import('./pages/ResetPasswordPage.jsx'))
const VerifyEmailPage = lazy(() => import('./pages/VerifyEmailPage.jsx'))
const PrivacyPage = lazy(() => import('./pages/PrivacyPage.jsx'))

// 로그인한 사용자 정보를 어느 컴포넌트에서든 꺼내 쓸 수 있게 하는 Context
const AuthContext = createContext(null)
export const useAuth = () => useContext(AuthContext)

export default function App() {
  const [user, setUser] = useState(null)       // { id, nickname } 또는 null
  const [authChecked, setAuthChecked] = useState(false)
  const { theme, toggle: toggleTheme } = useTheme()
  const [commandOpen, setCommandOpen] = useState(false) // ⌘K 빠른 메뉴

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
      {/* 기기에서 '동작 줄이기'를 켠 사람에게는 애니메이션을 끈다 */}
      <MotionConfig reducedMotion="user">
      <div className="app">
        {/* 키보드 사용자를 위한 '본문으로 건너뛰기' (Tab 을 처음 누르면 보인다) */}
        <a href="#main" className="skip-link">본문으로 건너뛰기</a>
        <Header theme={theme} toggleTheme={toggleTheme} openCommand={() => setCommandOpen(true)} />
        <VerifyBanner />
        <main className="container" id="main" tabIndex={-1}>
          <ErrorBoundary resetKey={pathname}>
          {/* 페이지가 바뀔 때마다 살짝 떠오르며 나타난다 (motion) */}
          <motion.div
            key={pathname}
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.25, ease: [0.2, 0.8, 0.2, 1] }}
          >
          <Suspense fallback={<div className="page-loading" aria-hidden />}>
          <Routes>
            <Route path="/" element={<SearchPage />} />
            <Route path="/books/:isbn" element={<BookDetailPage />} />
            <Route path="/notes" element={<NotesPage />} />
            <Route path="/notes/book" element={<NoteBookPage />} />
            <Route path="/quotes" element={<QuotesPage />} />
            <Route path="/stats" element={<StatsPage />} />
            <Route path="/feed" element={<FeedPage />} />
            <Route path="/welcome" element={<NicknamePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/settings" element={<SettingsPage />} />
            <Route path="/users/:id" element={<ProfilePage />} />
            <Route path="/n/:id" element={<NotePage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/reset-password" element={<ResetPasswordPage />} />
            <Route path="/verify-email" element={<VerifyEmailPage />} />
            <Route path="/privacy" element={<PrivacyPage />} />
          </Routes>
          </Suspense>
          </motion.div>
          </ErrorBoundary>
        </main>
        <footer className="footer">
          <small>© 다독다독 · 도서 정보 제공 Kakao · <Link to="/privacy">개인정보처리방침</Link></small>
        </footer>
        <TabBar />
        <Toaster />
        <ConfirmDialog />
        <CommandMenu open={commandOpen} setOpen={setCommandOpen} theme={theme} toggleTheme={toggleTheme} />
      </div>
      </MotionConfig>
    </AuthContext.Provider>
  )
}
