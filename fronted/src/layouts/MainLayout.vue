<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMe } from '../api/auth'
import { listNotifications, markRead, unreadCount } from '../api/notification'
import { useUserStore } from '../stores/user'
import { formatDateTime } from '../utils/dict'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

// ---------- 站内通知 ----------
const unread = ref(0)
const recent = ref([])
const POLL_INTERVAL = 30_000
let pollTimer = null

async function loadUnread() {
  try {
    unread.value = await unreadCount()
  } catch {
    // 拦截器已提示
  }
}

async function loadRecent() {
  try {
    const data = await listNotifications({ page: 1, size: 5 })
    recent.value = data.list || []
  } catch {
    recent.value = []
  }
}

async function loadNotifications() {
  await Promise.all([loadUnread(), loadRecent()])
}

/** 点击通知：先标已读，再按类型跳到对应页面 */
async function openNotification(item) {
  if (item.isRead === 0) {
    try {
      await markRead(item.id)
    } catch {
      // 幂等，失败也不影响跳转
    }
  }
  await loadNotifications()

  if (item.type === 'NEW_APPLY') {
    router.push('/admin/applications')
  } else if (item.type === 'APPLY_APPROVED' || item.type === 'APPLY_REJECTED') {
    router.push('/my/applications')
  } else {
    router.push('/clubs')
  }
}

function goAllNotifications() {
  router.push('/notifications')
}

onMounted(async () => {
  // 刷新页面后用 /api/auth/me 校验 token 并同步最新用户信息；
  // token 过期时 axios 拦截器会自动清理并跳登录
  try {
    store.user = await getMe()
  } catch {
    // 拦截器已处理
  }
  await loadNotifications()
  // 30 秒轮询未读数：够用且零依赖（将来可换成 WebSocket 实时推送）
  pollTimer = setInterval(loadNotifications, POLL_INTERVAL)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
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
        <!-- 站内通知：红点 + 最近 5 条 -->
        <el-popover placement="bottom-end" :width="340" trigger="click" @show="loadNotifications">
          <template #reference>
            <el-badge :value="unread" :hidden="unread === 0" :max="99" class="bell">
              <span class="bell-icon">🔔</span>
            </el-badge>
          </template>

          <div class="notify-head">
            <span style="font-weight: 600">通知</span>
            <el-button link type="primary" size="small" @click="goAllNotifications">
              查看全部
            </el-button>
          </div>

          <div v-if="recent.length" class="notify-list">
            <div
              v-for="item in recent"
              :key="item.id"
              class="notify-item"
              :class="{ 'is-unread': item.isRead === 0 }"
              @click="openNotification(item)"
            >
              <div class="notify-title">{{ item.title }}</div>
              <div class="notify-content">{{ item.content }}</div>
              <div class="notify-time">{{ formatDateTime(item.createdAt) }}</div>
            </div>
          </div>
          <el-empty v-else description="暂时没有通知" :image-size="60" />
        </el-popover>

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
