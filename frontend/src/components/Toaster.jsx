import { useSyncExternalStore } from 'react'
import { CircleAlert, CircleCheck, Info, X } from 'lucide-react'
import { dismiss, getToasts, subscribe } from '../toast.js'

const ICONS = { success: CircleCheck, error: CircleAlert, info: Info }

// 화면 아래 가운데에 토스트를 쌓아서 보여 준다. App 에 한 번만 둔다.
export default function Toaster() {
  const toasts = useSyncExternalStore(subscribe, getToasts)
  return (
    <div className="toaster" role="status" aria-live="polite">
      {toasts.map((t) => {
        const Icon = ICONS[t.type]
        return (
          <div key={t.id} className={`toast ${t.type}`}>
            <Icon size={17} className="toast-icon" />
            <span className="toast-msg">{t.message}</span>
            {t.action && (
              <button className="toast-action" onClick={t.action.onClick}>
                {t.action.label}
              </button>
            )}
            <button className="toast-close" onClick={() => dismiss(t.id)} aria-label="닫기">
              <X size={14} />
            </button>
          </div>
        )
      })}
    </div>
  )
}
