<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listNotifications, markAllRead, markRead } from '../api/notification'
import { formatDateTime } from '../utils/dict'

const loading = ref(false)
const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const onlyUnread = ref(false)

const TYPE_TAG = {
  APPLY_APPROVED: 'success',
  APPLY_REJECTED: 'danger',
  NEW_APPLY: 'warning',
  CLUB_NOTICE: 'primary'
}

async function load() {
  loading.value = true
  try {
    const data = await listNotifications({
      unreadOnly: onlyUnread.value || undefined,
      page: page.value,
      size: size.value
    })
    rows.value = data.list || []
    total.value = data.total || 0
  } catch {
    rows.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function switchFilter() {
  page.value = 1
  load()
}

async function handleRead(row) {
  if (row.isRead === 1) return
  try {
    await markRead(row.id)
    await load()
  } catch {
    // 拦截器已提示
  }
}

async function handleAllRead() {
  try {
    await markAllRead()
    ElMessage.success('已全部标记为已读')
    await load()
  } catch {
    // 拦截器已提示
  }
}

onMounted(load)
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">通知中心</h2>
      <p class="page-desc">审批结果、新的入社申请、社团公告都会在这里提醒你</p>
    </div>
    <div style="display: flex; gap: 10px; align-items: center">
      <el-radio-group v-model="onlyUnread" @change="switchFilter">
        <el-radio-button :value="false">全部</el-radio-button>
        <el-radio-button :value="true">只看未读</el-radio-button>
      </el-radio-group>
      <el-button @click="handleAllRead">全部已读</el-button>
    </div>
  </div>

  <div class="panel" v-loading="loading">
    <div v-if="rows.length" class="notify-page-list">
      <div
        v-for="item in rows"
        :key="item.id"
        class="notify-item"
        :class="{ 'is-unread': item.isRead === 0 }"
        @click="handleRead(item)"
      >
        <div class="notify-item-head">
          <el-tag :type="TYPE_TAG[item.type] || 'info'" size="small" effect="plain">
            {{ item.typeText }}
          </el-tag>
          <span class="notify-item-title">{{ item.title }}</span>
          <span v-if="item.isRead === 0" class="notify-dot" />
          <span class="notify-item-time">{{ formatDateTime(item.createdAt) }}</span>
        </div>
        <div v-if="item.content" class="notify-item-content">{{ item.content }}</div>
      </div>
    </div>

    <el-empty v-else-if="!loading" :description="onlyUnread ? '没有未读通知' : '还没有收到任何通知'" />

    <div v-if="total > size" style="display: flex; justify-content: flex-end; margin-top: 14px">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="load"
      />
    </div>
  </div>
</template>
