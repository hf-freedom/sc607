<template>
  <div id="app">
    <el-container style="height: 100vh">
      <el-header style="background: #409EFF; color: white; display: flex; align-items: center; padding: 0 20px">
        <h1 style="margin: 0; font-size: 20px">积分任务中心</h1>
        <div style="margin-left: auto">
          <el-input
            v-model="userId"
            placeholder="输入用户ID"
            style="width: 150px; margin-right: 10px"
          />
          <el-button type="primary" @click="setUser">确认</el-button>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f5f5">
          <el-menu
            :default-active="activeMenu"
            router
            style="height: 100%"
          >
            <el-menu-item index="/">任务中心</el-menu-item>
            <el-menu-item index="/my-tasks">我的任务</el-menu-item>
            <el-menu-item index="/points">积分记录</el-menu-item>
            <el-menu-item index="/exchange">商品兑换</el-menu-item>
            <el-menu-item index="/admin/tasks">任务管理</el-menu-item>
          <el-menu-item index="/admin/products">商品管理</el-menu-item>
          <el-menu-item index="/admin/settlements">结算审核</el-menu-item>
          <el-menu-item index="/admin/statistics">数据统计</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff; padding: 20px">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const userId = ref(localStorage.getItem('userId') || 'user001')
const activeMenu = ref('/')

onMounted(() => {
  activeMenu.value = router.currentRoute.value.path
})

const setUser = () => {
  localStorage.setItem('userId', userId.value)
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
}
</style>
