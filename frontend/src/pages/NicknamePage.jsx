import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Check, Loader2, Sparkles, X } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { checkNickname, updateNickname } from '../api.js'
import LoginRequired from '../components/LoginRequired.jsx'

// /welcome : 닉네임 정하기
// - 처음 로그인한 사람은 자동으로 이 화면에 온다 (App.jsx 참고)
// - 헤더에서 내 닉네임을 누르면 바꾸러 올 수도 있다
export default function NicknamePage() {
  const { user, setUser, authChecked } = useAuth()
  const navigate = useNavigate()
  const isFirst = user && !user.nicknameSet

  const [nickname, setNickname] = useState(user?.nickname ?? '')
  const [check, setCheck] = useState(null) // { available, message }
  const [checking, setChecking] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  // 로그인 정보가 늦게 오면 그때 카카오 닉네임으로 채워 두기
  useEffect(() => {
    if (user && !nickname) setNickname(user.nickname)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user])

  // 입력이 멈추고 0.4초 뒤에 서버에 "쓸 수 있는 닉네임인지" 물어본다
  useEffect(() => {
    const value = nickname.trim()
    if (!value) {
      setCheck(null)
      return
    }
    let ignore = false
    setChecking(true)
    const timer = setTimeout(() => {
      checkNickname(value)
        .then((result) => !ignore && setCheck(result))
        .catch(() => !ignore && setCheck(null))
        .finally(() => !ignore && setChecking(false))
    }, 400)
    return () => {
      ignore = true
      clearTimeout(timer)
    }
  }, [nickname])

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!check?.available) return
    setSaving(true)
    setError('')
    try {
      const updated = await updateNickname(nickname.trim())
      setUser(updated) // 헤더 등 모든 화면의 닉네임이 바로 바뀐다
      navigate(isFirst ? '/notes' : -1)
    } catch (err) {
      setError(err.status === 400 ? '쓸 수 없는 닉네임이에요. 다른 닉네임을 골라 주세요.' : '저장하지 못했어요.')
    } finally {
      setSaving(false)
    }
  }

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  return (
    <div className="nickname-page">
      <form className="nickname-card card" onSubmit={handleSubmit}>
        <span className="logo-mark big"><Sparkles size={22} /></span>
        <h1>{isFirst ? '다독다독에 오신 걸 환영해요!' : '닉네임 바꾸기'}</h1>
        <p className="muted">
          {isFirst
            ? '리뷰와 독서노트에 보일 닉네임을 정해 주세요. 나중에 언제든 바꿀 수 있어요.'
            : '리뷰와 공개 독서노트에 보이는 이름이에요.'}
        </p>

        <label className="field">
          <span>닉네임</span>
          <div className={`nickname-input ${check ? (check.available ? 'ok' : 'bad') : ''}`}>
            <input
              value={nickname}
              onChange={(e) => setNickname(e.target.value)}
              maxLength={12}
              placeholder="2~12자"
              autoFocus
            />
            {checking ? (
              <Loader2 size={16} className="spin" />
            ) : check ? (
              check.available ? <Check size={16} /> : <X size={16} />
            ) : null}
          </div>
        </label>
        <p className={`nickname-help ${check && !check.available ? 'bad' : ''}`}>
          {check?.message ?? '한글, 영문, 숫자, _ 로 2~12자'}
        </p>
        {error && <p className="error">{error}</p>}

        <button className="btn btn-primary" disabled={!check?.available || checking || saving}>
          {saving ? '저장하는 중…' : isFirst ? '시작하기' : '저장'}
        </button>
        {!isFirst && (
          <button type="button" className="btn btn-ghost" onClick={() => navigate(-1)}>취소</button>
        )}
      </form>
    </div>
  )
}
