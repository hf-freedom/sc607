<template>
  <div class="my-tasks">
    <h2 style="margin-bottom: 20px">我的任务</h2>
    <el-table :data="userTasks" style="width: 100%">
      <el-table-column prop="taskId" label="任务ID" width="150" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="claimTime" label="领取时间" width="180" />
      <el-table-column prop="expireTime" label="过期时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 'PENDING'"
            type="primary"
            size="small"
            @click="completeTask(row.id)"
          >
            完成任务
          </el-button>
          <el-button
            v-if="row.status === 'APPROVED'"
            type="danger"
            size="small"
            @click="showViolationDialog(row.id)"
          >
            标记违规
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="userTasks.length === 0" description="暂无任务记录" />

    <el-dialog v-model="violationDialogVisible" title="标记违规">
      <el-input
        v-model="violationReason"
        type="textarea"
        placeholder="请输入违规原因"
        rows="3"
      />
      <template #footer>
        <el-button @click="violationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="markViolation">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const userTasks = ref([])
const violationDialogVisible = ref(false)
const violationReason = ref('')
const currentTaskId = ref('')

const loadUserTasks = async () => {
  try {
    const userId = localStorage.getItem('userId') || 'user001'
    userTasks.value = await request.get(`/user-tasks/user/${userId}`)
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const completeTask = async (id) => {
  try {
    await request.put(`/user-tasks/${id}/complete`)
    ElMessage.success('任务完成，等待审核')
    loadUserTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const showViolationDialog = (id) => {
  currentTaskId.value = id
  violationDialogVisible.value = true
}

const markViolation = async () => {
  try {
    await request.put(`/user-tasks/${currentTaskId.value}/violation`, { reason: violationReason.value })
    ElMessage.success('已标记违规')
    violationDialogVisible.value = false
    loadUserTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'info',
    COMPLETED: 'warning',
    SETTLING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    EXPIRED: 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    PENDING: '进行中',
    COMPLETED: '已完成',
    SETTLING: '待结算',
    APPROVED: '已通过',
    REJECTED: '已拒绝',
    EXPIRED: '已过期'
  }
  return map[status] || status
}

onMounted(() => {
  loadUserTasks()
})
</script>
