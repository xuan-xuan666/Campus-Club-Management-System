<script setup>
import { onMounted, ref } from 'vue'
import { myClubs } from '../api/club'
import { formatDateTime } from '../utils/dict'

const loading = ref(false)
const clubs = ref([])

async function load() {
  loading.value = true
  try {
    clubs.value = await myClubs()
  } catch {
    clubs.value = []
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
      <p class="page-desc">审批通过后，社团会出现在这里</p>
    </div>
    <el-button :loading="loading" @click="load">刷新</el-button>
  </div>

  <div v-loading="loading">
    <el-row v-if="clubs.length" :gutter="16">
      <el-col v-for="club in clubs" :key="club.id" :xs="24" :sm="12" :md="8" style="margin-bottom: 16px">
        <el-card class="club-card" shadow="hover">
          <div class="club-name">
            {{ club.name }}
            <el-tag size="small" type="success" effect="dark">
              {{ club.myRole === 'ADMIN' ? '管理员' : '成员' }}
            </el-tag>
          </div>
          <p class="club-desc">{{ club.description }}</p>
          <div class="club-meta">
            <span>管理员：{{ club.adminName }}</span>
            <span>{{ club.memberCount }} 人</span>
          </div>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="加入时间">{{ formatDateTime(club.joinTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
    <div v-else-if="!loading" class="panel">
      <el-empty description="还没有加入任何社团，去社团广场看看吧" />
    </div>
  </div>
</template>
