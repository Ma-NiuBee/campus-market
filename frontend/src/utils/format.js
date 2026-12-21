export const PRODUCT_STATUS = {
  ON_SALE: { label: '在售', cls: 'badge-green' },
  PENDING: { label: '待审核', cls: 'badge-amber' },
  REJECTED: { label: '已驳回', cls: 'badge-red' },
  OFF_SHELF: { label: '已下架', cls: 'badge-gray' },
  LOCKED: { label: '交易中', cls: 'badge-blue' },
  SOLD: { label: '已售出', cls: 'badge-gray' }
}

export const ORDER_STATUS = {
  PENDING: { label: '待确认', cls: 'badge-amber' },
  COMPLETED: { label: '已完成', cls: 'badge-green' },
  CANCELLED: { label: '已取消', cls: 'badge-gray' }
}

export function formatTime(value) {
  if (!value) return ''
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

export function fromNow(value) {
  if (!value) return ''
  const t = new Date(value).getTime()
  const diff = Date.now() - t
  if (diff < 60 * 1000) return '刚刚'
  if (diff < 3600 * 1000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400 * 1000) return `${Math.floor(diff / 3600000)} 小时前`
  if (diff < 30 * 86400 * 1000) return `${Math.floor(diff / 86400000)} 天前`
  return formatTime(value).slice(0, 10)
}
