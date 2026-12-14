import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { KeyRound, MailCheck } from 'lucide-react'
import { requestPasswordReset } from '../api.js'

const EMAIL_RULE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/

// /forgot-password : 가입한 이메일로 비밀번호 재설정 링크 받기
// 가입 안 된 이메일이어도 같은 안내를 보여 준다 (어떤 이메일이 가입돼 있는지 알 수 없게)
export default function ForgotPasswordPage() {
  const { state } = useLocation()
  const [email, setEmail] = useState(state?.email ?? '')
  const [sent, setSent] = useState(false)
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')
  const ok = EMAIL_RULE.test(email.trim())

  const submit = async (e) => {
    e.preventDefault()
    if (!ok || sending) return
    setSending(true)
    setError('')
    try {
      await requestPasswordReset(email.trim())
      setSent(true)
    } catch (err) {
      setError(err.message || '잠시 후 다시 시도해 주세요.')
    } finally {
      setSending(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card card">
        <span className="auth-icon">{sent ? <MailCheck size={24} /> : <KeyRound size={24} />}</span>
        {sent ? (
          <>
            <h1>메일함을 확인해 주세요</h1>
            <p className="muted">
              <b>{email.trim()}</b>(으)로 가입된 계정이 있으면 비밀번호 재설정 링크를 보냈어요.
              링크는 30분 동안 한 번만 쓸 수 있어요.
            </p>
            <p className="auth-note">메일이 안 보이면 스팸함도 확인해 주세요. 카카오로 가입했다면 카카오 로그인을 이용해 주세요.</p>
            <button type="button" className="btn btn-ghost auth-submit" onClick={() => setSent(false)}>다른 이메일로 다시 받기</button>
            <Link to="/login" className="btn btn-primary auth-submit">로그인으로 돌아가기</Link>
          </>
        ) : (
          <>
            <h1>비밀번호 찾기</h1>
            <p className="muted">가입한 이메일을 적으면 새 비밀번호를 정할 수 있는 링크를 보내 드려요.</p>
            <form className="auth-form" onSubmit={submit} noValidate>
              <label className="field">
                <span>이메일</span>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  autoComplete="email"
                  autoFocus
                />
              </label>
              {error && <p className="error">{error}</p>}
              <button className="btn btn-primary auth-submit" disabled={!ok || sending}>
                {sending ? '보내는 중…' : '재설정 링크 받기'}
              </button>
            </form>
            <Link to="/login" className="auth-forgot center-link">로그인으로 돌아가기</Link>
          </>
        )}
      </div>
    </div>
  )
}
