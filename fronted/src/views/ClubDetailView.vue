<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getClub } from '../api/club'
import { applyClub } from '../api/apply'
import { clubPosts } from '../api/post'
import { useUserStore } from '../stores/user'
import { CLUB_MY_STATUS, formatDateTime, statusOf } from '../utils/dict'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const clubId = computed(() => Number(route.params.id))
const isStudent = computed(() => store.isStudent)

const club = ref(null)
const loading = ref(false)

const posts = ref([])
const postPage = ref(1)
const postSize = ref(5)
const postTotal = ref(0)
const postLoading = ref(false)

const applyVisible = ref(false)
const applyFormRef = ref(null)
const applying = ref(false)
const applyForm = reactive({ reason: '' })
const applyRules = {
  reason: [
    { required: true, message: '请填写申请理由', trigger: 'blur' },
    { max: 200, message: '申请理由不能超过 200 字', trigger: 'blur' }
  ]
}

const myStatus = computed(() => club.value?.myStatus || 'NONE')
const canApply = computed(() => !['PENDING', 'MEMBER'].includes(myStatus.value))

function actionText() {
  switch (myStatus.value) {
    case 'PENDING':
      return '审核中'
    case 'MEMBER':
      return '已加入'
    case 'REJECTED':
      return '重新申请'
    default:
      return '申请加入'
  }
}

async function loadClub() {
  loading.value = true
  try {
    club.value = await getClub(clubId.value)
  } catch {
    club.value = null
  } finally {
    loading.value = false
  }
}

async function loadPosts() {
  postLoading.value = true
  try {
    const data = await clubPosts(clubId.value, { page: postPage.value, size: postSize.value })
    posts.value = data.list || []
    postTotal.value = data.total || 0
  } catch {
    posts.value = []
    postTotal.value = 0
  } finally {
    postLoading.value = false
  }
}

function openApply() {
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
    await applyClub(clubId.value, applyForm.reason.trim())
    ElMessage.success('申请已提交，等待社团管理员审核')
    applyVisible.value = false
    await loadClub()
  } catch {
    // 拦截器已提示
  } finally {
    applying.value = false
  }
}

onMounted(() => {
  loadClub()
  loadPosts()
})
</script>

<template>
  <div style="margin-bottom: 12px">
    <el-button link type="primary" @click="router.back()">← 返回社团广场</el-button>
  </div>

  <div v-loading="loading">
    <template v-if="club">
      <div class="page-head">
        <div>
          <h2 class="page-title">
            {{ club.name }}
            <el-tag size="small" type="info" effect="plain" style="margin-left: 6px">
              {{ club.category }}
            </el-tag>
            <el-tag
              :type="statusOf(CLUB_MY_STATUS, club.myStatus).type"
              size="small"
              style="margin-left: 6px"
            >
              {{ statusOf(CLUB_MY_STATUS, club.myStatus).text }}
            </el-tag>
          </h2>
          <p class="page-desc">{{ club.description }}</p>
        </div>
        <el-button
          v-if="isStudent"
          type="primary"
          size="large"
          :disabled="!canApply"
          @click="openApply"
        >
          {{ actionText() }}
        </el-button>
      </div>

      <el-row :gutter="16">
        <!-- 左侧：社团信息 -->
        <el-col :xs="24" :md="8" style="margin-bottom: 16px">
          <div class="panel">
            <h3 style="margin: 0 0 14px; font-size: 16px">社团信息</h3>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="管理员">{{ club.adminName }}</el-descriptions-item>
              <el-descriptions-item label="分类">{{ club.category }}</el-descriptions-item>
              <el-descriptions-item label="成员数">{{ club.memberCount }} 人</el-descriptions-item>
              <el-descriptions-item label="创建时间">
                {{ String(club.createdAt || '').slice(0, 10) }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>

        <!-- 右侧：公告 -->
        <el-col :xs="24" :md="16" style="margin-bottom: 16px">
          <div class="panel" v-loading="postLoading">
            <div class="page-head" style="margin-bottom: 12px">
              <h3 style="margin: 0; font-size: 16px">社团公告（{{ postTotal }}）</h3>
            </div>

            <el-timeline v-if="posts.length">
              <el-timeline-item
                v-for="post in posts"
                :key="post.id"
                :timestamp="formatDateTime(post.createdAt)"
                placement="top"
                color="#2f6fed"
              >
                <el-card shadow="never" style="border-radius: 10px">
                  <h4 style="margin: 0 0 8px; font-size: 15px">{{ post.title }}</h4>
                  <p style="margin: 0; color: #5c6b7a; line-height: 1.8; white-space: pre-wrap">
                    {{ post.content }}
                  </p>
                  <div style="margin-top: 10px; color: #9aa5b1; font-size: 12px">
                    发布人：{{ post.authorName }}
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <el-empty v-else-if="!postLoading" description="这个社团还没有发布公告" />

            <div v-if="postTotal > postSize" style="display: flex; justify-content: flex-end; margin-top: 6px">
              <el-pagination
                v-model:current-page="postPage"
                :page-size="postSize"
                :total="postTotal"
                layout="prev, pager, next"
                background
                small
                @current-change="loadPosts"
              />
            </div>
          </div>
        </el-col>
      </el-row>
    </template>

    <el-empty v-else-if="!loading" description="社团不存在或已停用" />
  </div>

  <el-dialog v-model="applyVisible" title="申请加入社团" width="460px">
    <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-position="top">
      <el-form-item label="社团">
        <el-input :model-value="club?.name" disabled />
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
</template>
