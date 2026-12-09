<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminClub, adminMembers, removeMember, transferAdmin } from '../api/admin'
import { adminPosts, createPost, deletePost } from '../api/post'
import { useUserStore } from '../stores/user'
import { formatDateTime } from '../utils/dict'

const router = useRouter()
const store = useUserStore()

const loading = ref(false)
const club = ref(null)

const members = ref([])
const memberPage = ref(1)
const memberSize = ref(10)
const memberTotal = ref(0)

const posts = ref([])
const postPage = ref(1)
const postSize = ref(10)
const postTotal = ref(0)
const postLoading = ref(false)

const publishVisible = ref(false)
const publishFormRef = ref(null)
const publishing = ref(false)
const publishForm = reactive({ title: '', content: '' })
const publishRules = {
  title: [
    { required: true, message: '请填写公告标题', trigger: 'blur' },
    { max: 100, message: '标题不能超过 100 字', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请填写公告内容', trigger: 'blur' },
    { max: 1000, message: '内容不能超过 1000 字', trigger: 'blur' }
  ]
}

async function loadClubAndMembers() {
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

async function loadPosts() {
  postLoading.value = true
  try {
    const data = await adminPosts({ page: postPage.value, size: postSize.value })
    posts.value = data.list || []
    postTotal.value = data.total || 0
  } catch {
    posts.value = []
    postTotal.value = 0
  } finally {
    postLoading.value = false
  }
}

function load() {
  return Promise.all([loadClubAndMembers(), loadPosts()])
}

function openPublish() {
  publishForm.title = ''
  publishForm.content = ''
  publishVisible.value = true
}

async function submitPublish() {
  if (!publishFormRef.value) return
  try {
    await publishFormRef.value.validate()
  } catch {
    return
  }

  publishing.value = true
  try {
    await createPost({ title: publishForm.title.trim(), content: publishForm.content.trim() })
    ElMessage.success('公告已发布，社团广场里马上能看到')
    publishVisible.value = false
    postPage.value = 1
    await loadPosts()
  } catch {
    // 拦截器已提示
  } finally {
    publishing.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '删除公告', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  try {
    await deletePost(row.id)
    ElMessage.success('已删除')
    if (posts.value.length === 1 && postPage.value > 1) {
      postPage.value -= 1
    }
    await loadPosts()
  } catch {
    // 拦截器已提示
  }
}

onMounted(load)

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm(
      `确定把「${row.realName}」移出社团吗？移出后对方可以重新申请加入。`,
      '移除成员',
      { type: 'warning', confirmButtonText: '移除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await removeMember(row.userId)
    ElMessage.success(`已移除「${row.realName}」`)
    if (members.value.length === 1 && memberPage.value > 1) {
      memberPage.value -= 1
    }
    await load()
  } catch {
    // 拦截器已提示
  }
}

async function handleTransfer(row) {
  try {
    await ElMessageBox.confirm(
      `确定把管理员转让给「${row.realName}」吗？转让后你会变成普通成员，需要重新登录。`,
      '转让管理员',
      { type: 'warning', confirmButtonText: '确认转让', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await transferAdmin(row.userId)
    ElMessage.success('管理员已转让，请重新登录')
    // 角色变了，当前 token 里的 role 已过期，直接退出登录
    store.logout()
    router.replace({ name: 'login' })
  } catch {
    // 拦截器已提示
  }
}
</script>

<template>
  <div class="page-head">
    <div>
      <h2 class="page-title">我的社团</h2>
      <p class="page-desc">社团基本信息、公告与成员名单</p>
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

    <!-- 公告管理 -->
    <div class="panel" style="margin-bottom: 16px" v-loading="postLoading">
      <div class="page-head" style="margin-bottom: 6px">
        <div>
          <h3 style="margin: 0; font-size: 16px">公告管理（{{ postTotal }}）</h3>
          <p class="page-desc">公告会展示在社团广场的社团详情页，所有登录用户可见</p>
        </div>
        <el-button type="primary" @click="openPublish">+ 发布公告</el-button>
      </div>

      <el-table :data="posts" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没发过公告，点右上角发布一条" />
        </template>
      </el-table>

      <div v-if="postTotal > postSize" style="display: flex; justify-content: flex-end; margin-top: 14px">
        <el-pagination
          v-model:current-page="postPage"
          :page-size="postSize"
          :total="postTotal"
          layout="total, prev, pager, next"
          background
          @current-change="loadPosts"
        />
      </div>
    </div>

    <!-- 成员名单 -->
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
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.role !== 'ADMIN'">
              <el-button link type="primary" @click="handleTransfer(row)">设为管理员</el-button>
              <el-button link type="danger" @click="handleRemove(row)">移除</el-button>
            </template>
            <span v-else style="color: #b6bfcc">当前管理员</span>
          </template>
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
          @current-change="loadClubAndMembers"
        />
      </div>
    </div>
  </div>

  <!-- 发布公告 -->
  <el-dialog v-model="publishVisible" title="发布公告" width="520px">
    <el-form ref="publishFormRef" :model="publishForm" :rules="publishRules" label-position="top">
      <el-form-item label="标题" prop="title">
        <el-input v-model="publishForm.title" placeholder="例如：本周训练时间调整" maxlength="100" show-word-limit />
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <el-input
          v-model="publishForm.content"
          type="textarea"
          :rows="6"
          maxlength="1000"
          show-word-limit
          placeholder="写清楚时间、地点和注意事项"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="publishVisible = false">取消</el-button>
      <el-button type="primary" :loading="publishing" @click="submitPublish">发布</el-button>
    </template>
  </el-dialog>
</template>
