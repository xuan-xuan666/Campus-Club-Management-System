import request from './request'

/** 登录，返回 { token, tokenType, expiresIn, user } */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 当前登录用户（刷新页面校验 token 用） */
export function getMe() {
  return request.get('/auth/me')
}
