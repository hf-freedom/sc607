<template>
  <div class="settlement-manage">
    <h2 style="margin-bottom: 20px">结算审核</h2>
    
    <el-tabs v-model="activeTab" style="margin-bottom: 20px">
      <el-tab-pane label="结算审核" name="settlements" />
      <el-tab-pane label="扣回流水" name="deductRecords" />
    </el-tabs>

    <el-table v-if="activeTab === 'settlements'" :data="settlements" style="width: 100%">
      <el-table-column prop="userId" label="用户ID" width="150" />
      <el-table-column prop="taskId" label="任务ID" width="150" />
      <el-table-column prop="userTaskId" label="用户任务ID" width="180" />
      <el-table-column prop="points" label="积分" width="100" />
      <el-table-column prop="isApproved" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isApproved === true ? 'success' : row.isApproved === false ? 'danger' : 'warning'">
            {{ row.isApproved === true ? '已通过' : row.isApproved === false ? '已拒绝' : '待审核' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="180" />
      <el-table-column prop="approveRemark" label="审核备注" />
      <el-table-column label="操作" width="250">
        <template #default="{ row }">
          <el-button
            v-if="row.isApproved === null"
            type="success"
            size="small"
            @click="approve(row.id)"
          >
            通过
          </el-button>
          <el-button
            v-if="row.isApproved === null"
            type="danger"
            size="small"
            @click="showRejectDialog(row.id)"
          >
            拒绝
          </el-button>
          <el-button
            v-if="row.isApproved === true"
            type="warning"
            size="small"
            @click="showViolationDialog(row.userTaskId)"
          >
            标记违规
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-table v-if="activeTab === 'deductRecords'" :data="deductRecords" style="width: 100%">
      <el-table-column prop="userId" label="用户ID" width="150" />
      <el-table-column prop="relatedId" label="关联任务ID" width="180" />
      <el-table-column prop="points" label="扣回积分" width="100">
        <template #default="{ row }">
          <span style="color: #f56c6c">-{{ row.points }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag type="danger">{{ getTypeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" />
      <el-table-column prop="createTime" label="时间" width="180" />
    </el-table>

    <el-dialog v-model="rejectDialogVisible" title="拒绝结算">
      <el-input
        v-model="rejectRemark"
        type="textarea"
        placeholder="请输入拒绝原因"
        rows="3"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="violationDialogVisible" title="标记违规并扣回积分">
      <el-alert
        title="违规操作将自动扣回已发放的积分并记录流水"
        type="warning"
        :closable="false"
        style="margin-bottom: 15px"
      />
      <el-input
        v-model="violationReason"
        type="textarea"
        placeholder="请输入违规原因"
        rows="3"
      />
      <template #footer>
        <el-button @click="violationDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmViolation">确认扣回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../api'

const settlements = ref([])
const deductRecords = ref([])
const activeTab = ref('settlements')
const rejectDialogVisible = ref(false)
const violationDialogVisible = ref(false)
const rejectRemark = ref('')
const violationReason = ref('')
const currentId = ref('')
const currentUserTaskId = ref('')

const loadSettlements = async () => {
  try {
    settlements.value = await request.get('/points/settlements')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadDeductRecords = async () => {
  try {
    const allRecords = await request.get('/points/records')
    deductRecords.value = allRecords.filter(r => r.type === 'DEDUCT')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const approve = async (id) => {
  try {
    await request.put(`/points/settlements/${id}/approve`)
    ElMessage.success('审核通过')
    loadSettlements()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const showRejectDialog = (id) => {
  currentId.value = id
  rejectRemark.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  try {
    await request.put(`/points/settlements/${currentId.value}/reject`, { remark: rejectRemark.value })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    loadSettlements()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const showViolationDialog = (userTaskId) => {
  currentUserTaskId.value = userTaskId
  violationReason.value = ''
  violationDialogVisible.value = true
}

const confirmViolation = async () => {
  try {
    await request.put(`/user-tasks/${currentUserTaskId.value}/violation`, { reason: violationReason.value })
    ElMessage.success('已标记违规，积分已扣回')
    violationDialogVisible.value = false
    loadSettlements()
    loadDeductRecords()
  } catch (error) {
    ElMessage.error(error.message)
  }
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

watch(activeTab, (newTab) => {
  if (newTab === 'deductRecords') {
    loadDeductRecords()
  }
})

onMounted(() => {
  loadSettlements()
})
</script>
