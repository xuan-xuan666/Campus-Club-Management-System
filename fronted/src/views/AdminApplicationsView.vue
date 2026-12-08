<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApplications, adminClub, approveApplication, rejectApplication } from '../api/admin'
import { APPLY_STATUS, formatDateTime, statusOf } from '../utils/dict'

const TABS = [
  { name: 'PENDING', label: '待审批' },
  { name: 'APPROVED', label: '已通过' },
  { name: 'REJECTED', label: '已拒绝' },
  { name: 'CANCELLED', label: '已撤回' }
]

const activeStatus = ref('PENDING')
const loading = ref(false)
const rows = ref([])
const club = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const handleState = reactive({
  visible: false,
  action: 'approve',
  row: null,
  remark: '',
  loading: false
})

const pendingCount = computed(() => club.value?.pendingCount ?? 0)
const isApprove = computed(() => handleState.action === 'approve')

async function loadList() {
  loading.value = true
  try {
    const data = await adminApplications({
      status: activeStatus.value,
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

/** 切换 Tab 时回到第一页 */
function handleTabChange() {
  page.value = 1
  loadList()
}

async function loadClub() {
  try {
    club.value = await adminClub()
  } catch {
    club.value = null
  }
}

async function refreshAll() {
  await Promise.all([loadList(), loadClub()])
}

function openHandle(row, action) {
  handleState.row = row
  handleState.action = action
  handleState.remark = ''
  handleState.visible = true
}

async function submitHandle() {
  handleState.loading = true
  try {
    const { row, action, remark } = handleState
    if (action === 'approve') {
      await approveApplication(row.id, remark.trim() || undefined)
      ElMessage.success(`已同意「${row.studentName}」加入社团`)
    } else {
      await rejectApplication(row.id, remark.trim() || undefined)
      ElMessage.success(`已拒绝「${row.studentName}」的申请`)
    }
    handleState.visible = false
    // 处理掉最后一条时回退一页，避免停在空页
    if (rows.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await refreshAll()
  } catch {
    // 拦截器已提示（如"该申请已被处理，请刷新列表"）
  } finally {
    handleState.loading = false
  }
}

onMounted(refreshAll)
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">
        审批中心
        <el-badge v-if="pendingCount" :value="pendingCount" type="danger" style="margin-left: 6px" />
      </h2>
      <p class="page-desc">
        {{ club ? `正在管理：${club.name}　成员 ${club.memberCount} 人` : '加载社团信息…' }}
      </p>
    </div>
    <el-button :loading="loading" @click="refreshAll">刷新</el-button>
  </div>

  <div class="panel">
    <el-tabs v-model="activeStatus" @tab-change="handleTabChange">
      <el-tab-pane v-for="tab in TABS" :key="tab.name" :name="tab.name" :label="tab.label" />
    </el-tabs>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="申请人" min-width="140">
        <template #default="{ row }">
          <div style="font-weight: 600">{{ row.studentName }}</div>
          <div style="color: #8b96a5; font-size: 12px">{{ row.studentUsername }}</div>
        </template>
      </el-table-column>

      <el-table-column prop="reason" label="申请理由" min-width="220" show-overflow-tooltip />

      <el-table-column label="申请时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.applyTime) }}</template>
      </el-table-column>

      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusOf(APPLY_STATUS, row.status).type" size="small">
            {{ statusOf(APPLY_STATUS, row.status).text }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="处理时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.handleTime) }}</template>
      </el-table-column>

      <el-table-column label="审批意见" min-width="130" show-overflow-tooltip>
        <template #default="{ row }">{{ row.handleRemark || '-' }}</template>
      </el-table-column>

      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING'">
            <el-button link type="success" @click="openHandle(row, 'approve')">同意</el-button>
            <el-button link type="danger" @click="openHandle(row, 'reject')">拒绝</el-button>
          </template>
          <span v-else style="color: #b6bfcc">已处理</span>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty :description="activeStatus === 'PENDING' ? '没有待审批的申请' : '暂无记录'" />
      </template>
    </el-table>

    <div v-if="total > size" style="display: flex; justify-content: flex-end; margin-top: 14px">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="loadList"
      />
    </div>
  </div>

  <el-dialog
    v-model="handleState.visible"
    :title="isApprove ? '同意加入申请' : '拒绝加入申请'"
    width="440px"
  >
    <el-alert
      v-if="handleState.row"
      :type="isApprove ? 'success' : 'warning'"
      :closable="false"
      show-icon
      style="margin-bottom: 14px"
      :title="`${handleState.row.studentName} 申请加入 ${handleState.row.clubName}`"
    />
    <el-form label-position="top">
      <el-form-item :label="isApprove ? '欢迎语（选填）' : '拒绝原因（选填）'">
        <el-input
          v-model="handleState.remark"
          type="textarea"
          :rows="3"
          maxlength="200"
          show-word-limit
          :placeholder="isApprove ? '例如：欢迎加入，周六见！' : '例如：本次招新名额已满'"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleState.visible = false">取消</el-button>
      <el-button
        :type="isApprove ? 'success' : 'danger'"
        :loading="handleState.loading"
        @click="submitHandle"
      >
        {{ isApprove ? '确认同意' : '确认拒绝' }}
      </el-button>
    </template>
  </el-dialog>
</template>
