<template>
  <div class="statistics">
    <h2 style="margin-bottom: 20px">数据统计</h2>
    
    <el-tabs v-model="activeTab" style="margin-bottom: 20px">
      <el-tab-pane label="任务转化统计" name="conversion" />
      <el-tab-pane label="积分统计总览" name="pointsOverview" />
      <el-tab-pane label="积分日报" name="dailyReport" />
      <el-tab-pane label="异常记录" name="abnormal" />
    </el-tabs>

    <!-- 任务转化统计 -->
    <div v-if="activeTab === 'conversion'">
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="8">
          <el-card>
            <p style="font-size: 16px; color: #666">总领取任务数</p>
            <p style="font-size: 32px; font-weight: bold; color: #409EFF">{{ conversion.totalClaimed || 0 }}</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <p style="font-size: 16px; color: #666">总完成任务数</p>
            <p style="font-size: 32px; font-weight: bold; color: #67C23A">{{ conversion.totalCompleted || 0 }}</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <p style="font-size: 16px; color: #666">总通过任务数</p>
            <p style="font-size: 32px; font-weight: bold; color: #E6A23C">{{ conversion.totalApproved || 0 }}</p>
          </el-card>
        </el-col>
      </el-row>

      <el-card style="margin-bottom: 20px">
        <h3 style="margin-bottom: 15px">转化率</h3>
        <p>完成率: <span style="color: #409EFF; font-weight: bold">{{ (conversion.completionRate * 100).toFixed(2) }}%</span></p>
        <p>通过率: <span style="color: #67C23A; font-weight: bold">{{ (conversion.approvalRate * 100).toFixed(2) }}%</span></p>
      </el-card>
    </div>

    <!-- 积分统计总览 -->
    <div v-if="activeTab === 'pointsOverview'">
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card>
            <p style="font-size: 16px; color: #666">积分总收入</p>
            <p style="font-size: 32px; font-weight: bold; color: #67C23A">+{{ pointsOverview.totalIncome || 0 }}</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <p style="font-size: 16px; color: #666">积分总支出</p>
            <p style="font-size: 32px; font-weight: bold; color: #f56c6c">-{{ pointsOverview.totalExpense || 0 }}</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <p style="font-size: 16px; color: #666">积分总扣回</p>
            <p style="font-size: 32px; font-weight: bold; color: #E6A23C">-{{ pointsOverview.totalDeduct || 0 }}</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <p style="font-size: 16px; color: #666">积分总过期</p>
            <p style="font-size: 32px; font-weight: bold; color: #909399">-{{ pointsOverview.totalExpired || 0 }}</p>
          </el-card>
        </el-col>
      </el-row>

      <el-card style="margin-bottom: 20px">
        <h3 style="margin-bottom: 15px">用户积分排行（按收入）</h3>
        <el-table :data="userPointsRanking" style="width: 100%">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="userId" label="用户ID" width="180" />
          <el-table-column prop="incomePoints" label="收入积分" width="120">
            <template #default="{ row }">
              <span style="color: #67C23A">+{{ row.incomePoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="expensePoints" label="支出积分" width="120">
            <template #default="{ row }">
              <span style="color: #f56c6c">-{{ row.expensePoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="expiredPoints" label="过期积分" width="120">
            <template #default="{ row }">
              <span style="color: #909399">-{{ row.expiredPoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="netPoints" label="净积分" width="120">
            <template #default="{ row }">
              <span :style="{ color: row.netPoints >= 0 ? '#67C23A' : '#f56c6c' }">
                {{ row.netPoints >= 0 ? '+' : '' }}{{ row.netPoints }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 积分日报 -->
    <div v-if="activeTab === 'dailyReport'">
      <el-card style="margin-bottom: 20px">
        <h3 style="margin-bottom: 15px">积分日报统计</h3>
        <el-table :data="dailyStatistics" style="width: 100%">
          <el-table-column prop="date" label="日期" width="150" />
          <el-table-column prop="userId" label="用户ID" width="180" />
          <el-table-column prop="incomePoints" label="收入积分" width="120">
            <template #default="{ row }">
              <span style="color: #67C23A">+{{ row.incomePoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="expensePoints" label="支出积分" width="120">
            <template #default="{ row }">
              <span style="color: #f56c6c">-{{ row.expensePoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="expiredPoints" label="过期积分" width="120">
            <template #default="{ row }">
              <span style="color: #909399">-{{ row.expiredPoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="dailyNet" label="当日净积分" width="120">
            <template #default="{ row }">
              <span :style="{ color: row.dailyNet >= 0 ? '#67C23A' : '#f56c6c' }">
                {{ row.dailyNet >= 0 ? '+' : '' }}{{ row.dailyNet }}
              </span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="dailyStatistics.length === 0" description="暂无日报数据" />
      </el-card>

      <el-card>
        <h3 style="margin-bottom: 15px">每日汇总</h3>
        <el-table :data="dailySummary" style="width: 100%">
          <el-table-column prop="date" label="日期" width="150" />
          <el-table-column prop="userCount" label="活跃用户数" width="120" />
          <el-table-column prop="totalIncome" label="总收入" width="120">
            <template #default="{ row }">
              <span style="color: #67C23A">+{{ row.totalIncome }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalExpense" label="总支出" width="120">
            <template #default="{ row }">
              <span style="color: #f56c6c">-{{ row.totalExpense }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalExpired" label="总过期" width="120">
            <template #default="{ row }">
              <span style="color: #909399">-{{ row.totalExpired }}</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="dailySummary.length === 0" description="暂无汇总数据" />
      </el-card>
    </div>

    <!-- 异常记录 -->
    <div v-if="activeTab === 'abnormal'">
      <h3 style="margin-bottom: 15px">异常积分记录（扣回）</h3>
      <el-table :data="abnormalRecords" style="width: 100%">
        <el-table-column prop="userId" label="用户ID" width="150" />
        <el-table-column prop="relatedId" label="关联任务ID" width="180" />
        <el-table-column prop="points" label="扣回积分" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c">-{{ row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column prop="createTime" label="时间" width="180" />
      </el-table>
      <el-empty v-if="abnormalRecords.length === 0" description="暂无异常记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../api'

const activeTab = ref('conversion')
const conversion = ref({})
const abnormalRecords = ref([])
const pointsOverview = ref({})
const userPointsRanking = ref([])
const dailyStatistics = ref([])
const dailySummary = ref([])

const loadConversion = async () => {
  try {
    conversion.value = await request.get('/statistics/conversion')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadAbnormal = async () => {
  try {
    abnormalRecords.value = await request.get('/statistics/abnormal')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadPointsOverview = async () => {
  try {
    const allRecords = await request.get('/points/records')
    const totalIncome = allRecords.filter(r => r.type === 'INCOME').reduce((sum, r) => sum + r.points, 0)
    const totalExpense = allRecords.filter(r => r.type === 'EXPENSE').reduce((sum, r) => sum + r.points, 0)
    const totalDeduct = allRecords.filter(r => r.type === 'DEDUCT').reduce((sum, r) => sum + r.points, 0)
    const totalExpired = allRecords.filter(r => r.type === 'EXPIRED').reduce((sum, r) => sum + r.points, 0)
    
    pointsOverview.value = { totalIncome, totalExpense, totalDeduct, totalExpired }

    const userMap = {}
    allRecords.forEach(r => {
      if (!userMap[r.userId]) {
        userMap[r.userId] = { userId: r.userId, incomePoints: 0, expensePoints: 0, expiredPoints: 0 }
      }
      if (r.type === 'INCOME') userMap[r.userId].incomePoints += r.points
      if (r.type === 'EXPENSE') userMap[r.userId].expensePoints += r.points
      if (r.type === 'EXPIRED') userMap[r.userId].expiredPoints += r.points
    })

    userPointsRanking.value = Object.values(userMap).map(u => ({
      ...u,
      netPoints: u.incomePoints - u.expensePoints - u.expiredPoints
    })).sort((a, b) => b.incomePoints - a.incomePoints)
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadDailyStatistics = async () => {
  try {
    const allStats = await request.get('/statistics/daily')
    dailyStatistics.value = allStats.map(s => ({
      ...s,
      dailyNet: s.incomePoints - s.expensePoints - s.expiredPoints
    }))

    const summaryMap = {}
    allStats.forEach(s => {
      if (!summaryMap[s.date]) {
        summaryMap[s.date] = { date: s.date, userCount: 0, totalIncome: 0, totalExpense: 0, totalExpired: 0 }
      }
      summaryMap[s.date].userCount++
      summaryMap[s.date].totalIncome += s.incomePoints
      summaryMap[s.date].totalExpense += s.expensePoints
      summaryMap[s.date].totalExpired += s.expiredPoints
    })

    dailySummary.value = Object.values(summaryMap).sort((a, b) => new Date(b.date) - new Date(a.date))
  } catch (error) {
    ElMessage.error(error.message)
  }
}

watch(activeTab, (newTab) => {
  switch (newTab) {
    case 'conversion':
      loadConversion()
      break
    case 'pointsOverview':
      loadPointsOverview()
      break
    case 'dailyReport':
      loadDailyStatistics()
      break
    case 'abnormal':
      loadAbnormal()
      break
  }
})

onMounted(() => {
  loadConversion()
  loadAbnormal()
  loadPointsOverview()
  loadDailyStatistics()
})
</script>
