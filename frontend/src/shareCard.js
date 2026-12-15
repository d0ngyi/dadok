// 공유 카드 이미지 만들기 (외부 라이브러리 없이 canvas 로 직접 그린다)
// 인스타그램 피드 비율 4:5 (1080 x 1350)
//
// 디자인
// - 배경: 책 표지를 크게 흐리게 깔고, 표지에서 뽑은 색으로 어둡게 덮는다 → 책마다 카드 색이 달라진다
// - 가운데: 큰 표지 + 그림자 + 책등(왼쪽 접히는 부분) 음영 → 진짜 책처럼 보이게
// - 아래: 문장을 크게, 그 밑에 책 제목·저자, 맨 아래 닉네임과 다독다독
import { proxiedImage } from './api.js'
import { largeCoverUrl } from './cover.js'

const W = 1080
const H = 1350
const PAD = 88
const FONT = "'Pretendard Variable', Pretendard, sans-serif"
const FALLBACK_HUE = { h: 150, s: 30 } // 표지가 없을 때: 다독다독 초록 계열

function loadImage(src) {
  return new Promise((resolve) => {
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = () => resolve(null) // 표지를 못 불러와도 카드는 만든다
    img.src = src
  })
}

// 한 줄에 maxWidth 를 넘으면 다음 줄로, 최대 maxLines 줄
// 띄어쓰기 단위로 넘겨서 낱말이 중간에 잘리지 않게 한다 (한 낱말이 한 줄보다 길 때만 글자 단위로 자른다)
function wrapText(ctx, text, maxWidth, maxLines) {
  const clean = text.replace(/\s+/g, ' ').trim()
  const fits = (t) => ctx.measureText(t).width <= maxWidth
  const lines = []
  let line = ''
  let cut = false
  for (const word of clean.split(' ')) {
    const next = line ? `${line} ${word}` : word
    if (fits(next)) {
      line = next
      continue
    }
    if (line) lines.push(line)
    line = ''
    // 낱말 하나가 한 줄보다 길면 글자 단위로 쪼갠다
    for (const ch of word) {
      if (!fits(line + ch) && line) {
        lines.push(line)
        line = ''
      }
      line += ch
    }
    if (lines.length >= maxLines) {
      cut = true
      break
    }
  }
  if (!cut && line) lines.push(line)
  if (lines.length > maxLines || cut) {
    lines.length = Math.min(lines.length, maxLines)
    let last = lines[lines.length - 1]
    while (last && !fits(last + '…')) last = last.slice(0, -1)
    lines[lines.length - 1] = last.trimEnd() + '…'
  }
  return lines
}

function roundRect(ctx, x, y, w, h, r) {
  ctx.beginPath()
  ctx.roundRect(x, y, w, h, r)
}

// RGB → 색상(h)·채도(s) (0~360, 0~100)
function rgbToHs(r, g, b) {
  r /= 255
  g /= 255
  b /= 255
  const max = Math.max(r, g, b)
  const min = Math.min(r, g, b)
  const l = (max + min) / 2
  if (max === min) return { h: 0, s: 0 }
  const d = max - min
  const s = l > 0.5 ? d / (2 - max - min) : d / (max + min)
  let h
  if (max === r) h = (g - b) / d + (g < b ? 6 : 0)
  else if (max === g) h = (b - r) / d + 2
  else h = (r - g) / d + 4
  return { h: h * 60, s: s * 100 }
}

// 표지의 대표 색: 작게 줄여서 픽셀을 훑고, 너무 하얗거나 까만 부분은 빼고 채도 높은 색에 가중치
function coverHue(img) {
  try {
    const size = 24
    const c = document.createElement('canvas')
    c.width = size
    c.height = size
    const cx = c.getContext('2d', { willReadFrequently: true })
    cx.drawImage(img, 0, 0, size, size)
    const { data } = cx.getImageData(0, 0, size, size)
    let r = 0, g = 0, b = 0, total = 0
    for (let i = 0; i < data.length; i += 4) {
      const max = Math.max(data[i], data[i + 1], data[i + 2])
      const min = Math.min(data[i], data[i + 1], data[i + 2])
      if (max > 245 && min > 235) continue // 흰 여백
      if (max < 18) continue // 검은 부분
      const weight = 1 + (max - min) / 40
      r += data[i] * weight
      g += data[i + 1] * weight
      b += data[i + 2] * weight
      total += weight
    }
    if (!total) return FALLBACK_HUE
    return rgbToHs(r / total, g / total, b / total)
  } catch {
    return FALLBACK_HUE // 다른 주소의 그림이라 픽셀을 못 읽는 경우
  }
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
  ctx.fillStyle = 'rgba(255,255,255,0.22)'
  ctx.fill(path)
  if (fill > 0) {
    ctx.save()
    ctx.beginPath()
    ctx.rect(cx - r, cy - r, r * 2 * fill, r * 2)
    ctx.clip()
    ctx.fillStyle = '#fcd34d'
    ctx.fill(path)
    ctx.restore()
  }
}

