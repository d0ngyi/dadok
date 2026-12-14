import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, ChevronRight, KeyRound, LogOut, TriangleAlert, UserRound } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { changePassword, logout, resendVerification, withdraw } from '../api.js'
import { toast } from '../toast.js'
import LoginRequired from '../components/LoginRequired.jsx'

const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,64}$/
const CONFIRM_TEXT = '탈퇴합니다'

// /settings : 내 계정 (닉네임, 비밀번호 변경, 로그아웃, 회원 탈퇴)
export default function SettingsPage() {
  const { user, setUser, authChecked } = useAuth()
  const navigate = useNavigate()

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  const isEmail = user.loginType === 'email'

  const handleLogout = async () => {
    await logout().catch(() => {})
    setUser(null)
    navigate('/')
  }

  return (
    <div className="settings-page">
      <Link to={`/users/${user.id}`} className="link-btn back-link"><ArrowLeft size={15} /> 내 프로필</Link>
      <h1>설정</h1>

      <section className="settings-card card">
        <h2><UserRound size={17} /> 계정</h2>
        <dl className="settings-rows">
          <div>
            <dt>로그인 방식</dt>
            <dd>{isEmail ? `이메일 · ${user.email}` : '카카오'}</dd>
          </div>
          {isEmail && <VerifyRow user={user} />}
          <Link to="/welcome" className="settings-link">
            <dt>닉네임</dt>
            <dd>{user.nickname} <ChevronRight size={16} /></dd>
          </Link>
        </dl>
      </section>

      {isEmail && <PasswordSection />}

      <section className="settings-card card">
        <button className="settings-action" onClick={handleLogout}>
          <LogOut size={16} /> 로그아웃
        </button>
      </section>

      <WithdrawSection isEmail={isEmail} onDone={() => { setUser(null); navigate('/', { replace: true }) }} />
    </div>
  )
}

// 이메일 인증 상태 + 인증 메일 다시 보내기
function VerifyRow({ user }) {
  const [sending, setSending] = useState(false)
  const resend = async () => {
    setSending(true)
    try {
      await resendVerification()
      toast(`${user.email}로 인증 메일을 다시 보냈어요.`)
    } catch (err) {
      toast.error(err.message)
    } finally {
      setSending(false)
    }
  }
  return (
    <div>
      <dt>이메일 인증</dt>
      <dd>
        {user.emailVerified ? (
          <span className="verify-tag ok">인증 완료</span>
        ) : (
          <>
            <span className="verify-tag">인증 전</span>
            <button type="button" className="link-btn" onClick={resend} disabled={sending}>
              {sending ? '보내는 중…' : '인증 메일 다시 보내기'}
            </button>
          </>
        )}
      </dd>
    </div>
  )
}

function PasswordSection() {
  const [current, setCurrent] = useState('')
  const [next, setNext] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const nextOk = PASSWORD_RULE.test(next)

  const submit = async (e) => {
    e.preventDefault()
    if (!current || !nextOk || saving) return
    setSaving(true)
    setError('')
    try {
      await changePassword(current, next)
      setCurrent('')
      setNext('')
      toast('비밀번호를 바꿨어요.')
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <section className="settings-card card">
      <h2><KeyRound size={17} /> 비밀번호 바꾸기</h2>
      <form className="settings-form" onSubmit={submit}>
        <label className="field">
          <span>지금 비밀번호</span>
          <input type="password" value={current} onChange={(e) => setCurrent(e.target.value)} autoComplete="current-password" />
        </label>
        <label className="field">
          <span>새 비밀번호</span>
          <input type="password" value={next} onChange={(e) => setNext(e.target.value)} autoComplete="new-password" placeholder="영문과 숫자를 섞어 8자 이상" />
          {next && !nextOk && <small className="field-help bad">영문과 숫자를 섞어 8자 이상으로 정해 주세요.</small>}
        </label>
        {error && <p className="error">{error}</p>}
        <button className="btn btn-primary" disabled={!current || !nextOk || saving}>{saving ? '바꾸는 중…' : '비밀번호 바꾸기'}</button>
      </form>
    </section>
  )
}

function WithdrawSection({ isEmail, onDone }) {
  const [open, setOpen] = useState(false)
  const [confirm, setConfirm] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const ready = confirm === CONFIRM_TEXT && (!isEmail || password)

  const submit = async (e) => {
    e.preventDefault()
    if (!ready || busy) return
    setBusy(true)
    setError('')
    try {
      await withdraw(isEmail ? password : null)
      toast.info('탈퇴가 끝났어요. 그동안 함께해 주셔서 고마워요.')
      onDone()
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <section className="settings-card card danger-zone">
      <h2><TriangleAlert size={17} /> 회원 탈퇴</h2>
      {!open ? (
        <>
          <p className="muted small">독서노트, 리뷰, 모은 문장, 책장, 통계가 모두 지워지고 되돌릴 수 없어요.</p>
          <button className="btn btn-ghost danger-btn" onClick={() => setOpen(true)}>탈퇴하기</button>
        </>
      ) : (
        <form className="settings-form" onSubmit={submit}>
          <p className="small">
            정말 떠나시나요? 확인을 위해 아래 칸에 <b>{CONFIRM_TEXT}</b> 라고 적어 주세요.
          </p>
          <input value={confirm} onChange={(e) => setConfirm(e.target.value)} placeholder={CONFIRM_TEXT} aria-label="탈퇴 확인 문구" />
          {isEmail && (
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="비밀번호" aria-label="비밀번호" autoComplete="current-password" />
          )}
          {error && <p className="error">{error}</p>}
          <div className="form-actions">
            <button type="button" className="btn btn-ghost" onClick={() => setOpen(false)} disabled={busy}>취소</button>
            <button className="btn danger-solid" disabled={!ready || busy}>{busy ? '지우는 중…' : '모든 기록 지우고 탈퇴'}</button>
          </div>
        </form>
      )}
    </section>
  )
}
