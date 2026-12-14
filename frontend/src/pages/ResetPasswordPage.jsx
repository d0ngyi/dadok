import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { Eye, EyeOff, KeyRound } from 'lucide-react'
import { confirmPasswordReset } from '../api.js'
import { toast } from '../toast.js'
import PasswordStrength from '../components/PasswordStrength.jsx'

const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,64}$/ // 서버(AuthService)와 같은 규칙

// /reset-password?token=... : 메일의 링크로 들어와서 새 비밀번호 정하기
export default function ResetPasswordPage() {
  const [params] = useSearchParams()
  const token = params.get('token') ?? ''
  const navigate = useNavigate()
  const [password, setPassword] = useState('')
  const [password2, setPassword2] = useState('')
  const [show, setShow] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const ok = PASSWORD_RULE.test(password)
  const same = password2 !== '' && password === password2

  if (!token) {
    return (
      <div className="auth-page">
        <div className="auth-card card">
          <span className="auth-icon"><KeyRound size={24} /></span>
          <h1>링크가 올바르지 않아요</h1>
          <p className="muted">메일에 있는 링크를 그대로 눌러 주세요. 링크가 만료됐다면 다시 받을 수 있어요.</p>
          <Link to="/forgot-password" className="btn btn-primary auth-submit">재설정 링크 다시 받기</Link>
        </div>
      </div>
    )
  }

  const submit = async (e) => {
    e.preventDefault()
    if (!ok || !same || saving) return
    setSaving(true)
    setError('')
    try {
      await confirmPasswordReset(token, password)
      toast('비밀번호를 바꿨어요. 새 비밀번호로 로그인해 주세요.')
      navigate('/login', { replace: true })
    } catch (err) {
      setError(err.message || '잠시 후 다시 시도해 주세요.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card card">
        <span className="auth-icon"><KeyRound size={24} /></span>
        <h1>새 비밀번호 정하기</h1>
        <p className="muted">영문과 숫자를 섞어 8자 이상으로 정해 주세요.</p>
        <form className="auth-form" onSubmit={submit} noValidate>
          <label className="field">
            <span>새 비밀번호</span>
            <div className="password-input">
              <input
                type={show ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                autoComplete="new-password"
                autoFocus
              />
              <button type="button" onClick={() => setShow((v) => !v)} aria-label={show ? '비밀번호 숨기기' : '비밀번호 보기'}>
                {show ? <EyeOff size={16} /> : <Eye size={16} />}
              </button>
            </div>
            {password && !ok && <small className="field-help bad">영문과 숫자를 섞어 8자 이상으로 정해 주세요.</small>}
            {ok && <PasswordStrength password={password} />}
          </label>
          <label className="field">
            <span>새 비밀번호 확인</span>
            <input
              type={show ? 'text' : 'password'}
              value={password2}
              onChange={(e) => setPassword2(e.target.value)}
              autoComplete="new-password"
            />
            {password2 && (
              <small className={`field-help ${same ? 'ok' : 'bad'}`}>{same ? '비밀번호가 같아요.' : '위에 적은 비밀번호와 달라요.'}</small>
            )}
          </label>
          {error && (
            <p className="error">
              {error} <Link to="/forgot-password">다시 받기</Link>
            </p>
          )}
          <button className="btn btn-primary auth-submit" disabled={!ok || !same || saving}>
            {saving ? '바꾸는 중…' : '비밀번호 바꾸기'}
          </button>
        </form>
      </div>
    </div>
  )
}
