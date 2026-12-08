import request from './request'

/** 我社团的申请列表，status: PENDING / APPROVED / REJECTED / CANCELLED */
export function adminApplications(status) {
  return request.get('/admin/applications', { params: { status } })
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

/** 成员列表 */
export function adminMembers() {
  return request.get('/admin/members')
}
