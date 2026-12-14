// 공유 카드 이미지 만들기 (외부 라이브러리 없이 canvas 로 직접 그린다)
// 인스타그램 피드 비율 4:5 (1080 x 1350)
import { proxiedImage } from './api.js'
import { largeCoverUrl } from './cover.js'

const W = 1080
const H = 1350
const FONT = "'Pretendard Variable', Pretendard, sans-serif"

function loadImage(src) {
  return new Promise((resolve) => {
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = () => resolve(null) // 표지를 못 불러와도 카드는 만든다
    img.src = src
  })
}

// 한 줄에 maxWidth 를 넘으면 다음 줄로 (한글은 글자 단위로 자른다), 최대 maxLines 줄
function wrapText(ctx, text, maxWidth, maxLines) {
  const lines = []
  let line = ''
  for (const ch of text.replace(/\s+/g, ' ')) {
    if (ctx.measureText(line + ch).width > maxWidth && line) {
      lines.push(line)
      line = ch.trimStart()
      if (lines.length === maxLines) break
    } else {
      line += ch
    }
  }
  if (lines.length < maxLines && line) lines.push(line)
  // 다 못 넣었으면 마지막 줄 끝을 … 로
  const used = lines.join('').length
  if (used < text.replace(/\s+/g, ' ').trim().length) {
    let last = lines[lines.length - 1]
    while (ctx.measureText(last + '…').width > maxWidth) last = last.slice(0, -1)
    lines[lines.length - 1] = last + '…'
  }
  return lines
}

function roundRect(ctx, x, y, w, h, r) {
  ctx.beginPath()
  ctx.roundRect(x, y, w, h, r)
}

// 별 하나 그리기 (fill: 0, 0.5, 1)
function drawStar(ctx, cx, cy, r, fill) {
  const path = new Path2D()
  for (let i = 0; i < 10; i++) {
    const radius = i % 2 === 0 ? r : r * 0.45
    const angle = (Math.PI / 5) * i - Math.PI / 2
    const x = cx + radius * Math.cos(angle)
    const y = cy + radius * Math.sin(angle)
    if (i === 0) path.moveTo(x, y)
    else path.lineTo(x, y)
  }
  path.closePath()
  ctx.fillStyle = '#e4e4e7'
  ctx.fill(path)
  if (fill > 0) {
    ctx.save()
    ctx.beginPath()
    ctx.rect(cx - r, cy - r, r * 2 * fill, r * 2)
    ctx.clip()
    ctx.fillStyle = '#fbbf24'
    ctx.fill(path)
    ctx.restore()
  }
}

/**
 * @param {object} data
 *  label      : 위쪽 작은 글씨 (예: '한 줄 평', '완독')
 *  title      : 책 제목
 *  author     : 저자
 *  thumbnailUrl : 표지 주소 (카카오)
 *  quote      : 가운데 큰 문장 (한 줄 평 / 완독 소감)
 *  rating     : 별점 (5점 만점, 없으면 생략)
 *  footer     : 아래 작은 글씨 (예: '동이 · 2026.12.13')
 *  quoteLines : 문장을 최대 몇 줄까지 (기본 3, 수집한 문장은 더 길게)
 * @returns {Promise<Blob>} PNG 이미지
 */
