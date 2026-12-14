import { useState } from 'react'
import { MailWarning, X } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { resendVerification } from '../api.js'
import { toast } from '../toast.js'

const DISMISS_KEY = 'dadok-verify-banner-hidden'

// 이메일로 가입하고 아직 인증하지 않은 사람에게 보이는 얇은 안내 띠 (닫으면 이번 접속 동안 숨김)
export default function VerifyBanner() {
  const { user } = useAuth()
  const [hidden, setHidden] = useState(() => sessionStorage.getItem(DISMISS_KEY) === '1')
  const [sending, setSending] = useState(false)
  if (!user || user.loginType !== 'email' || user.emailVerified || hidden) return null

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
    <div className="verify-banner" role="status">
      <div className="container verify-inner">
        <MailWarning size={16} />
        <span>
          <b>이메일 인증이 남았어요.</b> {user.email} 메일함의 링크를 눌러 주세요. 인증해야 비밀번호를 잊었을 때 찾을 수 있어요.
        </span>
        <button type="button" className="verify-resend" onClick={resend} disabled={sending}>
          {sending ? '보내는 중…' : '다시 보내기'}
        </button>
        <button
          type="button"
          className="verify-close"
          aria-label="안내 닫기"
          onClick={() => {
            sessionStorage.setItem(DISMISS_KEY, '1')
            setHidden(true)
          }}
        >
          <X size={15} />
        </button>
      </div>
    </div>
  )
}
