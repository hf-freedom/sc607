<template>
  <div class="task-manage">
    <h2 style="margin-bottom: 20px">任务管理</h2>
    
    <el-tabs v-model="activeTab" style="margin-bottom: 20px">
      <el-tab-pane label="任务列表" name="list" />
      <el-tab-pane label="过期扫描" name="expireScan" />
    </el-tabs>

    <!-- 任务列表 -->
    <div v-if="activeTab === 'list'">
      <el-button type="primary" @click="showCreateDialog" style="margin-bottom: 15px">
        新建任务
      </el-button>
      <el-table :data="tasks" style="width: 100%">
        <el-table-column prop="name" label="任务名称" width="150" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="pointsReward" label="积分奖励" width="100" />
        <el-table-column prop="maxDailyCount" label="每日限制" width="100" />
        <el-table-column prop="maxTotalCount" label="总限制" width="100" />
        <el-table-column prop="expireTime" label="有效期" width="180">
          <template #default="{ row }">
            <el-tag v-if="row.expireTime" type="info">{{ formatDateTime(row.expireTime) }}</el-tag>
            <el-tag v-else type="success">永久有效</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : row.status === 'EXPIRED' ? 'danger' : 'info'">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="editTask(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteTask(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 过期扫描 -->
    <div v-if="activeTab === 'expireScan'">
      <el-button type="warning" @click="runExpireScan" style="margin-bottom: 15px">
        执行过期扫描
      </el-button>
      
      <el-card style="margin-bottom: 20px">
        <h3 style="margin-bottom: 15px">扫描统计</h3>
        <el-row :gutter="20">
          <el-col :span="8">
            <p style="font-size: 16px; color: #666">总任务数</p>
            <p style="font-size: 28px; font-weight: bold; color: #409EFF">{{ scanStats.totalTasks || 0 }}</p>
          </el-col>
          <el-col :span="8">
            <p style="font-size: 16px; color: #666">已过期任务数</p>
            <p style="font-size: 28px; font-weight: bold; color: #f56c6c">{{ scanStats.expiredTasks || 0 }}</p>
          </el-col>
          <el-col :span="8">
            <p style="font-size: 16px; color: #666">有效任务数</p>
            <p style="font-size: 28px; font-weight: bold; color: #67C23A">{{ scanStats.activeTasks || 0 }}</p>
          </el-col>
        </el-row>
      </el-card>

      <h3 style="margin-bottom: 15px">过期任务列表</h3>
      <el-table :data="expiredTasks" style="width: 100%">
        <el-table-column prop="name" label="任务名称" width="150" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="expireTime" label="过期时间" width="180">
          <template #default="{ row }">
            <span style="color: #f56c6c">{{ formatDateTime(row.expireTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
      <el-empty v-if="expiredTasks.length === 0" description="暂无过期任务" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑任务' : '新建任务'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="任务名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="积分奖励">
          <el-input-number v-model="form.pointsReward" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="每日限制">
          <el-input-number v-model="form.maxDailyCount" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总限制">
          <el-input-number v-model="form.maxTotalCount" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期设置">
          <el-radio-group v-model="expireType">
            <el-radio :label="0">永久有效</el-radio>
            <el-radio :label="1">设置有效期</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="expireType === 1" label="过期时间">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            placeholder="选择过期时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTask">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api'

const activeTab = ref('list')
const tasks = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref('')
const expireType = ref(0)
const scanStats = ref({})

const form = reactive({
  name: '',
  description: '',
  pointsReward: 10,
  maxDailyCount: 1,
  maxTotalCount: 10,
  expireTime: null
})

const expiredTasks = computed(() => {
  return tasks.value.filter(t => t.status === 'EXPIRED')
})

const loadTasks = async () => {
  try {
    tasks.value = await request.get('/tasks')
    updateScanStats()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const updateScanStats = () => {
  const total = tasks.value.length
  const expired = tasks.value.filter(t => t.status === 'EXPIRED').length
  const active = total - expired
  scanStats.value = { totalTasks: total, expiredTasks: expired, activeTasks: active }
}

const showCreateDialog = () => {
  isEdit.value = false
  expireType.value = 0
  Object.assign(form, {
    name: '',
    description: '',
    pointsReward: 10,
    maxDailyCount: 1,
    maxTotalCount: 10,
    expireTime: null
  })
  dialogVisible.value = true
}

const editTask = (task) => {
  isEdit.value = true
  currentId.value = task.id
  expireType.value = task.expireTime ? 1 : 0
  Object.assign(form, {
    name: task.name,
    description: task.description,
    pointsReward: task.pointsReward,
    maxDailyCount: task.maxDailyCount,
    maxTotalCount: task.maxTotalCount,
    expireTime: task.expireTime || null
  })
  dialogVisible.value = true
}

const saveTask = async () => {
  try {
    const submitForm = { ...form }
    if (expireType.value === 0) {
      submitForm.expireTime = null
    }
    
    if (isEdit.value) {
      await request.put(`/tasks/${currentId.value}`, submitForm)
      ElMessage.success('更新成功')
    } else {
      await request.post('/tasks', submitForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const deleteTask = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个任务吗？', '提示')
    await request.delete(`/tasks/${id}`)
    ElMessage.success('删除成功')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message)
    }
  }
}

const runExpireScan = async () => {
  try {
    ElMessage.success('扫描完成，数据已更新')
    await loadTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr
}

const getStatusText = (status) => {
  const map = {
    DRAFT: '草稿',
    ACTIVE: '进行中',
    EXPIRED: '已过期',
    DISABLED: '已禁用'
  }
  return map[status] || status
}

watch(activeTab, () => {
  updateScanStats()
})

onMounted(() => {
  loadTasks()
})
</script>
