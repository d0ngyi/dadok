// 비밀번호 강도 막대 (4칸). 서버 규칙(영문+숫자 8자 이상)을 넘으면 최소 2칸
export function passwordScore(pw) {
  if (!pw) return 0
  let score = 0
  if (pw.length >= 8) score++
  if (/[A-Za-z]/.test(pw) && /\d/.test(pw)) score++
  if (pw.length >= 12) score++
  if (/[^A-Za-z0-9]/.test(pw) || (/[a-z]/.test(pw) && /[A-Z]/.test(pw))) score++
  return score
}

const LABELS = ['', '약해요', '조금 약해요', '괜찮아요', '튼튼해요']

export default function PasswordStrength({ password }) {
  const score = passwordScore(password)
  if (!password) return null
  return (
    <div className={`pw-meter s${score}`} aria-live="polite">
      <span className="pw-bars" aria-hidden="true">
        {[1, 2, 3, 4].map((i) => <i key={i} className={i <= score ? 'on' : ''} />)}
      </span>
      <small>비밀번호 강도: {LABELS[score] || '약해요'}</small>
    </div>
  )
}
