<template>
  <div class="admin-view">
    <div class="admin-header">
      <h2>商品管理</h2>
    </div>

    <div class="actions-bar">
      <button class="btn btn-primary" @click="openAddModal">
        添加商品
      </button>
      <select v-model="statusFilter" @change="filterProducts" class="filter-select">
        <option value="">全部状态</option>
        <option value="1">上架</option>
        <option value="0">下架</option>
      </select>
      <button class="btn btn-default" @click="loadProducts">刷新列表</button>
    </div>

    <table class="data-table">
      <thead>
      <tr>
        <th>ID</th>
        <th>商品名称</th>
        <th>团购价</th>
        <th>原价</th>
        <th>库存</th>
        <th>单位</th>
        <th>状态</th>
        <th>创建时间</th>
        <th>操作</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="product in products" :key="product.id">
        <td>{{ product.id }}</td>
        <td>
          <div class="product-cell">
            <img v-if="product.image" :src="product.image" class="product-thumb" />
            <span>{{ product.title }}</span>
          </div>
        </td>
        <td class="price-current">¥{{ product.price }}</td>
        <td class="price-origin">¥{{ product.originPrice }}</td>
        <td>{{ product.stock }} {{ product.unit }}</td>
        <td>{{ product.unit }}</td>
        <td>
            <span :class="['status-badge', product.status === 1 ? 'status-on' : 'status-off']">
              {{ product.status === 1 ? '上架' : '下架' }}
            </span>
        </td>
        <td>{{ formatDate(product.createTime) }}</td>
        <td>
          <button class="btn btn-sm btn-primary" @click="editProduct(product)">编辑</button>
          <button
              :class="['btn btn-sm', product.status === 1 ? 'btn-warning' : 'btn-success']"
              @click="toggleStatus(product)"
          >
            {{ product.status === 1 ? '下架' : '上架' }}
          </button>
          <button class="btn btn-sm btn-danger" @click="deleteProduct(product)">删除</button>
        </td>
      </tr>
      </tbody>
    </table>

    <div v-if="products.length === 0" class="empty-state">
      <p>暂无商品数据</p>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal-content">
        <h3>{{ isEditing ? '编辑商品' : '添加商品' }}</h3>
        <form @submit.prevent="saveProduct">
          <div class="form-group">
            <label>商品名称 <span class="required">*</span></label>
            <input type="text" v-model="formData.title" required placeholder="请输入商品名称" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>团购价 <span class="required">*</span></label>
              <input type="number" step="0.01" v-model.number="formData.price" required placeholder="0.00" />
            </div>
            <div class="form-group">
              <label>原价 <span class="required">*</span></label>
              <input type="number" step="0.01" v-model.number="formData.originPrice" required placeholder="0.00" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>库存 <span class="required">*</span></label>
              <input type="number" v-model.number="formData.stock" required placeholder="0" />
            </div>
            <div class="form-group">
              <label>单位 <span class="required">*</span></label>
              <input type="text" v-model="formData.unit" required placeholder="如: 斤、个、箱" />
            </div>
          </div>
          <div class="form-group">
            <label>图片URL</label>
            <input type="text" v-model="formData.image" placeholder="请输入图片地址" />
            <div v-if="formData.image" class="image-preview">
              <img :src="formData.image" alt="预览" />
            </div>
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="formData.status">
              <option :value="1">上架</option>
              <option :value="0">下架</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-default" @click="closeModal">取消</button>
            <button type="submit" class="btn btn-primary">{{ isEditing ? '保存修改' : '添加商品' }}</button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="message" :class="['message', messageType]">{{ message }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI } from '../api'

const products = ref([])
const statusFilter = ref('')
const showModal = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const message = ref('')
const messageType = ref('success')

const formData = ref({
  title: '',
  price: '',
  originPrice: '',
  stock: '',
  unit: '',
  image: '',
  status: 1
})

const loadProducts = async () => {
  try {
    const response = await productAPI.getAllProducts()
    products.value = response.data
  } catch (error) {
    showMessage('加载商品失败', 'error')
  }
}

