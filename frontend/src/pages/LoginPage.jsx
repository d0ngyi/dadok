import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { BookOpen, Check, Eye, EyeOff, Loader2, X } from 'lucide-react'
import PasswordStrength from '../components/PasswordStrength.jsx'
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
  const { state, search } = useLocation()
  const [mode, setMode] = useState('login') // 'login' | 'signup'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [password2, setPassword2] = useState('') // 비밀번호 확인 (가입)
  const [nickname, setNickname] = useState('')
  const [agreePrivacy, setAgreePrivacy] = useState(false)
  const [agreeAge, setAgreeAge] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  const [saving, setSaving] = useState(false)
  // 카카오 로그인에 실패하면 서버가 /login?error 로 돌려보내요
  const [error, setError] = useState(() =>
    new URLSearchParams(search).has('error') ? '카카오 로그인에 실패했어요. 잠시 뒤 다시 시도해 주세요.' : '',
  )
  const isSignup = mode === 'signup'
  const { check, checking } = useNicknameCheck(nickname, isSignup)

  if (!authChecked) return null
  if (user) return <Navigate to={state?.from ?? '/'} replace /> // 이미 로그인했으면 돌려보내기

  const emailOk = EMAIL_RULE.test(email.trim())
  const passwordOk = PASSWORD_RULE.test(password)
  const sameOk = password2 !== '' && password === password2
  const agreedAll = agreePrivacy && agreeAge
  const canSubmit = isSignup
    ? emailOk && passwordOk && sameOk && check?.available && !checking && agreedAll
    : email.trim() && password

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
        ? await signup(email.trim(), password, nickname.trim(), agreePrivacy, agreeAge)
        : await loginWithEmail(email.trim(), password)
      setUser(me)
      toast(isSignup ? `${me.nickname} 님, 환영해요! ${me.email}로 인증 메일을 보냈어요.` : `${me.nickname} 님, 다시 만나 반가워요.`)
      navigate(state?.from ?? (isSignup ? '/notes' : '/'), { replace: true })
    } catch (err) {
      setError(err.message || '잠시 후 다시 시도해 주세요.')
      setPassword('')
      setPassword2('')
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
            {isSignup && password && !passwordOk && (
              <small className="field-help bad">영문과 숫자를 섞어 8자 이상으로 정해 주세요.</small>
            )}
            {isSignup && passwordOk && <PasswordStrength password={password} />}
          </label>

          {isSignup && (
            <label className="field">
              <span>비밀번호 확인</span>
              <input
                type={showPassword ? 'text' : 'password'}
                value={password2}
                onChange={(e) => setPassword2(e.target.value)}
                placeholder="한 번 더 입력해 주세요"
                autoComplete="new-password"
              />
              {password2 && (
                <small className={`field-help ${sameOk ? 'ok' : 'bad'}`}>
                  {sameOk ? '비밀번호가 같아요.' : '위에 적은 비밀번호와 달라요.'}
                </small>
              )}
            </label>
          )}

          {!isSignup && (
            <Link to="/forgot-password" state={{ email: email.trim() }} className="auth-forgot">비밀번호를 잊으셨나요?</Link>
          )}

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

          {isSignup && (
            <fieldset className="agree-box">
              <legend className="sr-only">약관 동의</legend>
              <label className="agree-all">
                <input
                  type="checkbox"
                  checked={agreedAll}
                  onChange={(e) => {
                    setAgreePrivacy(e.target.checked)
                    setAgreeAge(e.target.checked)
                  }}
                />
                <b>모두 동의해요</b>
              </label>
              <label>
                <input type="checkbox" checked={agreePrivacy} onChange={(e) => setAgreePrivacy(e.target.checked)} />
                <span>[필수] 개인정보 수집·이용에 동의해요</span>
                <Link to="/privacy" target="_blank" className="agree-view">보기</Link>
              </label>
              <label>
                <input type="checkbox" checked={agreeAge} onChange={(e) => setAgreeAge(e.target.checked)} />
                <span>[필수] 만 14세 이상이에요</span>
              </label>
            </fieldset>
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
