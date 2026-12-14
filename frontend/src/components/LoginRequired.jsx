import { Link, useLocation } from 'react-router-dom'
import { BookMarked } from 'lucide-react'

export default function LoginRequired() {
  const { pathname, search } = useLocation() // 로그인하고 이 화면으로 돌아오게
  return (
    <div className="login-prompt card notes-login">
      <BookMarked size={32} />
      <h2>나만의 독서노트</h2>
      <p>로그인하면 읽은 책과 기록을 차곡차곡 모아 둘 수 있어요.</p>
      <Link className="btn btn-primary" to="/login" state={{ from: pathname + search }}>로그인하고 시작하기</Link>
    </div>
  )
}
