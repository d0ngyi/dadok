import { useState } from 'react'
import { largeCoverUrl } from '../cover.js'

// 책 표지. 표지 이미지가 없으면 책등처럼 생긴 대체 표지를 보여준다.
// 카카오 작은 미리보기 대신 원본 크기 표지를 먼저 쓰고, 못 불러오면 작은 표지로 되돌린다.
export default function BookCover({ book, size = 'md' }) {
  const [fallback, setFallback] = useState(false)
  if (book.thumbnailUrl) {
    const large = largeCoverUrl(book.thumbnailUrl)
    const src = fallback ? book.thumbnailUrl : large
    return (
      <div className={`cover cover-${size}`}>
        <img
          src={src}
          alt={`${book.title} 표지`}
          loading="lazy"
          decoding="async"
          onError={() => large !== book.thumbnailUrl && setFallback(true)}
        />
      </div>
    )
  }
  return (
    <div className={`cover cover-${size} cover-empty`}>
      <span>{book.title}</span>
    </div>
  )
}
