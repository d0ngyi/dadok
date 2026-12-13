import { Component } from 'react'

// 화면 코드에서 예상 못 한 에러가 나도 전체가 하얗게 사라지지 않게 막아 주는 울타리.
// (에러 경계는 아직 함수 컴포넌트로 만들 수 없어서 class 로 만든다)
export default class ErrorBoundary extends Component {
  state = { error: null }

  static getDerivedStateFromError(error) {
    return { error }
  }

  componentDidCatch(error, info) {
    console.error('화면 에러:', error, info.componentStack)
  }

  // 다른 페이지로 이동하면 (resetKey 가 바뀌면) 에러 상태를 지운다
  componentDidUpdate(prev) {
    if (this.state.error && prev.resetKey !== this.props.resetKey) this.setState({ error: null })
  }

  render() {
    if (this.state.error) {
      return (
        <div className="center" style={{ padding: '64px 0' }}>
          <p>화면을 그리다가 문제가 생겼어요.</p>
          <p className="muted small">{String(this.state.error.message ?? this.state.error)}</p>
          <button className="btn btn-ghost" onClick={() => window.location.reload()}>새로고침</button>
        </div>
      )
    }
    return this.props.children
  }
}
