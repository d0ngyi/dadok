import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { BookOpen, Check, Eye, EyeOff, Loader2, X } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { KAKAO_LOGIN_URL, loginWithEmail, signup } from '../api.js'
import { useNicknameCheck } from '../hooks.js'
import { toast } from '../toast.js'

const EMAIL_RULE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/
const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,64}$/ // 서버(AuthService)와 같은 규칙

// /login : 이메일 로그인 + 회원가입 + 카카오 로그인
// 다른 화면에서 넘어왔으면 (state.from) 로그인 뒤 그 화면으로 돌아간다
export default function LoginPage() {
  const { user, setUser, authChecked } = useAuth()
  const navigate = useNavigate()
  const { state } = useLocation()
  const [mode, setMode] = useState('login') // 'login' | 'signup'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [nickname, setNickname] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const isSignup = mode === 'signup'
  const { check, checking } = useNicknameCheck(nickname, isSignup)

  if (!authChecked) return null
  if (user) return <Navigate to={state?.from ?? '/'} replace /> // 이미 로그인했으면 돌려보내기

  const emailOk = EMAIL_RULE.test(email.trim())
  const passwordOk = PASSWORD_RULE.test(password)
  const canSubmit = isSignup ? emailOk && passwordOk && check?.available && !checking : email.trim() && password

  const switchMode = (next) => {
    setMode(next)
    setError('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!canSubmit || saving) return
    setSaving(true)
    setError('')
    try {
      const me = isSignup
        ? await signup(email.trim(), password, nickname.trim())
        : await loginWithEmail(email.trim(), password)
      setUser(me)
      toast(isSignup ? `${me.nickname} 님, 환영해요!` : `${me.nickname} 님, 다시 만나 반가워요.`)
      navigate(state?.from ?? (isSignup ? '/notes' : '/'), { replace: true })
    } catch (err) {
      setError(err.message || '잠시 후 다시 시도해 주세요.')
      setPassword('')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card card">
        <Link to="/" className="auth-logo">
          <span className="logo-mark big"><BookOpen size={22} /></span>
        </Link>
        <h1>{isSignup ? '다독다독 시작하기' : '다시 만나 반가워요'}</h1>
        <p className="muted">{isSignup ? '이메일로 1분 만에 가입할 수 있어요.' : '읽은 책과 기록이 기다리고 있어요.'}</p>

        <div className="seg auth-seg" role="tablist">
          <button type="button" className={!isSignup ? 'on' : ''} onClick={() => switchMode('login')}>로그인</button>
          <button type="button" className={isSignup ? 'on' : ''} onClick={() => switchMode('signup')}>회원가입</button>
        </div>

        <form className="auth-form" onSubmit={handleSubmit} noValidate>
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
            {isSignup && email && !emailOk && <small className="field-help bad">이메일 형식을 확인해 주세요.</small>}
          </label>

          <label className="field">
            <span>비밀번호</span>
            <div className="password-input">
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder={isSignup ? '영문과 숫자를 섞어 8자 이상' : '비밀번호'}
                autoComplete={isSignup ? 'new-password' : 'current-password'}
              />
              <button
                type="button"
                onClick={() => setShowPassword((v) => !v)}
                aria-label={showPassword ? '비밀번호 숨기기' : '비밀번호 보기'}
              >
                {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
              </button>
            </div>
            {isSignup && password && (
              <small className={`field-help ${passwordOk ? 'ok' : 'bad'}`}>
                {passwordOk ? '안전한 비밀번호예요.' : '영문과 숫자를 섞어 8자 이상으로 정해 주세요.'}
              </small>
            )}
          </label>

          {isSignup && (
            <label className="field">
              <span>닉네임</span>
              <div className={`nickname-input ${check ? (check.available ? 'ok' : 'bad') : ''}`}>
                <input
                  value={nickname}
                  onChange={(e) => setNickname(e.target.value)}
                  maxLength={12}
                  placeholder="리뷰와 노트에 보일 이름 (2~12자)"
                />
                {checking ? (
                  <Loader2 size={16} className="spin" />
                ) : check ? (
                  check.available ? <Check size={16} /> : <X size={16} />
                ) : null}
              </div>
              {check && <small className={`field-help ${check.available ? 'ok' : 'bad'}`}>{check.message}</small>}
            </label>
          )}

          {error && <p className="error">{error}</p>}

          <button className="btn btn-primary auth-submit" disabled={!canSubmit || saving}>
            {saving ? '잠시만요…' : isSignup ? '가입하고 시작하기' : '로그인'}
          </button>
        </form>

        <div className="auth-divider"><span>또는</span></div>
        <a className="btn btn-kakao auth-submit" href={KAKAO_LOGIN_URL}>카카오로 계속하기</a>
      </div>
    </div>
  )
}
