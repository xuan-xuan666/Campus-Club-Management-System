import request from './request'

/** 某社团的公告（所有人可见），params: { page, size } */
export function clubPosts(clubId, params) {
  return request.get(`/clubs/${clubId}/posts`, { params })
}

/** 我社团的公告（管理用），params: { page, size } */
export function adminPosts(params) {
  return request.get('/admin/posts', { params })
}

/** 发布公告 */
export function createPost(data) {
  return request.post('/admin/posts', data)
}

/** 删除公告 */
export function deletePost(id) {
  return request.delete(`/admin/posts/${id}`)
}
