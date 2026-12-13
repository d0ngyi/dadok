import { useState } from 'react'
import { Star } from 'lucide-react'

// value: 1~10 (별 반 개 = 1). 화면에는 별 5개로 보여준다.
// onChange 가 없으면 보기 전용.
export default function StarRating({ value = 0, onChange, size = 28 }) {
  const [hover, setHover] = useState(null)
  const shown = hover ?? value
  const readOnly = !onChange

  return (
    <div className={`stars ${readOnly ? 'readonly' : ''}`} onMouseLeave={() => setHover(null)}>
      {[1, 2, 3, 4, 5].map((n) => {
        // 이 별이 얼마나 칠해질지: 0%, 50%, 100%
        const fill = shown >= n * 2 ? 100 : shown === n * 2 - 1 ? 50 : 0
        return (
          <span key={n} className="star" style={{ width: size, height: size }}>
            <Star size={size} className="star-empty" strokeWidth={1.5} />
            <span className="star-fill" style={{ width: `${fill}%` }}>
              <Star size={size} strokeWidth={1.5} />
            </span>
            {!readOnly && (
              <>
                {/* 별의 왼쪽 절반 = 반 개, 오른쪽 절반 = 한 개 */}
                <button
                  type="button"
                  className="star-hit left"
                  aria-label={`${n - 0.5}점`}
                  onMouseEnter={() => setHover(n * 2 - 1)}
                  onClick={() => onChange(n * 2 - 1)}
                />
                <button
                  type="button"
                  className="star-hit right"
                  aria-label={`${n}점`}
                  onMouseEnter={() => setHover(n * 2)}
                  onClick={() => onChange(n * 2)}
                />
              </>
            )}
          </span>
        )
      })}
      {!readOnly && <span className="star-label">{shown ? (shown / 2).toFixed(1) : '-'}</span>}
    </div>
  )
}
