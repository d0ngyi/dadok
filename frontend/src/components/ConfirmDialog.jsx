import { useEffect, useRef, useSyncExternalStore } from 'react'
import { AnimatePresence, motion } from 'motion/react'
import { answer, getConfirm, subscribe } from '../confirm.js'

// confirm() 으로 부른 확인 창을 보여 준다. App 에 한 번만 둔다.
export default function ConfirmDialog() {
  const dialog = useSyncExternalStore(subscribe, getConfirm)
  const okRef = useRef(null)

  // 창이 뜨면 확인 버튼에 포커스, Esc 는 취소
  useEffect(() => {
    if (!dialog) return
    okRef.current?.focus()
    const onKey = (e) => e.key === 'Escape' && answer(false)
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [dialog])

  return (
    <AnimatePresence>
      {dialog && (
        <motion.div
          className="modal-backdrop"
          onClick={() => answer(false)}
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.15 }}
        >
          <motion.div
            className="modal card confirm-modal"
            role="alertdialog"
            aria-modal="true"
            aria-labelledby="confirm-title"
            onClick={(e) => e.stopPropagation()}
            initial={{ opacity: 0, scale: 0.95, y: 8 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.97 }}
            transition={{ duration: 0.18 }}
          >
            <h3 id="confirm-title">{dialog.title}</h3>
            {dialog.message && <p className="muted">{dialog.message}</p>}
            <div className="modal-actions">
              <button className="btn btn-ghost" onClick={() => answer(false)}>
                {dialog.cancelText}
              </button>
              <button
                ref={okRef}
                className={`btn ${dialog.danger ? 'btn-danger' : 'btn-primary'}`}
                onClick={() => answer(true)}
              >
                {dialog.confirmText}
              </button>
            </div>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  )
}
