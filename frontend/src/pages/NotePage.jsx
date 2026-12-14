import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, Compass } from 'lucide-react'
import { fetchPublicNote } from '../api.js'
import { useAuth } from '../App.jsx'
import NoteDetail from '../components/NoteDetail.jsx'
import { SkeletonCards } from '../components/Skeleton.jsx'

// /n/:id : 공개 기록 하나 + 댓글 (알림을 누르거나 공유 링크로 들어왔을 때)
export default function NotePage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [note, setNote] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    setNote(null)
    setError('')
    fetchPublicNote(id)
      .then(setNote)
      .catch((e) => setError(e.status === 404 ? '비공개로 바뀌었거나 지워진 기록이에요.' : '기록을 불러오지 못했어요.'))
  }, [id, user?.id])

  return (
    <div className="note-page">
      <button type="button" className="link-btn back-link" onClick={() => (window.history.length > 1 ? navigate(-1) : navigate('/feed'))}>
        <ArrowLeft size={15} /> 뒤로
      </button>
      {error && (
        <div className="empty">
          <Compass size={28} />
          <p>{error}</p>
          <Link to="/feed" className="btn btn-ghost">둘러보기로</Link>
        </div>
      )}
      {!note && !error && <SkeletonCards count={1} />}
      {note && (
        <div className="note-page-card">
          <NoteDetail note={note} />
        </div>
      )}
    </div>
  )
}