const filterProducts = async () => {
  if (!statusFilter.value) {
    loadProducts()
    return
  }
  try {
    const response = await productAPI.getProductsByStatus(statusFilter.value)
    products.value = response.data
  } catch (error) {
    showMessage('筛选失败', 'error')
  }
}

const openAddModal = () => {
  isEditing.value = false
  editingId.value = null
  formData.value = {
    title: '',
    price: '',
    originPrice: '',
    stock: '',
    unit: '',
    image: '',
    status: 1
  }
  showModal.value = true
}

const editProduct = (product) => {
  isEditing.value = true
  editingId.value = product.id
  formData.value = {
    title: product.title,
    price: product.price,
    originPrice: product.originPrice,
    stock: product.stock,
    unit: product.unit,
    image: product.image || '',
    status: product.status
  }
  showModal.value = true
}

const saveProduct = async () => {
  try {
    if (isEditing.value) {
      await productAPI.updateProduct(editingId.value, formData.value)
      showMessage('商品更新成功', 'success')
    } else {
      await productAPI.createProduct(formData.value)
      showMessage('商品添加成功', 'success')
    }
    closeModal()
    loadProducts()
  } catch (error) {
    showMessage(error.response?.data?.message || '操作失败', 'error')
  }
}

const toggleStatus = async (product) => {
  const newStatus = product.status === 1 ? 0 : 1
  try {
    await productAPI.updateProduct(product.id, { ...product, status: newStatus })
    showMessage(newStatus === 1 ? '商品已上架' : '商品已下架', 'success')
    loadProducts()
  } catch (error) {
    showMessage(error.response?.data?.message || '操作失败', 'error')
  }
}

const deleteProduct = async (product) => {
  if (!confirm(`确定要删除商品「${product.title}」吗？此操作不可恢复。`)) return
  try {
    await productAPI.deleteProduct(product.id)
    showMessage('商品删除成功', 'success')
    loadProducts()
  } catch (error) {
    showMessage(error.response?.data?.message || '删除失败', 'error')
  }
}

const closeModal = () => {
  showModal.value = false
  isEditing.value = false
  editingId.value = null
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const showMessage = (msg, type = 'success') => {
  message.value = msg
  messageType.value = type
  setTimeout(() => {
    message.value = ''
  }, 3000)
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.admin-view {
  max-width: 1200px;
  margin: 0 auto;
}

.admin-header {
  margin-bottom: 24px;
}

.admin-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.actions-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: white;
}

.data-table {
  width: 100%;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.data-table th,
.data-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f5f7fa;
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.data-table td {
  font-size: 14px;
  color: #666;
}

.data-table tbody tr:hover {
  background: #fafafa;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-thumb {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}

.price-current {
  color: #f56c6c !important;
  font-weight: 600;
}

.price-origin {
  color: #999 !important;
  text-decoration: line-through;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-on {
  background: #f0f9eb;
  color: #67c23a;
}

.status-off {
  background: #f4f4f5;
  color: #909399;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
  background: white;
  border-radius: 8px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  padding: 24px;
  width: 90%;
  max-width: 500px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.required {
  color: #f56c6c;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #409EFF;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.image-preview {
  margin-top: 10px;
}

.image-preview img {
  max-width: 200px;
  max-height: 150px;
  border-radius: 4px;
  border: 1px solid #ddd;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-primary {
  background-color: #409EFF;
  color: white;
}

.btn-primary:hover {
  background-color: #66b1ff;
}

.btn-success {
  background-color: #67c23a;
  color: white;
}

.btn-success:hover {
  background-color: #85ce61;
}

.btn-warning {
  background-color: #e6a23c;
  color: white;
}

.btn-warning:hover {
  background-color: #ebb563;
}

.btn-danger {
  background-color: #f56c6c;
  color: white;
}

.btn-danger:hover {
  background-color: #f78989;
}

.btn-default {
  background-color: #f5f5f5;
  color: #333;
}

.btn-default:hover {
  background-color: #e0e0e0;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
  margin-right: 6px;
}

.message {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 4px;
  z-index: 2000;
  animation: fadeIn 0.3s;
}

.message.success {
  background-color: #f0f9eb;
  color: #67c23a;
  border: 1px solid #c2e7b0;
}

.message.error {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-10px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}
</style>