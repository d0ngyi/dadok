import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Command } from 'cmdk'
import { BarChart3, BookOpen, CircleUserRound, Compass, Highlighter, Loader2, Moon, NotebookPen, Search, Settings, Sun } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { useBookSearch } from '../hooks.js'

// ⌘K (윈도우는 Ctrl+K) 빠른 메뉴
// cmdk 오픈소스: 키보드 위/아래로 고르고 Enter 로 이동하는 명령 팔레트 (Linear, Vercel 같은 서비스에서 쓰는 방식)
// - 책 제목을 치면 카카오 책 검색 결과가 바로 뜨고, 고르면 책 상세로 간다
// - 페이지 이동, 다크 모드 전환도 여기서 할 수 있다
export default function CommandMenu({ open, setOpen, theme, toggleTheme }) {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [query, setQuery] = useState('')
  const { results, loading } = useBookSearch(query, { enabled: open, limit: 5 })

  // 단축키로 열고 닫기
  useEffect(() => {
    const onKey = (e) => {
      if (e.key.toLowerCase() === 'k' && (e.metaKey || e.ctrlKey)) {
        e.preventDefault()
        setOpen((v) => !v)
      }
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [setOpen])

  useEffect(() => {
    if (!open) setQuery('')
  }, [open])

  const go = (fn) => {
    setOpen(false)
    fn()
  }

  const pages = [
    ['/feed', '둘러보기', Compass, true],
    ['/notes', '독서노트', NotebookPen, false],
    ['/quotes', '문장 수집', Highlighter, false],
    ['/stats', '독서 통계', BarChart3, false],
    [user ? `/users/${user.id}` : '/', '내 프로필', CircleUserRound, false],
    ['/settings', '설정', Settings, false],
  ].filter(([, , , open]) => open || user)

  return (
    <Command.Dialog
      open={open}
      onOpenChange={setOpen}
      label="빠른 메뉴"
      className="cmdk"
      overlayClassName="cmdk-overlay"
      contentClassName="cmdk-content"
    >
      <div className="cmdk-input">
        <Search size={18} />
        <Command.Input value={query} onValueChange={setQuery} placeholder="책 제목, 페이지 이름을 입력하세요" />
        <kbd>esc</kbd>
      </div>
      <Command.List className="cmdk-list">
        <Command.Empty className="cmdk-empty">
          {loading ? '책을 찾는 중…' : query.trim().length >= 2 ? '찾는 결과가 없어요.' : '두 글자 이상 입력하면 책을 찾아 드려요.'}
        </Command.Empty>

        {(loading || results.length > 0) && (
          <Command.Group heading="책">
            {loading && results.length === 0 && (
              <Command.Loading>
                <div className="cmdk-loading"><Loader2 size={15} className="spin" /> 찾는 중…</div>
              </Command.Loading>
            )}
            {results.map((book) => (
              <Command.Item
                key={book.isbn}
                value={`book-${book.isbn} ${book.title} ${book.author ?? ''}`}
                onSelect={() => go(() => navigate(`/books/${book.isbn}`, { state: { book } }))}
              >
                {book.thumbnailUrl ? <img src={book.thumbnailUrl} alt="" /> : <BookOpen size={16} />}
                <span className="cmdk-book">
                  <b>{book.title}</b>
                  <small>{[book.author, book.publisher].filter(Boolean).join(' · ')}</small>
                </span>
              </Command.Item>
            ))}
          </Command.Group>
        )}

        <Command.Group heading="이동">
          {pages.map(([to, label, Icon]) => (
            <Command.Item key={to} value={`page ${label}`} onSelect={() => go(() => navigate(to))}>
              <Icon size={16} /> {label}
            </Command.Item>
          ))}
        </Command.Group>

        <Command.Group heading="설정">
          <Command.Item value="theme 다크 모드 라이트 모드 테마" onSelect={() => go(toggleTheme)}>
            {theme === 'dark' ? <Sun size={16} /> : <Moon size={16} />}
            {theme === 'dark' ? '밝은 화면으로' : '어두운 화면으로'}
          </Command.Item>
        </Command.Group>
      </Command.List>
    </Command.Dialog>
  )
}