// 배경: 흐린 표지 + 대표 색으로 덮기 + 아래로 갈수록 어둡게
function drawBackground(ctx, img, { h, s }) {
  const sat = Math.min(Math.max(s, 18), 55)
  ctx.fillStyle = `hsl(${h} ${sat}% 16%)`
  ctx.fillRect(0, 0, W, H)
  if (img) {
    ctx.save()
    ctx.filter = 'blur(70px) saturate(1.3)'
    ctx.globalAlpha = 0.55
    const scale = Math.max(W / img.width, H / img.height) * 1.3
    const iw = img.width * scale
    const ih = img.height * scale
    ctx.drawImage(img, (W - iw) / 2, (H - ih) / 2 - 120, iw, ih)
    ctx.restore()
  }
  const shade = ctx.createLinearGradient(0, 0, 0, H)
  shade.addColorStop(0, `hsl(${h} ${sat}% 14% / 0.45)`)
  shade.addColorStop(0.5, `hsl(${h} ${sat}% 11% / 0.75)`)
  shade.addColorStop(1, `hsl(${h} ${sat}% 7% / 0.96)`)
  ctx.fillStyle = shade
  ctx.fillRect(0, 0, W, H)

  // 아주 옅은 종이 질감 (점) - 화면이 너무 매끈해 보이지 않게
  ctx.save()
  ctx.globalAlpha = 0.035
  ctx.fillStyle = '#fff'
  for (let i = 0; i < 2200; i++) {
    const x = (Math.sin(i * 12.9898) * 43758.5453) % 1
    const y = (Math.sin(i * 78.233) * 12345.6789) % 1
    ctx.fillRect(Math.abs(x) * W, Math.abs(y) * H, 2, 2)
  }
  ctx.restore()
}

// 표지: 그림자 + 표지 + 책등 음영 + 살짝 비치는 빛
function drawCover(ctx, img, title, x, y, w, h, { h: hue, s }) {
  ctx.save()
  ctx.shadowColor = 'rgba(0,0,0,0.55)'
  ctx.shadowBlur = 70
  ctx.shadowOffsetY = 34
  roundRect(ctx, x, y, w, h, 10)
  ctx.fillStyle = `hsl(${hue} ${Math.min(s, 40)}% 30%)`
  ctx.fill()
  ctx.restore()

  ctx.save()
  roundRect(ctx, x, y, w, h, 10)
  ctx.clip()
  if (img) {
    // 표지 비율이 달라도 찌그러지지 않게 꽉 채워 자른다
    const scale = Math.max(w / img.width, h / img.height)
    const iw = img.width * scale
    const ih = img.height * scale
    ctx.drawImage(img, x + (w - iw) / 2, y + (h - ih) / 2, iw, ih)
  } else {
    ctx.fillStyle = 'rgba(255,255,255,0.92)'
    ctx.font = `700 40px ${FONT}`
    ctx.textAlign = 'left'
    ctx.textBaseline = 'alphabetic'
    wrapText(ctx, title, w - 80, 4).forEach((l, i) => ctx.fillText(l, x + 44, y + 100 + i * 54))
  }
  // 책등: 왼쪽 가장자리 접히는 부분
  const spine = ctx.createLinearGradient(x, 0, x + 34, 0)
  spine.addColorStop(0, 'rgba(0,0,0,0.38)')
  spine.addColorStop(0.35, 'rgba(255,255,255,0.16)')
  spine.addColorStop(0.5, 'rgba(0,0,0,0.12)')
  spine.addColorStop(1, 'rgba(0,0,0,0)')
  ctx.fillStyle = spine
  ctx.fillRect(x, y, 34, h)
  // 위에서 비치는 빛
  const gloss = ctx.createLinearGradient(x, y, x + w, y + h)
  gloss.addColorStop(0, 'rgba(255,255,255,0.14)')
  gloss.addColorStop(0.45, 'rgba(255,255,255,0)')
  ctx.fillStyle = gloss
  ctx.fillRect(x, y, w, h)
  ctx.restore()

  // 테두리 한 줄 (밝은 표지가 배경에 묻히지 않게)
  ctx.save()
  roundRect(ctx, x + 0.5, y + 0.5, w - 1, h - 1, 10)
  ctx.strokeStyle = 'rgba(255,255,255,0.12)'
  ctx.lineWidth = 1.5
  ctx.stroke()
  ctx.restore()
}

