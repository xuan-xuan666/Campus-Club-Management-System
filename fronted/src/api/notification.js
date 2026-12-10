import request from './request'

/** 我的通知，params: { unreadOnly, page, size } */
export function listNotifications(params) {
  return request.get('/notifications', { params })
}

/** 未读数（顶栏红点） */
export function unreadCount() {
  return request.get('/notifications/unread-count')
}

/** 标记单条已读 */
export function markRead(id) {
  return request.post(`/notifications/${id}/read`)
}

/** 全部标记已读 */
export function markAllRead() {
  return request.post('/notifications/read-all')
}
