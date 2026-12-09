<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getMe } from '../api/auth'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

// 刷新页面后用 /api/auth/me 校验 token 并同步最新用户信息；
// token 过期时 axios 拦截器会自动清理并跳登录
onMounted(async () => {
  try {
    store.user = await getMe()
  } catch {
    // 拦截器已处理
  }
})

const menus = computed(() => {
  if (store.isSuper) {
    return [
      { index: '/super/clubs', label: '社团管理' },
      { index: '/clubs', label: '社团广场' }
    ]
  }
  if (store.isAdmin) {
    return [
      { index: '/admin/applications', label: '审批中心' },
      { index: '/admin/club', label: '我的社团' },
      { index: '/clubs', label: '社团广场' }
    ]
  }
  return [
    { index: '/clubs', label: '社团广场' },
    { index: '/my/applications', label: '我的申请' },
    { index: '/my/clubs', label: '我的社团' }
  ]
})

const activeMenu = computed(() => route.path)

const roleLabel = computed(() =>
  store.isSuper ? '超级管理员' : store.isAdmin ? '社团管理员' : '学生'
)

const roleTagType = computed(() =>
  store.isSuper ? 'danger' : store.isAdmin ? 'warning' : 'success'
)

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  store.logout()
  router.replace({ name: 'login' })
}
</script>

<template>
  <el-container class="layout">
    <el-header class="layout-header" height="64px">
      <div class="brand">🎓 校园社团管理系统</div>
      <el-menu mode="horizontal" :default-active="activeMenu" :ellipsis="false" router class="nav">
        <el-menu-item v-for="item in menus" :key="item.index" :index="item.index">
          {{ item.label }}
        </el-menu-item>
      </el-menu>
      <div class="user-box">
        <el-tag :type="roleTagType" effect="dark" round size="small">{{ roleLabel }}</el-tag>
        <span class="user-name">{{ store.displayName }}</span>
        <el-button link type="primary" @click="handleLogout">退出</el-button>
      </div>
    </el-header>

    <el-main class="layout-main">
      <router-view />
    </el-main>
  </el-container>
</template>
