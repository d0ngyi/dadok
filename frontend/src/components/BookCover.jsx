// 책 표지. 표지 이미지가 없으면 책등처럼 생긴 대체 표지를 보여준다.
export default function BookCover({ book, size = 'md' }) {
  if (book.thumbnailUrl) {
    return (
      <div className={`cover cover-${size}`}>
        <img src={book.thumbnailUrl} alt={`${book.title} 표지`} loading="lazy" />
      </div>
    )
  }
  return (
    <div className={`cover cover-${size} cover-empty`}>
      <span>{book.title}</span>
    </div>
  )
}
