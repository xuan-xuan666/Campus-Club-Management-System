import request from './request'

/** 社团广场列表，params: { keyword } */
export function listClubs(params) {
  return request.get('/clubs', { params })
}

/** 社团详情 */
export function getClub(id) {
  return request.get(`/clubs/${id}`)
}

/** 我已加入的社团 */
export function myClubs() {
  return request.get('/my/clubs')
}

/** 退出社团 */
export function leaveClub(clubId) {
  return request.post(`/my/clubs/${clubId}/leave`)
}
