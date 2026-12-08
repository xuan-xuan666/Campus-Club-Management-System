/** 申请状态（管理员/学生通用） */
export const APPLY_STATUS = {
  PENDING: { text: '待审批', type: 'warning' },
  APPROVED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' },
  CANCELLED: { text: '已撤回', type: 'info' }
}

/** 学生与社团的关系（社团广场里的 myStatus） */
export const CLUB_MY_STATUS = {
  NONE: { text: '未申请', type: 'info' },
  PENDING: { text: '审核中', type: 'warning' },
  MEMBER: { text: '已加入', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' }
}

export function statusOf(dict, key) {
  return dict[key] || { text: key || '未知', type: 'info' }
}

/** 后端返回 ISO 字符串（2026-11-28T20:15:00），这里转成 2026-11-28 20:15 */
export function formatDateTime(value) {
  if (!value) return '-'
  const text = String(value).replace('T', ' ')
  return text.length > 16 ? text.slice(0, 16) : text
}
