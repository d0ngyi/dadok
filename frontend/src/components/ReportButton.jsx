import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Flag } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { report } from '../api.js'
import { toast } from '../toast.js'

const REASONS = [
  ['SPAM', '광고·도배'],
  ['ABUSE', '욕설·혐오 표현'],
  ['SPOILER', '스포일러'],
  ['OTHER', '기타 부적절한 내용'],
]

// 신고 버튼 (깃발). 누르면 이유를 고르는 작은 메뉴가 열린다.
// 신고하면 내 화면에서는 바로 숨기고(onReported), 3명 이상 신고하면 서버가 모두에게서 숨긴다.
export default function ReportButton({ targetType, targetId, onReported }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  const ref = useRef(null)

  // 메뉴 바깥을 누르면 닫기
  useEffect(() => {
    if (!open) return
    const close = (e) => ref.current && !ref.current.contains(e.target) && setOpen(false)
    const onKey = (e) => e.key === 'Escape' && setOpen(false) // Esc 키로도 닫기
    document.addEventListener('mousedown', close)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('mousedown', close)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  const toggle = () => {
    if (!user) {
      toast.info('신고하려면 로그인이 필요해요.', {
        action: { label: '로그인', onClick: () => navigate('/login', { state: { from: window.location.pathname } }) },
      })
      return
    }
    setOpen((v) => !v)
  }

  const send = async (reason) => {
    setOpen(false)
    try {
      await report(targetType, targetId, reason)
      toast('신고했어요. 이 글은 이제 보이지 않아요.')
      onReported?.()
    } catch (err) {
      toast.error(err.status === 409 ? '이미 신고한 글이에요.' : err.message || '신고하지 못했어요.')
    }
  }

  return (
    <span className="report" ref={ref}>
      <button type="button" className="icon-btn show report-btn" onClick={toggle} aria-label="신고" title="신고" aria-expanded={open}>
        <Flag size={14} />
      </button>
      {open && (
        <div className="report-menu" role="menu">
          <p>신고 이유</p>
          {REASONS.map(([value, label]) => (
            <button key={value} type="button" role="menuitem" onClick={() => send(value)}>
              {label}
            </button>
          ))}
        </div>
      )}
    </span>
  )
}
