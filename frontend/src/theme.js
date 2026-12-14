import { useEffect, useState } from 'react'
import { flushSync } from 'react-dom'

// 화면 테마 (light / dark)
// - 처음에는 기기 설정(prefers-color-scheme)을 따르고, 헤더의 버튼으로 바꾸면 localStorage 에 기억한다.
// - 실제 색은 CSS 변수(styles/base.css)가 :root[data-theme] 를 보고 바꾼다.
const KEY = 'dadok-theme'

function systemTheme() {
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}

export function useTheme() {
  const [theme, setTheme] = useState(() => localStorage.getItem(KEY) || systemTheme())

  useEffect(() => {
    document.documentElement.dataset.theme = theme
  }, [theme])

  // 직접 고른 적이 없으면 기기 설정이 바뀔 때 따라간다
  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)')
    const onChange = () => !localStorage.getItem(KEY) && setTheme(systemTheme())
    mq.addEventListener('change', onChange)
    return () => mq.removeEventListener('change', onChange)
  }, [])

  // 테마 바꾸기: 누른 버튼 자리에서 새 색이 동그랗게 퍼져 나간다
  // - 브라우저 기본 기능(View Transitions API)을 쓴다. 따로 설치할 라이브러리가 없다.
  // - 이 기능이 없는 브라우저나 '동작 줄이기' 설정을 켠 사람은 예전처럼 바로 바뀐다.
  const toggle = (event) => {
    const next = theme === 'dark' ? 'light' : 'dark'
    localStorage.setItem(KEY, next)

    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    if (!document.startViewTransition || reduceMotion) {
      setTheme(next)
      return
    }

    // 원이 퍼지기 시작할 점: 누른 버튼의 가운데 (⌘K 메뉴처럼 버튼이 없으면 헤더의 테마 버튼)
    const button = event?.currentTarget ?? document.querySelector('.theme-btn')
    const rect = button?.getBoundingClientRect()
    const x = rect ? rect.left + rect.width / 2 : window.innerWidth / 2
    const y = rect ? rect.top + rect.height / 2 : 0
    // 화면의 가장 먼 모서리까지 닿는 반지름
    const radius = Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y))

    const transition = document.startViewTransition(() => {
      // 브라우저가 '바뀐 뒤 화면'을 찍을 수 있게 React 가 지금 바로 그리게 한다
      flushSync(() => setTheme(next))
      document.documentElement.dataset.theme = next
    })
    transition.ready.then(() => {
      document.documentElement.animate(
        { clipPath: [`circle(0px at ${x}px ${y}px)`, `circle(${radius}px at ${x}px ${y}px)`] },
        { duration: 500, easing: 'cubic-bezier(0.4, 0, 0.2, 1)', pseudoElement: '::view-transition-new(root)' },
      )
    })
  }
  return { theme, toggle }
}
