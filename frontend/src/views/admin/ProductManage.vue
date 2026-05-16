<template>
  <div class="product-manage">
    <h2 style="margin-bottom: 20px">商品管理</h2>
    <el-button type="primary" @click="showCreateDialog" style="margin-bottom: 15px">
      新建商品
    </el-button>
    <el-table :data="products" style="width: 100%">
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="pointsCost" label="所需积分" width="120" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="lockedStock" label="锁定库存" width="100" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="editProduct(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteProduct(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新建商品'">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="所需积分">
          <el-input-number v-model="form.pointsCost" :min="1" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api'

const products = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref('')
const form = reactive({
  name: '',
  description: '',
  pointsCost: 100,
  stock: 10
})

const loadProducts = async () => {
  try {
    products.value = await request.get('/products')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const showCreateDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    name: '',
    description: '',
    pointsCost: 100,
    stock: 10
  })
  dialogVisible.value = true
}

const editProduct = (product) => {
  isEdit.value = true
  currentId.value = product.id
  Object.assign(form, {
    name: product.name,
    description: product.description,
    pointsCost: product.pointsCost,
    stock: product.stock
  })
  dialogVisible.value = true
}

const saveProduct = async () => {
  try {
    if (isEdit.value) {
      await request.put(`/products/${currentId.value}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/products', form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const deleteProduct = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示')
    await request.delete(`/products/${id}`)
    ElMessage.success('删除成功')
    loadProducts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message)
    }
  }
}

onMounted(() => {
  loadProducts()
})
</script>
