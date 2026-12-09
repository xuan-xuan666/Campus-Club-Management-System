<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getClub, listClubs } from '../api/club'
import { applyClub } from '../api/apply'
import { useUserStore } from '../stores/user'
import { CLUB_MY_STATUS, statusOf } from '../utils/dict'

const store = useUserStore()
// 只有学生能提交入社申请；社团管理员和超管都只能浏览
const isStudent = computed(() => store.isStudent)

const keyword = ref('')
const loading = ref(false)
const clubs = ref([])
const page = ref(1)
const size = ref(6)
const total = ref(0)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const applyVisible = ref(false)
const applyFormRef = ref(null)
const applying = ref(false)
const applyTarget = ref(null)
const applyForm = reactive({ reason: '' })

const applyRules = {
  reason: [
    { required: true, message: '请填写申请理由', trigger: 'blur' },
    { max: 200, message: '申请理由不能超过 200 字', trigger: 'blur' }
  ]
}

async function loadClubs() {
  loading.value = true
  try {
    const data = await listClubs({
      keyword: keyword.value.trim() || undefined,
      page: page.value,
      size: size.value
    })
    clubs.value = data.list || []
    total.value = data.total || 0
  } catch {
    clubs.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/** 搜索时回到第一页，否则可能停在一个空页上 */
function handleSearch() {
  page.value = 1
  loadClubs()
}

async function openDetail(club) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getClub(club.id)
  } catch {
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openApply(club) {
  applyTarget.value = club
  applyForm.reason = ''
  applyVisible.value = true
}

async function submitApply() {
  if (!applyFormRef.value) return
  try {
    await applyFormRef.value.validate()
  } catch {
    return
  }

  applying.value = true
  try {
    await applyClub(applyTarget.value.id, applyForm.reason.trim())
    ElMessage.success('申请已提交，等待社团管理员审核')
    applyVisible.value = false
    detailVisible.value = false
    await loadClubs()
  } catch {
    // 拦截器已提示（如"你已经是该社团成员"）
  } finally {
    applying.value = false
  }
}

function actionText(club) {
  switch (club.myStatus) {
    case 'PENDING':
      return '审核中'
    case 'MEMBER':
      return '已加入'
    case 'REJECTED':
      return '重新申请'
    default:
      return '加入社团'
  }
}

function actionDisabled(club) {
  return club.myStatus === 'PENDING' || club.myStatus === 'MEMBER'
}

onMounted(loadClubs)
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">社团广场</h2>
      <p class="page-desc">
        {{ isStudent ? '找到感兴趣的社团，提交申请等待管理员审核' : '社团管理员可查看全部社团（管理员账号不能提交入社申请）' }}
      </p>
    </div>
    <el-input
      v-model="keyword"
      placeholder="搜索社团名称或分类"
      clearable
      style="width: 260px"
      @keyup.enter="handleSearch"
      @clear="handleSearch"
    >
      <template #append>
        <el-button @click="handleSearch">搜索</el-button>
      </template>
    </el-input>
  </div>

  <div v-loading="loading">
    <el-row v-if="clubs.length" :gutter="16">
      <el-col v-for="club in clubs" :key="club.id" :xs="24" :sm="12" :md="8" style="margin-bottom: 16px">
        <el-card class="club-card" shadow="hover">
          <div class="club-name">
            {{ club.name }}
            <el-tag size="small" type="info" effect="plain">{{ club.category }}</el-tag>
          </div>
          <p class="club-desc">{{ club.description }}</p>
          <div class="club-meta">
            <span>管理员：{{ club.adminName }}</span>
            <span>{{ club.memberCount }} 人</span>
          </div>
          <div class="card-foot">
            <el-tag :type="statusOf(CLUB_MY_STATUS, club.myStatus).type" size="small">
              {{ statusOf(CLUB_MY_STATUS, club.myStatus).text }}
            </el-tag>
            <div>
              <el-button link type="primary" @click="openDetail(club)">详情</el-button>
              <el-button
                v-if="isStudent"
                type="primary"
                size="small"
                :disabled="actionDisabled(club)"
                @click="openApply(club)"
              >
                {{ actionText(club) }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-else-if="!loading" description="没有找到匹配的社团" />

    <div v-if="total > 0" style="display: flex; justify-content: center; margin-top: 8px">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="loadClubs"
      />
    </div>
  </div>

  <!-- 申请对话框 -->
  <el-dialog v-model="applyVisible" title="申请加入社团" width="460px">
    <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-position="top">
      <el-form-item label="社团">
        <el-input :model-value="applyTarget?.name" disabled />
      </el-form-item>
      <el-form-item label="申请理由" prop="reason">
        <el-input
          v-model="applyForm.reason"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="简单说明一下你为什么想加入这个社团"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="applyVisible = false">取消</el-button>
      <el-button type="primary" :loading="applying" @click="submitApply">提交申请</el-button>
    </template>
  </el-dialog>

  <!-- 详情对话框 -->
  <el-dialog v-model="detailVisible" title="社团详情" width="520px">
    <div v-loading="detailLoading" style="min-height: 120px">
      <template v-if="detail">
        <h3 style="margin: 0 0 8px">{{ detail.name }}</h3>
        <el-space wrap style="margin-bottom: 12px">
          <el-tag type="info" effect="plain">{{ detail.category }}</el-tag>
          <el-tag :type="statusOf(CLUB_MY_STATUS, detail.myStatus).type" size="small">
            {{ statusOf(CLUB_MY_STATUS, detail.myStatus).text }}
          </el-tag>
        </el-space>
        <p style="color: #5c6b7a; line-height: 1.8">{{ detail.description }}</p>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="管理员">{{ detail.adminName }}</el-descriptions-item>
          <el-descriptions-item label="成员数">{{ detail.memberCount }} 人</el-descriptions-item>
          <el-descriptions-item label="社团 ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ String(detail.createdAt || '').slice(0, 10) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
    <template #footer>
      <el-button @click="detailVisible = false">关闭</el-button>
      <el-button
        v-if="isStudent && detail && !actionDisabled(detail)"
        type="primary"
        @click="openApply(detail)"
      >
        {{ actionText(detail) }}
      </el-button>
    </template>
  </el-dialog>
</template>