export async function createShareCard(data) {
  await document.fonts.ready // 웹 글꼴이 다 불러와진 뒤에 그려야 글꼴이 적용된다

  const canvas = document.createElement('canvas')
  canvas.width = W
  canvas.height = H
  const ctx = canvas.getContext('2d')

  // 배경
  ctx.fillStyle = '#fafafa'
  ctx.fillRect(0, 0, W, H)
  ctx.fillStyle = '#f0fdf4'
  ctx.beginPath()
  ctx.arc(W - 80, 120, 320, 0, Math.PI * 2)
  ctx.fill()

  // 브랜드
  ctx.fillStyle = '#18181b'
  roundRect(ctx, 80, 80, 64, 64, 18)
  ctx.fill()
  ctx.fillStyle = '#fff'
  ctx.font = `700 34px ${FONT}`
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillText('다', 112, 113)
  ctx.textAlign = 'left'
  ctx.fillStyle = '#18181b'
  ctx.font = `800 38px ${FONT}`
  ctx.fillText('다독다독', 164, 113)

  // 표지
  const coverW = 300
  const coverH = 436
  const coverX = (W - coverW) / 2
  const coverY = 210
  // 큰 원본 표지를 먼저, 안 되면 작은 표지로
  let img = null
  if (data.thumbnailUrl) {
    const large = largeCoverUrl(data.thumbnailUrl)
    img = await loadImage(proxiedImage(large))
    if (!img && large !== data.thumbnailUrl) img = await loadImage(proxiedImage(data.thumbnailUrl))
  }
  ctx.save()
  ctx.shadowColor = 'rgba(0,0,0,0.18)'
  ctx.shadowBlur = 40
  ctx.shadowOffsetY = 16
  roundRect(ctx, coverX, coverY, coverW, coverH, 14)
  ctx.fillStyle = '#e4e4e7'
  ctx.fill()
  ctx.restore()
  if (img) {
    ctx.save()
    roundRect(ctx, coverX, coverY, coverW, coverH, 14)
    ctx.clip()
    ctx.drawImage(img, coverX, coverY, coverW, coverH)
    ctx.restore()
  } else {
    ctx.fillStyle = '#71717a'
    ctx.font = `700 30px ${FONT}`
    ctx.textAlign = 'center'
    wrapText(ctx, data.title, coverW - 40, 4).forEach((l, i) => ctx.fillText(l, W / 2, coverY + 180 + i * 42))
    ctx.textAlign = 'left'
  }

  // 제목 / 저자
  ctx.textAlign = 'center'
  ctx.textBaseline = 'alphabetic'
  ctx.fillStyle = '#18181b'
  ctx.font = `800 46px ${FONT}`
  const titleLines = wrapText(ctx, data.title, W - 200, 2)
  let y = coverY + coverH + 90
  titleLines.forEach((l) => {
    ctx.fillText(l, W / 2, y)
    y += 58
  })
  if (data.author) {
    ctx.fillStyle = '#71717a'
    ctx.font = `500 30px ${FONT}`
    ctx.fillText(wrapText(ctx, data.author, W - 240, 1)[0], W / 2, y)
    y += 30
  }

  // 별점
  if (data.rating) {
    y += 40
    const r = 24
    const startX = W / 2 - (5 * r * 2 + 4 * 10) / 2 + r
    for (let i = 0; i < 5; i++) {
      const fill = data.rating >= i + 1 ? 1 : data.rating >= i + 0.5 ? 0.5 : 0
      drawStar(ctx, startX + i * (r * 2 + 10), y, r, fill)
    }
    y += 20
  }

  // 라벨 + 문장
  y += 60
  if (data.label) {
    ctx.font = `700 26px ${FONT}`
    const lw = ctx.measureText(data.label).width + 44
    ctx.fillStyle = '#16a34a'
    roundRect(ctx, (W - lw) / 2, y - 34, lw, 50, 25)
    ctx.fill()
    ctx.fillStyle = '#fff'
    ctx.fillText(data.label, W / 2, y)
    y += 70
  }
  if (data.quote) {
    ctx.fillStyle = '#27272a'
    ctx.font = `600 38px ${FONT}`
    wrapText(ctx, `“${data.quote}”`, W - 220, data.quoteLines ?? 3).forEach((l) => {
      ctx.fillText(l, W / 2, y)
      y += 54
    })
  }

  // 아래
  ctx.fillStyle = '#a1a1aa'
  ctx.font = `500 26px ${FONT}`
  ctx.fillText(data.footer ?? '', W / 2, H - 70)

  return new Promise((resolve) => canvas.toBlob(resolve, 'image/png'))
}
