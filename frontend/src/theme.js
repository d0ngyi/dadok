import { useEffect, useState } from 'react'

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

  const toggle = () => {
    const next = theme === 'dark' ? 'light' : 'dark'
    localStorage.setItem(KEY, next)
    setTheme(next)
  }
  return { theme, toggle }
}
