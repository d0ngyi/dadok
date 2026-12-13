import { useState } from 'react'

const MONTHS = ['1월', '2월', '3월', '4월', '5월', '6월', '7월', '8월', '9월', '10월', '11월', '12월']

// 월별 막대 그래프 (한 가지 값만 보여주므로 색 하나, 범례 없음)
// values: 12칸 숫자 배열, unit: '권' / '개'
export default function MonthlyChart({ values, unit, label }) {
  const [hover, setHover] = useState(null)
  const [asTable, setAsTable] = useState(false)

  const max = Math.max(...values)
  // y축 눈금: 최댓값을 보기 좋은 수로 올림 (최소 4)
  const top = Math.max(4, Math.ceil(max / 4) * 4)
  const ticks = [0, top / 4, top / 2, (top * 3) / 4, top]

  return (
    <div className="chart">
      <div className="chart-toolbar">
        <span className="muted small">{label}</span>
        <button className="link-btn" onClick={() => setAsTable((v) => !v)}>
          {asTable ? '그래프로 보기' : '표로 보기'}
        </button>
      </div>

      {asTable ? (
        <table className="chart-table">
          <thead>
            <tr>{MONTHS.map((m) => <th key={m}>{m}</th>)}</tr>
          </thead>
          <tbody>
            <tr>{values.map((v, i) => <td key={i}>{v}</td>)}</tr>
          </tbody>
        </table>
      ) : (
        <div className="chart-plot" onMouseLeave={() => setHover(null)}>
          {/* 가로 눈금선 (흐리게) */}
          <div className="chart-grid">
            {ticks.slice().reverse().map((t) => (
              <div key={t} className="chart-gridline">
                <span>{t}</span>
              </div>
            ))}
          </div>

          <div className="chart-bars">
            {values.map((v, i) => (
              <div
                key={i}
                className={`chart-col ${hover === i ? 'hover' : ''}`}
                onMouseEnter={() => setHover(i)}
              >
                <div className="chart-bar-area">
                  {v > 0 && <div className="chart-bar" style={{ height: `${(v / top) * 100}%` }} />}
                  {hover === i && (
                    <div className="chart-tooltip" style={{ bottom: `calc(${(v / top) * 100}% + 8px)` }}>
                      <b>{MONTHS[i]}</b> {v}{unit}
                    </div>
                  )}
                </div>
                <span className="chart-xlabel">{i + 1}</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
