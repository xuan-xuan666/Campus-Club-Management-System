import request from './request'

/** 提交加入申请 */
export function applyClub(clubId, reason) {
  return request.post(`/clubs/${clubId}/apply`, { reason })
}

/** 我的申请记录（分页） */
export function myApplications(params) {
  return request.get('/my/applications', { params })
}

/** 撤回申请 */
export function cancelApplication(id) {
  return request.post(`/my/applications/${id}/cancel`)
}
