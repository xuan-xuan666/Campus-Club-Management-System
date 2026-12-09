<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createClub, superClubs, updateClub, updateClubStatus } from '../api/super'
import { formatDateTime } from '../utils/dict'

const CATEGORIES = ['体育', '文艺', '学术', '公益']

const keyword = ref('')
const loading = ref(false)
const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const createVisible = ref(false)
const createFormRef = ref(null)
const creating = ref(false)
const createForm = reactive({
  name: '',
  category: '文艺',
  description: '',
  adminUsername: '',
  adminRealName: '',
  adminPassword: '123456'
})
const createRules = {
  name: [{ required: true, message: '请输入社团名称', trigger: 'blur' }],
  adminUsername: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  adminRealName: [{ required: true, message: '请输入管理员姓名', trigger: 'blur' }],
  adminPassword: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6~32 位', trigger: 'blur' }
  ]
}

const editVisible = ref(false)
const editFormRef = ref(null)
const editing = ref(false)
const editForm = reactive({ id: null, name: '', category: '', description: '' })
const editRules = {
  name: [{ required: true, message: '请输入社团名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await superClubs({
      keyword: keyword.value.trim() || undefined,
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

function handleSearch() {
  page.value = 1
  load()
}

function openCreate() {
  Object.assign(createForm, {
    name: '',
    category: '文艺',
    description: '',
    adminUsername: '',
    adminRealName: '',
    adminPassword: '123456'
  })
  createVisible.value = true
}

async function submitCreate() {
  if (!createFormRef.value) return
  try {
    await createFormRef.value.validate()
  } catch {
    return
  }

  creating.value = true
  try {
    await createClub({ ...createForm })
    ElMessage.success('社团创建成功，管理员账号现在就可以登录')
    createVisible.value = false
    page.value = 1
    await load()
  } catch {
    // 拦截器已提示（名称重复 / 账号重复等）
  } finally {
    creating.value = false
  }
}

function openEdit(row) {
  Object.assign(editForm, {
    id: row.id,
    name: row.name,
    category: row.category || '',
    description: row.description || ''
  })
  editVisible.value = true
}

async function submitEdit() {
  if (!editFormRef.value) return
  try {
    await editFormRef.value.validate()
  } catch {
    return
  }

  editing.value = true
  try {
    await updateClub(editForm.id, {
      name: editForm.name,
      category: editForm.category || undefined,
      description: editForm.description || undefined
    })
    ElMessage.success('已保存')
    editVisible.value = false
    await load()
  } catch {
    // 拦截器已提示
  } finally {
    editing.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  const action = next === 1 ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(
      next === 0
        ? `停用后「${row.name}」不会出现在社团广场，确定吗？`
        : `确定要重新启用「${row.name}」吗？`,
      `${action}社团`,
      { type: 'warning', confirmButtonText: action, cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await updateClubStatus(row.id, next)
    ElMessage.success(`已${action}「${row.name}」`)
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
      <h2 class="page-title">社团管理</h2>
      <p class="page-desc">创建社团、指定管理员、启用或停用（停用的社团不会出现在社团广场）</p>
    </div>
    <div style="display: flex; gap: 10px">
      <el-input
        v-model="keyword"
        placeholder="搜索社团 / 分类 / 管理员"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-button type="primary" @click="openCreate">+ 新建社团</el-button>
    </div>
  </div>

  <div class="panel">
    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column prop="name" label="社团名称" min-width="140">
        <template #default="{ row }">
          <span style="font-weight: 600">{{ row.name }}</span>
        </template>
      </el-table-column>

      <el-table-column label="分类" width="100">
        <template #default="{ row }">
          <el-tag size="small" type="info" effect="plain">{{ row.category || '-' }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="adminName" label="管理员" width="120" />

      <el-table-column label="成员" width="90">
        <template #default="{ row }">{{ row.memberCount }} 人</template>
      </el-table-column>

      <el-table-column label="待审批" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.pendingCount" type="danger" size="small">{{ row.pendingCount }}</el-tag>
          <span v-else style="color: #b6bfcc">0</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="创建时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>

      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button
            link
            :type="row.status === 1 ? 'danger' : 'success'"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '停用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="还没有社团，点右上角新建一个" />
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

  <!-- 新建社团 -->
  <el-dialog v-model="createVisible" title="新建社团" width="520px">
    <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
      <el-form-item label="社团名称" prop="name">
        <el-input v-model="createForm.name" placeholder="例如：书法社" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="createForm.category" allow-create filterable placeholder="选择或输入" style="width: 100%">
          <el-option v-for="c in CATEGORIES" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item label="社团简介">
        <el-input v-model="createForm.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
      </el-form-item>

      <el-divider content-position="left">社团管理员</el-divider>

      <el-form-item label="登录账号" prop="adminUsername">
        <el-input v-model="createForm.adminUsername" placeholder="例如：admin08" />
      </el-form-item>
      <el-form-item label="姓名" prop="adminRealName">
        <el-input v-model="createForm.adminRealName" placeholder="例如：钱老师" />
      </el-form-item>
      <el-form-item label="初始密码" prop="adminPassword">
        <el-input v-model="createForm.adminPassword" placeholder="6~32 位" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createVisible = false">取消</el-button>
      <el-button type="primary" :loading="creating" @click="submitCreate">创建</el-button>
    </template>
  </el-dialog>

  <!-- 编辑社团 -->
  <el-dialog v-model="editVisible" title="编辑社团" width="480px">
    <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="90px">
      <el-form-item label="社团名称" prop="name">
        <el-input v-model="editForm.name" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="editForm.category" allow-create filterable clearable placeholder="选择或输入" style="width: 100%">
          <el-option v-for="c in CATEGORIES" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item label="简介">
        <el-input v-model="editForm.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editVisible = false">取消</el-button>
      <el-button type="primary" :loading="editing" @click="submitEdit">保存</el-button>
    </template>
  </el-dialog>
</template>
