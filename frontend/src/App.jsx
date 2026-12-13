import { createContext, useContext, useEffect, useState } from 'react'
import { Route, Routes } from 'react-router-dom'
import Header from './components/Header.jsx'
import SearchPage from './pages/SearchPage.jsx'
import BookDetailPage from './pages/BookDetailPage.jsx'
import NotesPage from './pages/NotesPage.jsx'
import NoteBookPage from './pages/NoteBookPage.jsx'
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

  return (
    <AuthContext.Provider value={{ user, setUser, authChecked }}>
      <div className="app">
        <Header />
        <main className="container">
          <Routes>
            <Route path="/" element={<SearchPage />} />
            <Route path="/books/:isbn" element={<BookDetailPage />} />
            <Route path="/notes" element={<NotesPage />} />
            <Route path="/notes/book" element={<NoteBookPage />} />
          </Routes>
        </main>
        <footer className="footer">
          <small>© 다독다독 · 도서 정보 제공 Kakao</small>
        </footer>
      </div>
    </AuthContext.Provider>
  )
}
