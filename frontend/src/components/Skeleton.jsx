// 스켈레톤 로딩: 내용이 오기 전에 "이런 모양이 올 거예요" 하고 회색 틀을 먼저 보여 준다.
// 글자보다 덜 답답하고, 내용이 왔을 때 화면이 덜컹거리지 않는다.

// 가장 기본 조각. className 으로 모양(줄, 표지, 원 등)을 정한다
export function Bone({ className = '', style }) {
  return <span className={`sk ${className}`} style={style} aria-hidden="true" />
}

// 책 표지 + 제목 두 줄 (검색 결과, 책장)
export function SkeletonBooks({ count = 8, grid = 'book-grid' }) {
  return (
    <div className={grid} aria-busy="true" aria-label="불러오는 중">
      {Array.from({ length: count }, (_, i) => (
        <div key={i} className="sk-book">
          <Bone className="sk-cover" />
          <Bone className="sk-line" style={{ width: '85%' }} />
          <Bone className="sk-line sm" style={{ width: '55%' }} />
        </div>
      ))}
    </div>
  )
}

// 카드 목록 (둘러보기 피드, 노트). 높이를 조금씩 달리해 진짜 같은 느낌
const HEIGHTS = [3, 5, 2, 4, 3, 5]
export function SkeletonCards({ count = 6, masonry = false }) {
  const cards = Array.from({ length: count }, (_, i) => (
    <div key={i} className={masonry ? 'masonry-item' : ''}>
      <div className="card sk-card">
        <div className="sk-row">
          <Bone className="sk-thumb" />
          <div className="sk-col">
            <Bone className="sk-line" style={{ width: '60%' }} />
            <Bone className="sk-line sm" style={{ width: '35%' }} />
          </div>
        </div>
        {Array.from({ length: HEIGHTS[i % HEIGHTS.length] }, (_, j) => (
          // 마지막 줄만 짧게 (문단이 끝나는 느낌)
          <Bone key={j} className="sk-line" style={{ width: j === HEIGHTS[i % HEIGHTS.length] - 1 ? '45%' : '100%' }} />
        ))}
      </div>
    </div>
  ))
  return (
    <div className={masonry ? 'masonry' : 'sk-stack'} aria-busy="true" aria-label="불러오는 중">
      {cards}
    </div>
  )
}

// 책 한 권 머리 (책 상세, 책별 기록)
export function SkeletonBookHead() {
  return (
    <div className="sk-book-head" aria-busy="true" aria-label="불러오는 중">
      <Bone className="sk-cover" />
      <div className="sk-col">
        <Bone className="sk-line lg" style={{ width: '70%' }} />
        <Bone className="sk-line" style={{ width: '40%' }} />
        <Bone className="sk-line sm" style={{ width: '90%', marginTop: 16 }} />
        <Bone className="sk-line sm" style={{ width: '80%' }} />
      </div>
    </div>
  )
}

// 통계 화면 (타일 3개 + 차트)
export function SkeletonStats() {
  return (
    <div aria-busy="true" aria-label="불러오는 중">
      <div className="tile-grid">
        {[0, 1, 2].map((i) => (
          <div key={i} className="tile card">
            <Bone className="sk-line sm" style={{ width: '40%' }} />
            <Bone className="sk-line xl" style={{ width: '50%', marginTop: 14 }} />
          </div>
        ))}
      </div>
      <div className="card sk-chart">
        {Array.from({ length: 12 }, (_, i) => (
          <Bone key={i} className="sk-bar" style={{ height: `${20 + ((i * 37) % 70)}%` }} />
        ))}
      </div>
    </div>
  )
}
