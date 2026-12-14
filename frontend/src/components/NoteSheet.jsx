import { useEffect, useRef } from 'react'
import { createPortal } from 'react-dom'
import { AnimatePresence, motion } from 'motion/react'
import { X } from 'lucide-react'
import NoteDetail from './NoteDetail.jsx'

// 기록 + 댓글을 옆(넓은 화면) 또는 아래(휴대폰)에서 밀려 나오는 창으로 보여 준다
// 카드를 누를 때마다 페이지를 옮기지 않아서, 피드에서 보던 자리가 그대로 남는다
export default function NoteSheet({ note, open, onClose, onLikeChange, onCountChange }) {
  const closeRef = useRef(null)
  // 휴대폰에서는 아래에서 올라오고, 넓은 화면에서는 오른쪽에서 밀려 나온다
  const fromBottom = typeof window !== 'undefined' && window.matchMedia('(max-width: 640px)').matches
  const hiddenPos = fromBottom ? { opacity: 0, y: 80 } : { opacity: 0, x: 40 }

  // 열려 있는 동안: Esc 로 닫기, 뒤 화면 스크롤 막기, 닫을 때 원래 버튼으로 포커스 되돌리기
  useEffect(() => {
    if (!open) return
    const before = document.activeElement
    const onKey = (e) => e.key === 'Escape' && onClose()
    document.addEventListener('keydown', onKey)
    const overflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    closeRef.current?.focus()
    return () => {
      document.removeEventListener('keydown', onKey)
      document.body.style.overflow = overflow
      before?.focus?.()
    }
  }, [open, onClose])

  return createPortal(
    <AnimatePresence>
      {open && (
        <div className="sheet-root">
          <motion.div
            className="sheet-backdrop"
            onClick={onClose}
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
          />
          <motion.div
            className="sheet"
            role="dialog"
            aria-modal="true"
            aria-label={`${note.writerNickname} 님의 기록과 댓글`}
            initial={hiddenPos}
            animate={{ opacity: 1, x: 0, y: 0 }}
            exit={hiddenPos}
            transition={{ type: 'spring', stiffness: 380, damping: 36 }}
          >
            <div className="sheet-bar">
              <b>기록과 댓글</b>
              <button ref={closeRef} type="button" className="icon-btn show" onClick={onClose} aria-label="닫기">
                <X size={18} />
              </button>
            </div>
            <div className="sheet-scroll">
              <NoteDetail note={note} onLikeChange={onLikeChange} onCountChange={onCountChange} autoFocus />
            </div>
          </motion.div>
        </div>
      )}
    </AnimatePresence>,
    document.body,
  )
}
