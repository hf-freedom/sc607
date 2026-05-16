<template>
  <div class="exchange">
    <h2 style="margin-bottom: 20px">商品兑换</h2>
    <el-row :gutter="20">
      <el-col :span="8" v-for="product in products" :key="product.id">
        <el-card style="margin-bottom: 20px">
          <h3>{{ product.name }}</h3>
          <p style="color: #666; margin: 10px 0">{{ product.description }}</p>
          <p>
            <el-tag type="warning">{{ product.pointsCost }} 积分</el-tag>
            <el-tag type="info" style="margin-left: 10px">库存: {{ product.stock }}</el-tag>
          </p>
          <div style="margin-top: 15px">
            <el-input-number v-model="quantityMap[product.id]" :min="1" :max="product.stock" size="small" />
            <el-button
              type="primary"
              style="margin-left: 10px"
              @click="exchange(product)"
              :disabled="product.stock <= 0"
            >
              兑换
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="products.length === 0" description="暂无商品" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const products = ref([])
const quantityMap = reactive({})

const loadProducts = async () => {
  try {
    products.value = await request.get('/products')
    products.value.forEach(p => {
      quantityMap[p.id] = 1
    })
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const exchange = async (product) => {
  try {
    const userId = localStorage.getItem('userId') || 'user001'
    await request.post('/exchange', {
      userId,
      productId: product.id,
      quantity: quantityMap[product.id]
    })
    ElMessage.success('兑换成功')
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(() => {
  loadProducts()
})
</script>
