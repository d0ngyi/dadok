// 카카오 책 검색이 주는 표지는 작은 미리보기(약 120×174)라서 크게 보여 주면 흐려진다.
// 주소 안의 fname= 에 원본 이미지 주소가 들어 있어서, 그걸 꺼내면 더 큰 원본을 쓸 수 있다.
//   https://search1.kakaocdn.net/thumb/R120x174.q85/?fname=http%3A%2F%2Ft1.daumcdn.net%2Flbook%2Fimage%2F123
//   → https://t1.daumcdn.net/lbook/image/123
// 원본을 못 불러오면 BookCover 가 원래 작은 표지로 되돌린다.
export function largeCoverUrl(url) {
  if (!url) return url
  try {
    const u = new URL(url)
    if (!u.hostname.endsWith('kakaocdn.net')) return url
    const original = u.searchParams.get('fname')
    if (!original) return url
    const o = new URL(original)
    if (!o.hostname.endsWith('daumcdn.net') && !o.hostname.endsWith('kakaocdn.net')) return url
    o.protocol = 'https:' // http 이미지는 https 사이트에서 막히므로
    return o.toString()
  } catch {
    return url
  }
}
