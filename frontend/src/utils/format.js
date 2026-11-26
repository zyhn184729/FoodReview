import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

export function parseTime(value) {
  if (!value) return null
  return dayjs(value)
}

export function timeAgo(value) {
  const time = parseTime(value)
  if (!time || !time.isValid()) return ''
  const now = dayjs()
  if (now.diff(time, 'day') >= 30) {
    return time.format('YYYY.MM.DD')
  }
  return time.fromNow()
}

export function formatDate(value, pattern = 'YYYY.MM.DD') {
  const time = parseTime(value)
  return time && time.isValid() ? time.format(pattern) : '—'
}

export function formatDateTime(value) {
  return formatDate(value, 'YYYY.MM.DD HH:mm')
}

export function excerpt(text, length = 68) {
  if (!text) return ''
  const clean = text.replace(/\s+/g, ' ').trim()
  return clean.length > length ? `${clean.slice(0, length)}…` : clean
}

export function ratingLabel(rating) {
  const value = Number(rating || 0)
  if (value >= 4.8) return '封神推荐'
  if (value >= 4.2) return '值得再点'
  if (value >= 3.5) return '可以一试'
  if (value >= 2.5) return '中规中矩'
  if (value > 0) return '谨慎尝试'
  return '暂无评分'
}

export function initialOf(name) {
  if (!name) return '食'
  const text = String(name).trim()
  if (/^[a-zA-Z]/.test(text)) {
    return text.slice(0, 1).toUpperCase()
  }
  return text.slice(0, 1)
}

const gradients = [
  'linear-gradient(135deg, #f5a56f 0%, #e4572e 100%)',
  'linear-gradient(135deg, #8bb7a2 0%, #2f5d50 100%)',
  'linear-gradient(135deg, #f3c46f 0%, #d9902f 100%)',
  'linear-gradient(135deg, #a9b7d0 0%, #4d6488 100%)',
  'linear-gradient(135deg, #e9a1a1 0%, #b54b4b 100%)',
  'linear-gradient(135deg, #b8a5d8 0%, #6d5598 100%)'
]

export function avatarStyle(name) {
  const text = String(name || '食')
  let hash = 0
  for (let i = 0; i < text.length; i++) {
    hash = (hash * 31 + text.charCodeAt(i)) >>> 0
  }
  return { background: gradients[hash % gradients.length] }
}

export function isOwn(item, uid) {
  return Boolean(uid && item && Number(item.uid) === Number(uid))
}
