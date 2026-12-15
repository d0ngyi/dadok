// 확인 창 저장소. 브라우저 기본 window.confirm 대신 사이트 디자인에 맞는 창을 띄운다.
// toast.js 와 같은 작은 "구독" 저장소라서 훅(hooks.js) 같은 컴포넌트 밖에서도 부를 수 있다.
//
// 사용법: if (!(await confirm({ title: '책장에서 뺄까요?', confirmText: '빼기', danger: true }))) return

let current = null // { title, message, confirmText, cancelText, danger, resolve }
const listeners = new Set()

export function subscribe(fn) {
  listeners.add(fn)
  return () => listeners.delete(fn)
}
export const getConfirm = () => current

function emit() {
  listeners.forEach((fn) => fn())
}

/**
 * @param {object} options
 *  title       : 굵게 보일 질문 (예: '책장에서 뺄까요?')
 *  message     : 아래에 작게 붙는 설명 (선택)
 *  confirmText : 확인 버튼 글자 (기본 '확인')
 *  cancelText  : 취소 버튼 글자 (기본 '취소')
 *  danger      : true 면 확인 버튼이 빨간색
 * @returns {Promise<boolean>} 확인을 누르면 true, 취소·바깥 클릭·Esc 면 false
 */
export function confirm(options) {
  current?.resolve(false) // 이미 떠 있던 창은 취소로 닫는다
  return new Promise((resolve) => {
    current = { confirmText: '확인', cancelText: '취소', ...options, resolve }
    emit()
  })
}

export function answer(ok) {
  if (!current) return
  current.resolve(ok)
  current = null
  emit()
}
