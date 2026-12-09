import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

const TOKEN_KEY = 'campus_token'
const USER_KEY = 'campus_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref(readUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const role = computed(() => user.value?.role || '')
  const isAdmin = computed(() => role.value === 'CLUB_ADMIN')
  const isSuper = computed(() => role.value === 'SUPER_ADMIN')
  const isStudent = computed(() => role.value === 'STUDENT')
  const displayName = computed(() => user.value?.realName || user.value?.username || '')

  /** 登录成功后保存 token 与用户信息 */
  function setAuth(payload) {
    token.value = payload.token
    user.value = payload.user
    localStorage.setItem(TOKEN_KEY, payload.token)
    localStorage.setItem(USER_KEY, JSON.stringify(payload.user))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, user, isLoggedIn, role, isAdmin, isSuper, isStudent, displayName, setAuth, logout }
})
