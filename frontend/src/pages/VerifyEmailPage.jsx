import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Loader2, MailCheck, MailX } from 'lucide-react'
import { verifyEmail } from '../api.js'
import { useAuth } from '../App.jsx'

// /verify-email?token=... : 메일의 인증 링크를 누르면 오는 화면
export default function VerifyEmailPage() {
  const [params] = useSearchParams()
  const token = params.get('token') ?? ''
  const { user, setUser } = useAuth()
  const [state, setState] = useState(token ? 'loading' : 'error') // loading | done | error
  const [message, setMessage] = useState(token ? '' : '링크가 올바르지 않아요.')
  const sentOnce = useRef(false) // 개발 모드에서 두 번 실행돼도 한 번만 보낸다

  useEffect(() => {
    if (!token || sentOnce.current) return
    sentOnce.current = true
    verifyEmail(token)
      .then((me) => {
        setState('done')
        // 같은 계정으로 로그인해 있으면 화면의 안내 띠를 바로 없앤다
        if (user && user.id === me.id) setUser((u) => ({ ...u, emailVerified: true }))
      })
      .catch((err) => {
        setState('error')
        setMessage(err.message)
      })
  }, [token, user, setUser])

  return (
    <div className="auth-page">
      <div className="auth-card card">
        {state === 'loading' && (
          <>
            <span className="auth-icon"><Loader2 size={24} className="spin" /></span>
            <h1>인증하는 중…</h1>
          </>
        )}
        {state === 'done' && (
          <>
            <span className="auth-icon ok"><MailCheck size={24} /></span>
            <h1>이메일 인증을 마쳤어요</h1>
            <p className="muted">이제 비밀번호를 잊어도 이 이메일로 찾을 수 있어요.</p>
            <Link to={user ? '/' : '/login'} className="btn btn-primary auth-submit">{user ? '다독다독으로' : '로그인하기'}</Link>
          </>
        )}
        {state === 'error' && (
          <>
            <span className="auth-icon bad"><MailX size={24} /></span>
            <h1>인증하지 못했어요</h1>
            <p className="muted">{message}</p>
            <Link to={user ? '/settings' : '/login'} className="btn btn-primary auth-submit">
              {user ? '설정에서 인증 메일 다시 받기' : '로그인하기'}
            </Link>
          </>
        )}
      </div>
    </div>
  )
}
