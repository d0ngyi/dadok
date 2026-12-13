// 자동완성 후보 목록 (메인 검색과 독서노트 검색이 같이 쓴다)
// active: 키보드로 고른 위치, onPick(book): 후보를 골랐을 때
export default function BookOptions({ results, active, onPick, onHover }) {
  return (
    <ul className="book-options" role="listbox">
      {results.map((book, i) => (
        <li key={book.isbn} role="option" aria-selected={i === active}>
          <button
            type="button"
            className={i === active ? 'active' : ''}
            // onClick 대신 onMouseDown: 입력창의 blur 보다 먼저 실행되어 클릭이 씹히지 않는다
            onMouseDown={(e) => {
              e.preventDefault()
              onPick(book)
            }}
            onMouseEnter={() => onHover?.(i)}
          >
            {book.thumbnailUrl ? <img src={book.thumbnailUrl} alt="" /> : <div className="picked-blank" />}
            <div>
              <b>{book.title}</b>
              <span>{[book.author, book.publisher].filter(Boolean).join(' · ')}</span>
            </div>
          </button>
        </li>
      ))}
    </ul>
  )
}
