<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login as loginApi } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6~32 位', trigger: 'blur' }
  ]
}

const demoAccounts = [
  { label: '学生 stu001', username: 'stu001' },
  { label: '管理员 admin01', username: 'admin01' },
  { label: '超管 super', username: 'super' }
]

function useDemo(account) {
  form.username = account.username
  form.password = '123456'
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const data = await loginApi({ username: form.username.trim(), password: form.password })
    store.setAuth(data)
    ElMessage.success(`欢迎回来，${data.user.realName || data.user.username}`)

    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    const home =
      data.user.role === 'SUPER_ADMIN'
        ? '/super/clubs'
        : data.user.role === 'CLUB_ADMIN'
          ? '/admin/applications'
          : '/clubs'
    router.replace(redirect || home)
  } catch {
    // 失败提示由 axios 拦截器统一弹出
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <h1 class="login-title">校园社团管理系统</h1>
      <p class="login-sub">学生申请加入社团 · 管理员审批成员</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleSubmit">
        <el-form-item label="用户名 / 学号" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
          />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="handleSubmit">
          登 录
        </el-button>
      </el-form>

      <div class="login-hint">
        <div>演示账号（密码均为 123456），点击可自动填充：</div>
        <div>
          <el-tag
            v-for="account in demoAccounts"
            :key="account.username"
            class="account-chip"
            type="primary"
            effect="plain"
            size="small"
            @click="useDemo(account)"
          >
            {{ account.label }}
          </el-tag>
        </div>
        <div>
          学生 stu001 ~ stu012　管理员 admin01 ~ admin07（七个社团各一个管理员）
        </div>
      </div>
    </el-card>
  </div>
</template>
