import { useMemo, useRef, useState } from 'react'

const WEEKS = 26 // 최근 26주 (서버 ProfileService.ACTIVITY_WEEKS 와 같게)
const DAY_LABELS = ['일', '월', '화', '수', '목', '금', '토']

// 'YYYY-MM-DD' (내 컴퓨터 시간 기준)
const key = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`

// 기록 수 → 진하기 0~4 (한 가지 색을 연하게→진하게)
const level = (n) => (n <= 0 ? 0 : n === 1 ? 1 : n === 2 ? 2 : n <= 4 ? 3 : 4)

// 독서 잔디: 날마다 남긴 기록 수를 칸의 진하기로 (가로 = 주, 세로 = 요일)
// activity: { '2026-12-14': 2, ... }
export default function ReadingHeatmap({ activity, label = '기록' }) {
  const [tip, setTip] = useState(null) // { x, y, text }
  const wrap = useRef(null)

  const { weeks, months, total, days, best } = useMemo(() => {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    const start = new Date(today)
    start.setDate(today.getDate() - today.getDay() - (WEEKS - 1) * 7) // 26주 전 일요일
    const weeks = []
    const months = [] // [열 번호, '12월']
    let total = 0
    let days = 0
    let best = 0
    let run = 0
    for (let w = 0; w < WEEKS; w++) {
      const col = []
      for (let d = 0; d < 7; d++) {
        const date = new Date(start)
        date.setDate(start.getDate() + w * 7 + d)
        if (date > today) {
          col.push(null) // 아직 안 온 날
          continue
        }
        const count = activity?.[key(date)] ?? 0
        total += count
        if (count > 0) {
          days++
          run++
          best = Math.max(best, run)
        } else {
          run = 0
        }
        col.push({ date, count })
        // 그 달의 첫 주에 '○월' 표시
        if (d === 0 && ((w === 0 && date.getDate() <= 21) || (w > 0 && date.getDate() <= 7))) months.push([w, `${date.getMonth() + 1}월`])
      }
      weeks.push(col)
    }
    // 첫 칸의 '○월'이 바로 다음 달 글자와 겹치면 뺀다
    if (months.length > 1 && months[1][0] - months[0][0] < 3) months.shift()
    return { weeks, months, total, days, best }
  }, [activity])

  const show = (e, cell) => {
    const box = wrap.current.getBoundingClientRect()
    const r = e.currentTarget.getBoundingClientRect()
    setTip({
      x: r.left - box.left + r.width / 2,
      y: r.top - box.top,
      text: `${cell.date.getMonth() + 1}월 ${cell.date.getDate()}일 · ${cell.count > 0 ? `${label} ${cell.count}개` : '기록 없음'}`,
    })
  }

  const summary = `최근 반년 동안 ${days}일, ${label} ${total}개${best > 1 ? ` · 최장 연속 ${best}일` : ''}`

  return (
    <div className="heatmap" ref={wrap}>
      <p className="heatmap-summary">
        <b>{days}일</b> 기록했어요
        <span>
          {label} {total}개{best > 1 && <> · 최장 연속 {best}일</>}
        </span>
      </p>
      {/* 한 장의 격자: 1행은 '○월', 1열은 요일, 나머지는 날짜 칸 (칸은 정사각형, 폭에 맞춰 늘고 줄어든다) */}
      <div className="heatmap-grid" role="img" aria-label={summary} onMouseLeave={() => setTip(null)}>
        {months.map(([w, m]) => (
          // 맨 끝 두 주에 걸린 글자는 오른쪽 끝에 맞춰서 잘리지 않게
          <span key={`m${w}`} className={`hm-month ${w >= WEEKS - 2 ? 'end' : ''}`} style={{ gridRow: 1, gridColumn: w >= WEEKS - 2 ? `${w + 2} / -1` : w + 2 }} aria-hidden="true">{m}</span>
        ))}
        {DAY_LABELS.map((d, i) => (
          <span key={d} className="hm-day" style={{ gridRow: i + 2, gridColumn: 1 }} aria-hidden="true">{i % 2 === 1 ? d : ''}</span>
        ))}
        {weeks.map((col, w) =>
          col.map((cell, d) => (
            <span
              key={`${w}-${d}`}
              aria-hidden="true"
              className={cell ? `hm-cell l${level(cell.count)}` : 'hm-cell future'}
              style={{ gridRow: d + 2, gridColumn: w + 2 }}
              onMouseEnter={cell ? (e) => show(e, cell) : undefined}
            />
          )),
        )}
      </div>
      <div className="heatmap-legend" aria-hidden="true">
        적게
        {[0, 1, 2, 3, 4].map((l) => <span key={l} className={`hm-cell l${l}`} />)}
        많이
      </div>
      {tip && (
        <span className="heatmap-tip" style={{ left: tip.x, top: tip.y }}>
          {tip.text}
        </span>
      )}
    </div>
  )
}
