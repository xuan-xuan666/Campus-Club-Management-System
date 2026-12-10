import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/clubs',
    children: [
      {
        path: 'clubs',
        name: 'clubs',
        component: () => import('../views/ClubListView.vue'),
        meta: { title: '社团广场', roles: ['STUDENT', 'CLUB_ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'clubs/:id',
        name: 'clubDetail',
        component: () => import('../views/ClubDetailView.vue'),
        meta: { title: '社团详情', roles: ['STUDENT', 'CLUB_ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'notifications',
        name: 'notifications',
        component: () => import('../views/NotificationsView.vue'),
        meta: { title: '通知中心', roles: ['STUDENT', 'CLUB_ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'my/applications',
        name: 'myApplications',
        component: () => import('../views/MyApplicationsView.vue'),
        meta: { title: '我的申请', roles: ['STUDENT'] }
      },
      {
        path: 'my/clubs',
        name: 'myClubs',
        component: () => import('../views/MyClubsView.vue'),
        meta: { title: '我的社团', roles: ['STUDENT'] }
      },
      {
        path: 'admin/applications',
        name: 'adminApplications',
        component: () => import('../views/AdminApplicationsView.vue'),
        meta: { title: '审批中心', roles: ['CLUB_ADMIN'] }
      },
      {
        path: 'admin/club',
        name: 'adminClub',
        component: () => import('../views/AdminClubView.vue'),
        meta: { title: '我的社团', roles: ['CLUB_ADMIN'] }
      },
      {
        path: 'super/clubs',
        name: 'superClubs',
        component: () => import('../views/SuperClubsView.vue'),
        meta: { title: '社团管理', roles: ['SUPER_ADMIN'] }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/** 登录后各自的首页 */
export function homeOf(store) {
  if (store.isSuper) return '/super/clubs'
  return store.isAdmin ? '/admin/applications' : '/clubs'
}

router.beforeEach((to) => {
  const store = useUserStore()

  // 已登录还想去登录页，直接送回各自首页
  if (to.meta.public) {
    return store.isLoggedIn && to.name === 'login' ? homeOf(store) : true
  }

  if (!store.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  // 角色不匹配就送回自己的首页，避免学生点进管理员页面看到一堆 403
  if (to.meta.roles && !to.meta.roles.includes(store.role)) {
    return homeOf(store)
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 校园社团管理系统` : '校园社团管理系统'
})

export default router
