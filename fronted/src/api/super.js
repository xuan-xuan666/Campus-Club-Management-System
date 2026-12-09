import request from './request'

/** 全部社团（含停用），params: { keyword, page, size } */
export function superClubs(params) {
  return request.get('/super/clubs', { params })
}

/** 创建社团（同时创建管理员账号） */
export function createClub(data) {
  return request.post('/super/clubs', data)
}

/** 修改社团基本信息 */
export function updateClub(id, data) {
  return request.put(`/super/clubs/${id}`, data)
}

/** 启用 / 停用：status=1 启用，status=0 停用 */
export function updateClubStatus(id, status) {
  return request.post(`/super/clubs/${id}/status`, { status })
}