/**
 * @param {object} data
 *  label      : 위쪽 작은 글씨 (예: '한 줄 평', '완독', '문장 수집')
 *  title      : 책 제목
 *  author     : 저자
 *  thumbnailUrl : 표지 주소 (카카오)
 *  quote      : 가운데 큰 문장 (한 줄 평 / 완독 소감 / 수집한 문장)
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

  // 큰 원본 표지를 먼저, 안 되면 작은 표지로
  let img = null
  if (data.thumbnailUrl) {
    const large = largeCoverUrl(data.thumbnailUrl)
    img = await loadImage(proxiedImage(large))
    if (!img && large !== data.thumbnailUrl) img = await loadImage(proxiedImage(data.thumbnailUrl))
  }
  const tone = img ? coverHue(img) : FALLBACK_HUE

  drawBackground(ctx, img, tone)

  // ----- 맨 위: 브랜드 (왼쪽) + 라벨 (오른쪽) -----
  ctx.textBaseline = 'middle'
  ctx.textAlign = 'left'
  roundRect(ctx, PAD, 72, 52, 52, 14)
  ctx.fillStyle = '#fff'
  ctx.fill()
  ctx.fillStyle = '#18181b'
  ctx.font = `800 28px ${FONT}`
  ctx.textAlign = 'center'
  ctx.fillText('다', PAD + 26, 99)
  ctx.textAlign = 'left'
  ctx.fillStyle = '#fff'
  ctx.font = `800 32px ${FONT}`
  ctx.fillText('다독다독', PAD + 70, 99)

  if (data.label) {
    ctx.font = `700 26px ${FONT}`
    const lw = ctx.measureText(data.label).width + 48
    const lx = W - PAD - lw
    roundRect(ctx, lx, 74, lw, 50, 25)
    ctx.fillStyle = 'rgba(255,255,255,0.14)'
    ctx.fill()
    ctx.strokeStyle = 'rgba(255,255,255,0.28)'
    ctx.lineWidth = 1.5
    ctx.stroke()
    ctx.fillStyle = '#fff'
    ctx.textAlign = 'center'
    ctx.fillText(data.label, lx + lw / 2, 100)
  }

  // ----- 큰 표지 -----
  const coverW = 400
  const coverH = 580
  const coverX = (W - coverW) / 2
  const coverY = 172
  drawCover(ctx, img, data.title, coverX, coverY, coverW, coverH, tone)

  // ----- 문장 블록: 높이를 먼저 재고, 표지 아래와 맨 아래 사이 가운데에 놓는다 -----
  ctx.textBaseline = 'alphabetic'
  ctx.textAlign = 'center'
  const quoteSize = data.quote && data.quote.length > 60 ? 36 : 42
  const quoteLH = Math.round(quoteSize * 1.5)
  ctx.font = `600 ${quoteSize}px ${FONT}`
  const quoteLines = data.quote ? wrapText(ctx, data.quote, W - PAD * 2 - 40, data.quoteLines ?? 3) : []

  const starsH = data.rating ? 64 : 0
  const markH = quoteLines.length ? 56 : 0
  const quoteH = quoteLines.length * quoteLH
  const metaH = 96
  const blockH = starsH + markH + quoteH + metaH
  const areaTop = coverY + coverH + 40
  const areaBottom = H - 150
  let y = areaTop + Math.max(0, (areaBottom - areaTop - blockH) / 2)

  // 별점
  if (data.rating) {
    const r = 20
    const gap = 10
    const startX = W / 2 - (5 * r * 2 + 4 * gap) / 2 + r
    for (let i = 0; i < 5; i++) {
      const fill = data.rating >= i + 1 ? 1 : data.rating >= i + 0.5 ? 0.5 : 0
      drawStar(ctx, startX + i * (r * 2 + gap), y + r, r, fill)
    }
    y += starsH
  }

  // 큰 따옴표 + 문장
  if (quoteLines.length) {
    ctx.fillStyle = `hsl(${tone.h} 70% 78%)`
    ctx.font = `800 84px Georgia, 'Times New Roman', serif`
    ctx.fillText('“', W / 2, y + 66)
    y += markH + quoteSize
    ctx.fillStyle = '#fff'
    ctx.font = `600 ${quoteSize}px ${FONT}`
    quoteLines.forEach((l) => {
      ctx.fillText(l, W / 2, y)
      y += quoteLH
    })
    y -= quoteLH - quoteSize
  }

  // 짧은 선 + 『제목』 · 저자
  y += 36
  ctx.fillStyle = 'rgba(255,255,255,0.35)'
  ctx.fillRect(W / 2 - 24, y, 48, 3)
  y += 52
  ctx.font = `600 28px ${FONT}`
  ctx.fillStyle = 'rgba(255,255,255,0.78)'
  const meta = data.author ? `『${data.title}』 · ${data.author}` : `『${data.title}』`
  ctx.fillText(wrapText(ctx, meta, W - PAD * 2, 1)[0], W / 2, y)

  // ----- 맨 아래: 누가 언제 (왼쪽) + 사이트 안내 (오른쪽) -----
  ctx.fillStyle = 'rgba(255,255,255,0.12)'
  ctx.fillRect(PAD, H - 118, W - PAD * 2, 1.5)
  ctx.textBaseline = 'middle'
  ctx.font = `500 26px ${FONT}`
  ctx.fillStyle = 'rgba(255,255,255,0.7)'
  ctx.textAlign = 'left'
  ctx.fillText(wrapText(ctx, data.footer ?? '', W / 2, 1)[0] ?? '', PAD, H - 66)
  ctx.textAlign = 'right'
  ctx.fillStyle = 'rgba(255,255,255,0.5)'
  ctx.fillText('책을 읽고, 나누고, 다독이다', W - PAD, H - 66)

  return new Promise((resolve) => canvas.toBlob(resolve, 'image/png'))
}
