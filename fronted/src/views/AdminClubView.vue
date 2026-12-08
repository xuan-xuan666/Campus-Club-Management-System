<script setup>
import { onMounted, ref } from 'vue'
import { adminClub, adminMembers } from '../api/admin'
import { formatDateTime } from '../utils/dict'

const loading = ref(false)
const club = ref(null)
const members = ref([])
const memberPage = ref(1)
const memberSize = ref(10)
const memberTotal = ref(0)

async function load() {
  loading.value = true
  try {
    const [clubData, memberData] = await Promise.all([
      adminClub(),
      adminMembers({ page: memberPage.value, size: memberSize.value })
    ])
    club.value = clubData
    members.value = memberData.list || []
    memberTotal.value = memberData.total || 0
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">我的社团</h2>
      <p class="page-desc">社团基本信息与成员名单</p>
    </div>
    <el-button :loading="loading" @click="load">刷新</el-button>
  </div>

  <div v-loading="loading">
    <el-card v-if="club" class="panel" shadow="never" style="margin-bottom: 16px">
      <template #header>
        <div style="display: flex; align-items: center; justify-content: space-between">
          <span style="font-weight: 700; font-size: 16px">{{ club.name }}</span>
          <el-tag type="info" effect="plain">{{ club.category }}</el-tag>
        </div>
      </template>
      <p style="color: #5c6b7a; line-height: 1.8; margin-top: 0">{{ club.description }}</p>
      <el-row :gutter="16">
        <el-col :span="6">
          <el-statistic title="成员数" :value="club.memberCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="待审批" :value="club.pendingCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="社团管理员" :value="club.adminName" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="创建时间" :value="String(club.createdAt || '').slice(0, 10)" />
        </el-col>
      </el-row>
    </el-card>

    <div class="panel">
      <h3 style="margin: 0 0 14px; font-size: 16px">成员名单（{{ memberTotal }}）</h3>
      <el-table :data="members" stripe style="width: 100%">
        <el-table-column prop="username" label="学号 / 账号" width="160" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column label="身份" width="110">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'success'" size="small" effect="plain">
              {{ row.role === 'ADMIN' ? '管理员' : '成员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="加入时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.joinTime) }}</template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有成员" />
        </template>
      </el-table>

      <div v-if="memberTotal > memberSize" style="display: flex; justify-content: flex-end; margin-top: 14px">
        <el-pagination
          v-model:current-page="memberPage"
          :page-size="memberSize"
          :total="memberTotal"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>
