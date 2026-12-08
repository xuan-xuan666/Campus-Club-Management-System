<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelApplication, myApplications } from '../api/apply'
import { APPLY_STATUS, formatDateTime, statusOf } from '../utils/dict'

const loading = ref(false)
const rows = ref([])
const cancellingId = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await myApplications({ page: page.value, size: size.value })
    rows.value = data.list || []
    total.value = data.total || 0
  } catch {
    rows.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(`确定要撤回对「${row.clubName}」的申请吗？`, '撤回申请', {
      type: 'warning',
      confirmButtonText: '撤回',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  cancellingId.value = row.id
  try {
    await cancelApplication(row.id)
    ElMessage.success('已撤回申请')
    // 撤回后如果当前页空了，回退一页再刷新
    if (rows.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await load()
  } catch {
    // 拦截器已提示
  } finally {
    cancellingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">我的申请</h2>
      <p class="page-desc">查看申请进度；待审批的申请可以撤回，被拒绝后可以重新申请</p>
    </div>
    <el-button :loading="loading" @click="load">刷新</el-button>
  </div>

  <div class="panel">
    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column prop="clubName" label="社团" min-width="130">
        <template #default="{ row }">
          <span style="font-weight: 600">{{ row.clubName }}</span>
          <el-tag v-if="row.clubCategory" size="small" type="info" effect="plain" style="margin-left: 6px">
            {{ row.clubCategory }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="reason" label="申请理由" min-width="200" show-overflow-tooltip />

      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusOf(APPLY_STATUS, row.status).type" size="small">
            {{ statusOf(APPLY_STATUS, row.status).text }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="申请时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.applyTime) }}</template>
      </el-table-column>

      <el-table-column label="处理时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.handleTime) }}</template>
      </el-table-column>

      <el-table-column prop="handleRemark" label="审批意见" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.handleRemark || '-' }}</template>
      </el-table-column>

      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.canCancel"
            link
            type="danger"
            :loading="cancellingId === row.id"
            @click="handleCancel(row)"
          >
            撤回
          </el-button>
          <span v-else style="color: #b6bfcc">-</span>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="还没有提交过申请" />
      </template>
    </el-table>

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
