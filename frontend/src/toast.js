// 토스트 알림 저장소. 어느 파일에서든 toast('저장했어요') 처럼 부르면 화면 아래에 잠깐 떴다 사라진다.
// React Context 대신 아주 작은 "구독" 저장소를 쓴다 → 훅(hooks.js) 같은 컴포넌트 밖 코드에서도 부를 수 있다.

let toasts = [] // { id, message, type, action }
let nextId = 1
const listeners = new Set()

function emit() {
  toasts = [...toasts] // 새 배열이어야 React 가 바뀐 걸 알아챈다
  listeners.forEach((fn) => fn())
}

export function subscribe(fn) {
  listeners.add(fn)
  return () => listeners.delete(fn)
}
export const getToasts = () => toasts

export function dismiss(id) {
  toasts = toasts.filter((t) => t.id !== id)
  emit()
}

/**
 * @param {string} message 보여 줄 문장
 * @param {object} [options]
 *  type     : 'success' | 'error' | 'info' (기본 success)
 *  action   : { label, onClick } 버튼 하나 (예: 되돌리기)
 *  duration : 몇 ms 뒤에 사라질지 (기본 3000)
 *  onExpire : 버튼을 안 누르고 시간이 다 됐을 때 실행
 */
export function toast(message, { type = 'success', action, duration = 3000, onExpire } = {}) {
  const id = nextId++
  const timer = setTimeout(() => {
    dismiss(id)
    onExpire?.()
  }, duration)
  toasts.push({
    id,
    message,
    type,
    action: action && {
      label: action.label,
      onClick: () => {
        clearTimeout(timer) // 버튼을 누르면 onExpire 는 실행하지 않는다
        dismiss(id)
        action.onClick()
      },
    },
  })
  if (toasts.length > 3) toasts.shift() // 너무 많이 쌓이지 않게 최근 3개만
  emit()
  return id
}

toast.error = (message, options) => toast(message, { ...options, type: 'error' })
toast.info = (message, options) => toast(message, { ...options, type: 'info' })

/**
 * "지우기 + 되돌리기" 패턴. 확인 창 없이 화면에서 바로 지우고, 5초 동안 되돌릴 기회를 준다.
 * 5초가 지나면 그때 서버에 진짜 삭제 요청을 보낸다.
 *  hide    : 화면에서 숨기기 (state 에서 빼기)
 *  restore : 되돌리기 눌렀을 때 다시 넣기
 *  commit  : 서버 삭제 요청 (Promise). 실패하면 restore 하고 에러 토스트
 */
export function deleteWithUndo({ message, hide, restore, commit }) {
  hide()
  toast.info(message, {
    duration: 5000,
    action: { label: '되돌리기', onClick: restore },
    onExpire: () =>
      commit().catch(() => {
        restore()
        toast.error('지우지 못했어요. 잠시 후 다시 시도해 주세요.')
      }),
  })
}
