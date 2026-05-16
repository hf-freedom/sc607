<template>
  <div class="task-center">
    <h2 style="margin-bottom: 20px">任务中心</h2>
    <el-card v-for="task in tasks" :key="task.id" style="margin-bottom: 15px">
      <div style="display: flex; justify-content: space-between; align-items: center">
        <div>
          <h3>{{ task.name }}</h3>
          <p style="color: #666; margin: 5px 0">{{ task.description }}</p>
          <p>
            <el-tag type="success">奖励: {{ task.pointsReward }} 积分</el-tag>
            <el-tag type="info" style="margin-left: 10px">每日限{{ task.maxDailyCount || 1 }}次</el-tag>
            <el-tag v-if="getTaskStatus(task.id) === 'claimed'" type="warning" style="margin-left: 10px">
              今日已领取: {{ getTodayClaimCount(task.id) }}/{{ task.maxDailyCount || 1 }}
            </el-tag>
            <el-tag v-if="getTaskStatus(task.id) === 'locked'" type="danger" style="margin-left: 10px">
              今日已达上限
            </el-tag>
          </p>
          <p v-if="getLatestUserTask(task.id)" style="margin-top: 8px">
            <span style="color: #666; font-size: 13px">
              最近领取: {{ formatDateTime(getLatestUserTask(task.id).claimTime) }}
              状态: <el-tag :type="getStatusType(getLatestUserTask(task.id).status)" size="small">
                {{ getStatusText(getLatestUserTask(task.id).status) }}
              </el-tag>
            </span>
          </p>
        </div>
        <div>
          <el-button
            v-if="getTaskStatus(task.id) === 'available'"
            type="primary"
            @click="claimTask(task.id)"
          >
            领取任务
          </el-button>
          <el-button
            v-else-if="getTaskStatus(task.id) === 'claimed'"
            type="success"
            @click="completeTask(task.id)"
          >
            完成任务
          </el-button>
          <el-button
            v-else-if="getTaskStatus(task.id) === 'completed'"
            disabled
          >
            待审核
          </el-button>
          <el-button
            v-else-if="getTaskStatus(task.id) === 'locked'"
            type="info"
            disabled
          >
            今日已达上限
          </el-button>
        </div>
      </div>
    </el-card>
    <el-empty v-if="tasks.length === 0" description="暂无任务" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const tasks = ref([])
const userTasks = ref([])
const userId = ref(localStorage.getItem('userId') || 'user001')

const loadTasks = async () => {
  try {
    tasks.value = await request.get('/tasks/active')
    loadUserTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadUserTasks = async () => {
  try {
    userTasks.value = await request.get(`/user-tasks/user/${userId.value}`)
  } catch (error) {
    console.error('加载用户任务失败:', error)
  }
}

const getTodayClaimCount = (taskId) => {
  const today = new Date().toDateString()
  return userTasks.value.filter(ut => 
    ut.taskId === taskId && 
    new Date(ut.claimTime).toDateString() === today
  ).length
}

const getLatestUserTask = (taskId) => {
  const taskUserTasks = userTasks.value.filter(ut => ut.taskId === taskId)
  if (taskUserTasks.length === 0) return null
  return taskUserTasks.sort((a, b) => new Date(b.claimTime) - new Date(a.claimTime))[0]
}

const getTaskStatus = (taskId) => {
  const task = tasks.value.find(t => t.id === taskId)
  if (!task) return 'available'

  const todayCount = getTodayClaimCount(taskId)
  const maxDaily = task.maxDailyCount || 1

  if (todayCount >= maxDaily) {
    return 'locked'
  }

  const latestTask = getLatestUserTask(taskId)
  if (!latestTask) {
    return 'available'
  }

  if (latestTask.status === 'PENDING') {
    return 'claimed'
  }
  if (latestTask.status === 'COMPLETED' || latestTask.status === 'SETTLING') {
    return 'completed'
  }
  if (latestTask.status === 'APPROVED' || latestTask.status === 'REJECTED' || latestTask.status === 'EXPIRED') {
    return 'available'
  }

  return 'available'
}

const claimTask = async (taskId) => {
  try {
    await request.post('/user-tasks/claim', { userId: userId.value, taskId })
    ElMessage.success('任务领取成功')
    loadUserTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const completeTask = async (taskId) => {
  try {
    const latestTask = getLatestUserTask(taskId)
    if (!latestTask) {
      ElMessage.error('请先领取任务')
      return
    }
    await request.put(`/user-tasks/${latestTask.id}/complete`)
    ElMessage.success('任务已完成，等待审核')
    loadUserTasks()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    COMPLETED: 'info',
    SETTLING: 'info',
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
  loadTasks()
})
</script>
