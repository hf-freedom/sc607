<template>
  <div class="points-record">
    <h2 style="margin-bottom: 20px">积分记录</h2>
    <el-card style="margin-bottom: 20px">
      <p style="font-size: 18px">
        当前积分余额: <span style="color: #409EFF; font-weight: bold">{{ userBalance }}</span>
      </p>
    </el-card>
    <el-table :data="records" style="width: 100%">
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeColor(row.type)">{{ getTypeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" width="100" />
      <el-table-column prop="balanceBefore" label="变更前" width="100" />
      <el-table-column prop="balanceAfter" label="变更后" width="100" />
      <el-table-column prop="description" label="说明" />
      <el-table-column prop="createTime" label="时间" width="180" />
    </el-table>
    <el-empty v-if="records.length === 0" description="暂无记录" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const records = ref([])
const userBalance = ref(0)

const loadRecords = async () => {
  try {
    const userId = localStorage.getItem('userId') || 'user001'
    const user = await request.get(`/points/users/${userId}`)
    userBalance.value = user ? user.pointsBalance : 0
    records.value = await request.get(`/points/records/user/${userId}`)
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const getTypeColor = (type) => {
  const map = {
    INCOME: 'success',
    EXPENSE: 'danger',
    DEDUCT: 'danger',
    EXPIRED: 'info'
  }
  return map[type] || 'info'
}

const getTypeText = (type) => {
  const map = {
    INCOME: '收入',
    EXPENSE: '支出',
    DEDUCT: '扣回',
    EXPIRED: '过期'
  }
  return map[type] || type
}

onMounted(() => {
  loadRecords()
})
</script>
