import { useEffect, useState } from 'react'
import { Download, Loader2, Share2, X } from 'lucide-react'
import { createShareCard } from '../shareCard.js'

// 공유 카드 미리보기 + 저장/공유
export default function ShareCardModal({ data, onClose }) {
  const [blob, setBlob] = useState(null)
  const [url, setUrl] = useState(null)

  // data 객체는 부모가 다시 그려질 때마다 새로 만들어지므로, 내용(문자열)이 바뀔 때만 다시 그린다
  const dataKey = JSON.stringify(data)

  useEffect(() => {
    let objectUrl
    createShareCard(JSON.parse(dataKey)).then((b) => {
      setBlob(b)
      objectUrl = URL.createObjectURL(b)
      setUrl(objectUrl)
    })
    return () => objectUrl && URL.revokeObjectURL(objectUrl) // 메모리 정리
  }, [dataKey])

  // ESC 로 닫기
  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && onClose()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])

  const fileName = `dadok-${data.title.slice(0, 20)}.png`
  const file = blob ? new File([blob], fileName, { type: 'image/png' }) : null
  // 휴대폰 등에서 지원하면 바로 인스타그램/카카오톡으로 공유
  const canShare = file && navigator.canShare?.({ files: [file] })

  const handleShare = async () => {
    try {
      await navigator.share({ files: [file], title: data.title, text: '다독다독에서 기록했어요' })
    } catch {
      /* 사용자가 공유 창을 닫은 경우 */
    }
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal card" onClick={(e) => e.stopPropagation()}>
        <header className="modal-head">
          <h3>공유 카드</h3>
          <button className="icon-btn show" onClick={onClose} aria-label="닫기"><X size={18} /></button>
        </header>
        <div className="share-preview">
          {url ? <img src={url} alt="공유 카드 미리보기" /> : <Loader2 size={24} className="spin" />}
        </div>
        <div className="modal-actions">
          <a className={`btn btn-ghost ${url ? '' : 'disabled'}`} href={url ?? undefined} download={fileName}>
            <Download size={15} /> 이미지 저장
          </a>
          {canShare && (
            <button className="btn btn-primary" onClick={handleShare}>
              <Share2 size={15} /> 공유하기
            </button>
          )}
        </div>
        <p className="muted small center-text">저장한 이미지를 인스타그램 스토리나 카카오톡에 올려 보세요.</p>
      </div>
    </div>
  )
}
