<template>
  <div class="leader-view">
    <div class="leader-header">
      <h2>自提点订单管理</h2>
      <div class="leader-info">
        <span>团长ID: {{ currentLeaderId || '未设置' }}</span>
        <input 
          type="number" 
          v-model="currentLeaderId" 
          placeholder="输入团长ID"
          class="leader-id-input"
        />
        <button class="btn btn-primary" @click="loadLeaderOrders">加载订单</button>
      </div>
    </div>

    <div class="orders-filters">
      <select v-model="statusFilter" @change="filterOrders" class="filter-select">
        <option value="">全部订单</option>
        <option value="0">待付款</option>
        <option value="1">待接单</option>
        <option value="2">待取货</option>
        <option value="3">已完成</option>
        <option value="4">已取消</option>
      </select>
    </div>

    <div class="orders-list">
      <div v-for="order in filteredOrders" :key="order.id" class="order-card">
        <div class="order-header">
          <div class="order-info">
            <span class="order-id">订单号: {{ order.orderId }}</span>
            <span class="order-user">用户ID: {{ order.userId }}</span>
          </div>
          <span :class="['order-status', getStatusClass(order.status)]">
            {{ getStatusText(order.status) }}
          </span>
        </div>

        <div class="order-items">
          <div v-for="item in order.orderItems" :key="item.id" class="order-item-row">
            <span class="item-title">{{ item.productName || '商品' }}</span>
            <span class="item-qty">x{{ item.quantity }}</span>
            <span class="item-price">¥{{ item.productPrice }}</span>
          </div>
        </div>

        <div class="order-footer">
          <div class="order-amount">
            总金额: <strong>¥{{ order.totalAmount }}</strong>
          </div>
          <div class="order-time">
            下单时间: {{ formatDate(order.createTime) }}
          </div>
        </div>

        <div class="order-actions" v-if="order.status === 1 || order.status === 2">
          <button 
            v-if="order.status === 1" 
            class="btn btn-success"
            @click="acceptOrder(order)"
          >
            接单
          </button>
          <button 
            v-if="order.status === 2" 
            class="btn btn-primary"
            @click="markReady(order)"
          >
            标记已取货
          </button>
          <button 
            class="btn btn-danger"
            @click="cancelOrder(order)"
          >
            退单
          </button>
          <button 
            class="btn btn-info"
            @click="showOrderDetail(order)"
          >
            查看
          </button>
        </div>

        <div class="order-actions" v-else-if="order.status === 2">
          <button 
            class="btn btn-success"
            @click="completeOrder(order)"
          >
            确认取货
          </button>
          <button 
            class="btn btn-info"
            @click="showOrderDetail(order)"
          >
            查看
          </button>
        </div>
      </div>
    </div>

    <div v-if="filteredOrders.length === 0" class="empty-state">
      <p>{{ currentLeaderId ? '暂无可处理的订单' : '请先输入团长ID并加载订单' }}</p>
    </div>

    <div v-if="showOrderModal" class="modal-overlay" @click.self="closeOrderModal">
      <div class="modal-content">
        <h3>订单详情</h3>
        <div class="order-detail" v-if="selectedOrder">
          <div class="detail-row">
            <span class="detail-label">订单ID:</span>
            <span class="detail-value">{{ selectedOrder.orderId }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">用户ID:</span>
            <span class="detail-value">{{ selectedOrder.userId }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">团长ID:</span>
            <span class="detail-value">{{ selectedOrder.leaderId || '待接单' }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">订单状态:</span>
            <span :class="['detail-value', 'status-text', getStatusClass(selectedOrder.status)]">
              {{ getStatusText(selectedOrder.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">下单时间:</span>
            <span class="detail-value">{{ formatDate(selectedOrder.createTime) }}</span>
          </div>
          <div class="detail-section">
            <h4>订单商品</h4>
            <table class="detail-table">
              <thead>
                <tr>
                  <th>商品名称</th>
                  <th>单价</th>
                  <th>数量</th>
                  <th>小计</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="!selectedOrder.orderItems || selectedOrder.orderItems.length === 0">
                  <td colspan="4" class="empty-cell">暂无商品信息</td>
                </tr>
                <tr v-for="item in selectedOrder.orderItems" :key="item.id || item.productId">
                  <td>{{ item.productName || item.name || '商品' }}</td>
                  <td>¥{{ item.productPrice || item.price }}</td>
                  <td>x{{ item.quantity }}</td>
                  <td>¥{{ ((item.productPrice || item.price) * item.quantity).toFixed(2) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="detail-row total-row">
            <span class="detail-label">总金额:</span>
            <span class="detail-value total-amount">¥{{ selectedOrder.totalAmount }}</span>
          </div>
        </div>
        <div v-else class="empty-order">
          <p>暂无订单详情</p>
        </div>
        <div class="form-actions">
          <button class="btn btn-primary" @click="closeOrderModal">关闭</button>
        </div>
      </div>
    </div>

    <div v-if="message" :class="['message', messageType]">{{ message }}</div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { orderAPI, userAPI } from '../api'

const currentLeaderId = ref('')
const orders = ref([])
const statusFilter = ref('')
const showOrderModal = ref(false)
const selectedOrder = ref(null)
const message = ref('')
const messageType = ref('success')

const statusMap = {
  0: { text: '待付款', class: 'status-pending' },
  1: { text: '待接单', class: 'status-accepted' },
  2: { text: '待取货', class: 'status-ready' },
  3: { text: '已完成', class: 'status-completed' },
  4: { text: '已取消', class: 'status-canceled' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusClass = (status) => statusMap[status]?.class || 'status-unknown'

const filteredOrders = computed(() => {
  if (!statusFilter.value) return orders.value
  return orders.value.filter(o => o.status === parseInt(statusFilter.value))
})

const loadLeaderOrders = async () => {
  if (!currentLeaderId.value) {
    showMessage('请输入团长ID', 'error')
    return
  }
  try {
    const response = await orderAPI.getOrdersByLeaderId(currentLeaderId.value)
    orders.value = response.data.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
    showMessage('订单加载成功', 'success')
  } catch (error) {
    showMessage('加载订单失败', 'error')
  }
}

const filterOrders = () => {
  // computed会自动处理过滤
}

const acceptOrder = async (order) => {
  try {
    await orderAPI.updateOrderStatus(order.id, 2)
    order.status = 2
    showMessage('接单成功', 'success')
    loadLeaderOrders()
  } catch (error) {
    showMessage(error.response?.data?.message || '接单失败', 'error')
  }
}

const markReady = async (order) => {
  try {
    await orderAPI.updateOrderStatus(order.id, 3)
    order.status = 3
    showMessage('已标记为待取货', 'success')
    loadLeaderOrders()
  } catch (error) {
    showMessage(error.response?.data?.message || '操作失败', 'error')
  }
}

const cancelOrder = async (order) => {
  if (!confirm('确定要退单吗？')) return
  try {
    await orderAPI.updateOrderStatus(order.id, 4)
    order.status = 4
    showMessage('退单成功', 'success')
    loadLeaderOrders()
  } catch (error) {
    showMessage(error.response?.data?.message || '退单失败', 'error')
  }
}



const showOrderDetail = async (order) => {
  selectedOrder.value = order
  // 如果有团长ID，获取团长详细信息
  if (order.leaderId) {
    try {
      const response = await userAPI.getUserById(order.leaderId)
      if (response.data && response.data.leaderAddress) {
        selectedOrder.value.leaderAddress = response.data.leaderAddress
      }
    } catch (error) {
      console.error('获取团长信息失败', error)
    }
  }
  showOrderModal.value = true
}

const closeOrderModal = () => {
  showOrderModal.value = false
  selectedOrder.value = null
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
</script>

<style scoped>
.leader-view {
  max-width: 900px;
  margin: 0 auto;
}

.leader-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.leader-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.leader-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.leader-info span {
  color: #666;
  font-size: 14px;
}

.leader-id-input {
  width: 120px;
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.orders-filters {
  margin-bottom: 20px;
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: white;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-id {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.order-user {
  font-size: 13px;
  color: #666;
}

.order-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.status-pending { background: #fdf6ec; color: #e6a23c; }
.status-accepted { background: #ecf5ff; color: #409eff; }
.status-ready { background: #e8f4ff; color: #1989fa; }
.status-completed { background: #f0f9eb; color: #67c23a; }
.status-canceled { background: #f4f4f5; color: #909399; }

.order-items {
  margin-bottom: 12px;
}

.order-item-row {
  display: flex;
  align-items: center;
  padding: 6px 0;
  font-size: 14px;
}

.item-title {
  flex: 1;
}

.item-qty {
  margin: 0 16px;
  color: #666;
}

.item-price {
  color: #f56c6c;
  font-weight: 500;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
  margin-bottom: 12px;
}

.order-amount {
  font-size: 15px;
  color: #333;
}

.order-amount strong {
  color: #f56c6c;
  font-size: 18px;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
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
  margin: 0 0 16px 0;
  font-size: 18px;
}

.order-detail {
  padding: 8px 0;
}

.detail-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.detail-label {
  width: 100px;
  color: #666;
  flex-shrink: 0;
}

.detail-value {
  color: #333;
  flex: 1;
}

.detail-value.status-text {
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}

.detail-section {
  margin-top: 16px;
}

.detail-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #333;
}

.detail-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.detail-table th,
.detail-table td {
  padding: 8px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.detail-table th {
  background-color: #f5f7fa;
  font-weight: 500;
  color: #666;
}

.total-row {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 2px solid #eee;
  border-bottom: none;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.empty-order {
  text-align: center;
  padding: 20px;
  color: #999;
}

.status-done {
  color: #67c23a;
  font-weight: bold;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.btn {
  padding: 8px 16px;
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

.btn-danger {
  background-color: #f56c6c;
  color: white;
}

.btn-danger:hover {
  background-color: #f78989;
}

.btn-info {
  background-color: #909399;
  color: white;
}

.btn-info:hover {
  background-color: #a6a9ab;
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