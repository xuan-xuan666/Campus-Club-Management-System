import request from './request'

/** 我社团的申请列表，params: { status, page, size } */
export function adminApplications(params) {
  return request.get('/admin/applications', { params })
}

/** 同意申请 */
export function approveApplication(id, remark) {
  return request.post(`/admin/applications/${id}/approve`, { remark })
}

/** 拒绝申请 */
export function rejectApplication(id, remark) {
  return request.post(`/admin/applications/${id}/reject`, { remark })
}

/** 我的社团信息（含成员数、待审批数） */
export function adminClub() {
  return request.get('/admin/myclub')
}

/** 成员列表（分页） */
export function adminMembers(params) {
  return request.get('/admin/members', { params })
}

/** 移除成员 */
export function removeMember(userId) {
  return request.delete(`/admin/members/${userId}`)
}

/** 转让社团管理员 */
export function transferAdmin(userId) {
  return request.post(`/admin/members/${userId}/transfer-admin`)
}
