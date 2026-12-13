import { BookMarked } from 'lucide-react'
import { KAKAO_LOGIN_URL } from '../api.js'

export default function LoginRequired() {
  return (
    <div className="login-prompt card notes-login">
      <BookMarked size={32} />
      <h2>나만의 독서노트</h2>
      <p>로그인하면 읽은 책과 기록을 차곡차곡 모아 둘 수 있어요.</p>
      <a className="btn btn-kakao" href={KAKAO_LOGIN_URL}>카카오로 시작하기</a>
    </div>
  )
}
