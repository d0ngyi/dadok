import { useCallback, useEffect, useState } from 'react'
import { ChevronLeft, ChevronRight, Flame, Pencil, Target, Trophy } from 'lucide-react'
import { useAuth } from '../App.jsx'
import { fetchStats, saveGoal } from '../api.js'
import MonthlyChart from '../components/MonthlyChart.jsx'
import LoginRequired from '../components/LoginRequired.jsx'
import { SkeletonStats } from '../components/Skeleton.jsx'

// /stats : 독서 통계 (연간 목표, 연속 기록, 월별 그래프)
export default function StatsPage() {
  const { user, authChecked, setUser } = useAuth()
  const thisYear = new Date().getFullYear()
  const [year, setYear] = useState(thisYear)
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')
  const [metric, setMetric] = useState('finished') // finished | notes
  const [editingGoal, setEditingGoal] = useState(false)
  const [goalInput, setGoalInput] = useState('')

  const handleError = useCallback(
    (err) => (err.status === 401 ? setUser(null) : setError('통계를 불러오지 못했어요.')),
    [setUser],
  )

  useEffect(() => {
    if (!user) return
    setError('')
    fetchStats(year).then(setStats).catch(handleError)
  }, [user, year, handleError])

  const handleSaveGoal = async (e) => {
    e.preventDefault()
    const target = Number(goalInput)
    if (!target || target < 1) return
    try {
      setStats(await saveGoal(year, target))
      setEditingGoal(false)
    } catch (err) {
      handleError(err)
    }
  }

  if (!authChecked) return null
  if (!user) return <LoginRequired />

  const percent = stats?.goal ? Math.min(100, Math.round((stats.finishedCount / stats.goal) * 100)) : 0

  return (
    <div className="stats-page">
      <header className="notes-head">
        <div>
          <h1>독서 통계</h1>
          <p className="muted">꾸준히 쌓인 기록을 한눈에 확인해 보세요.</p>
        </div>
        <div className="year-switch">
          <button className="icon-btn show" onClick={() => setYear((y) => y - 1)} aria-label="이전 해">
            <ChevronLeft size={18} />
          </button>
          <b>{year}년</b>
          <button
            className="icon-btn show"
            onClick={() => setYear((y) => y + 1)}
            disabled={year >= thisYear}
            aria-label="다음 해"
          >
            <ChevronRight size={18} />
          </button>
        </div>
      </header>

      {error && <p className="center error">{error}</p>}
      {!stats && !error && <SkeletonStats />}

      {stats && (
        <>
          <div className="tile-grid">
            {/* 연간 목표 */}
            <section className="tile card goal-tile">
              <div className="tile-head">
                <span><Target size={16} /> {year}년 목표</span>
                {!editingGoal && (
                  <button
                    className="link-btn"
                    onClick={() => {
                      setGoalInput(stats.goal ?? '')
                      setEditingGoal(true)
                    }}
                  >
                    <Pencil size={13} /> {stats.goal ? '수정' : '목표 정하기'}
                  </button>
                )}
              </div>

              {editingGoal ? (
                <form className="goal-form" onSubmit={handleSaveGoal}>
                  <input
                    type="number"
                    min="1"
                    max="1000"
                    value={goalInput}
                    onChange={(e) => setGoalInput(e.target.value)}
                    autoFocus
                  />
                  <span>권 읽기</span>
                  <button className="btn btn-primary">저장</button>
                  <button type="button" className="btn btn-ghost" onClick={() => setEditingGoal(false)}>취소</button>
                </form>
              ) : stats.goal ? (
                <>
                  <p className="tile-value">
                    {stats.finishedCount}<small> / {stats.goal}권</small>
                  </p>
                  <div className="progress" role="progressbar" aria-valuenow={percent} aria-valuemin={0} aria-valuemax={100}>
                    <div style={{ width: `${percent}%` }} />
                  </div>
                  <p className="tile-sub">
                    {percent >= 100
                      ? '목표 달성! 🎉'
                      : `${percent}% 달성 · ${stats.goal - stats.finishedCount}권 남았어요`}
                  </p>
                </>
              ) : (
                <>
                  <p className="tile-value">{stats.finishedCount}<small>권 완독</small></p>
                  <p className="tile-sub">올해 몇 권 읽을지 목표를 정해 보세요.</p>
                </>
              )}
            </section>

            {/* 연속 기록 */}
            <section className="tile card">
              <div className="tile-head">
                <span><Flame size={16} /> 연속 기록</span>
              </div>
              <p className="tile-value">{stats.currentStreak}<small>일째</small></p>
              <p className="tile-sub">
                {stats.recordedToday
                  ? '오늘도 기록했어요. 내일도 이어가 볼까요?'
                  : stats.currentStreak > 0
                    ? '오늘 기록하면 연속 기록이 이어져요!'
                    : '오늘 첫 기록으로 연속 기록을 시작해 보세요.'}
              </p>
            </section>

            {/* 최장 기록 / 올해 기록 수 */}
            <section className="tile card">
              <div className="tile-head">
                <span><Trophy size={16} /> 최장 연속 기록</span>
              </div>
              <p className="tile-value">{stats.longestStreak}<small>일</small></p>
              <p className="tile-sub">{year}년에 쓴 기록 {stats.noteCount}개</p>
            </section>
          </div>

          <section className="card chart-card">
            <div className="chart-card-head">
              <h2 className="section-title">월별 독서</h2>
              <div className="tabs">
                <button className={metric === 'finished' ? 'active' : ''} onClick={() => setMetric('finished')}>
                  완독한 책
                </button>
                <button className={metric === 'notes' ? 'active' : ''} onClick={() => setMetric('notes')}>
                  쓴 기록
                </button>
              </div>
            </div>
            <MonthlyChart
              values={metric === 'finished' ? stats.monthlyFinished : stats.monthlyNotes}
              unit={metric === 'finished' ? '권' : '개'}
              label={metric === 'finished' ? '단위: 권' : '단위: 개'}
            />
          </section>
        </>
      )}
    </div>
  )
}
