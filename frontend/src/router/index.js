import { createRouter, createWebHistory } from 'vue-router'
import TaskCenter from '../views/TaskCenter.vue'
import MyTasks from '../views/MyTasks.vue'
import PointsRecord from '../views/PointsRecord.vue'
import Exchange from '../views/Exchange.vue'
import TaskManage from '../views/admin/TaskManage.vue'
import ProductManage from '../views/admin/ProductManage.vue'
import SettlementManage from '../views/admin/SettlementManage.vue'
import Statistics from '../views/admin/Statistics.vue'

const routes = [
  { path: '/', component: TaskCenter },
  { path: '/my-tasks', component: MyTasks },
  { path: '/points', component: PointsRecord },
  { path: '/exchange', component: Exchange },
  { path: '/admin/tasks', component: TaskManage },
  { path: '/admin/products', component: ProductManage },
  { path: '/admin/settlements', component: SettlementManage },
  { path: '/admin/statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
