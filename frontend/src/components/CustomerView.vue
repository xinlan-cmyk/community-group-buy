<template>
  <div class="customer-view">
    <div class="view-tabs">
      <button 
        :class="['view-tab', { active: viewTab === 'products' }]"
        @click="viewTab = 'products'"
      >
        商品浏览
      </button>
      <button 
        :class="['view-tab', { active: viewTab === 'orders' }]"
        @click="viewTab = 'orders'"
      >
        我的订单
      </button>
    </div>

    <div v-if="viewTab === 'products'" class="products-section">
      <div class="search-bar">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索商品名称"
          @keyup.enter="searchProducts"
        />
        <button class="btn btn-primary" @click="searchProducts">搜索</button>
        <button v-if="searchKeyword" class="btn btn-default" @click="clearSearch">清除</button>
      </div>

      <div class="products-grid">
        <div v-for="product in products" :key="product.id" class="product-card">
          <div class="product-image">
            <img v-if="product.image" :src="product.image" :alt="product.title" />
            <div v-else class="no-image">暂无图片</div>
          </div>
          <div class="product-info">
            <h3 class="product-title">{{ product.title }}</h3>
            <p class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="origin-price">¥{{ product.originPrice }}</span>
            </p>
            <p class="product-stock">库存: {{ product.stock }} {{ product.unit }}</p>
            <div class="product-actions">
              <input 
                type="number" 
                v-model.number="product.buyQuantity" 
                min="1" 
                :max="product.stock"
                class="quantity-input"
              />
              <button 
                class="btn btn-primary btn-sm" 
                @click="addToCart(product)"
                :disabled="product.stock === 0"
              >
                加入购物车
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="products.length === 0" class="empty-state">
        <p>{{ searchKeyword ? '未找到匹配的商品' : '暂无上架商品' }}</p>
      </div>

      <div v-if="cartItems.length > 0" class="cart-sidebar">
        <div class="cart-header">
          <h3>购物车</h3>
          <button class="btn btn-sm btn-danger" @click="clearCart">清空</button>
        </div>
        <div class="cart-items">
          <div v-for="(item, index) in cartItems" :key="item.id" class="cart-item">
            <span class="item-name">{{ item.title }}</span>
            <span class="item-qty">x{{ item.quantity }}</span>
            <span class="item-price">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            <button class="btn-remove" @click="removeFromCart(item)">×</button>
          </div>
        </div>
        <div class="cart-footer">
          <div class="cart-total">
            总计: ¥{{ cartTotal.toFixed(2) }}
          </div>
          <button class="btn btn-success btn-block" @click="placeOrder">提交订单</button>
        </div>
      </div>
    </div>

    <div v-if="viewTab === 'orders'" class="orders-section">
      <div class="orders-list">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-id">订单号: {{ order.orderId }}</span>
            <span :class="['order-status', getStatusClass(order.status)]">
              {{ getStatusText(order.status) }}
            </span>
          </div>
          <div class="order-items">
            <div v-for="item in order.orderItems" :key="item.id" class="order-item">
              <span>{{ item.productName || '商品' }} x{{ item.quantity }}</span>
              <span>¥{{ item.productPrice }}</span>
            </div>
          </div>
          <div class="order-footer">
            <div class="order-info">
              <p>下单时间: {{ formatDate(order.createTime) }}</p>
              <p class="order-amount">总金额: ¥{{ order.totalAmount }}</p>
            </div>
            <div class="order-actions">
              <button class="btn btn-sm btn-info" @click="showOrderDetail(order)">
                查看
              </button>
              <button 
                v-if="order.status === 0" 
                class="btn btn-sm btn-warning"
                @click="payOrder(order)"
              >
                支付
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="orders.length === 0" class="empty-state">
        <p>暂无订单</p>
      </div>
    </div>

    <div v-if="showOrderModal" class="modal-overlay" @click.self="closeOrderModal">
      <div class="modal-content order-modal">
        <h3>提交订单</h3>
        <form @submit.prevent="submitOrder">
          <div class="form-group">
            <label>用户ID</label>
            <input type="number" v-model="orderForm.userId" required />
          </div>
          <div class="form-group">
            <label>选择自提点（团长）</label>
            <div class="leader-address-list">
              <div 
                v-for="address in leaderAddresses" 
                :key="address.id"
                :class="['leader-address-item', { selected: selectedLeaderAddress?.id === address.id }]"
                @click="selectLeaderAddress(address)"
              >
                <div class="address-header">
                  <span class="leader-name">{{ address.leadName }}</span>
                  <span class="leader-phone">{{ address.leadPhone }}</span>
                </div>
                <div class="address-body">
                  <p>{{ address.communityName }}</p>
                  <p>{{ address.detailAddress }}</p>
                </div>
              </div>
              <div v-if="leaderAddresses.length === 0" class="no-leader">
                暂无团长地址信息
              </div>
            </div>
            <input type="hidden" v-model="orderForm.leaderId" />
          </div>
          <div class="cart-summary">
            <h4>购物车清单</h4>
            <div v-for="(item, index) in cartItems" :key="index" class="summary-item">
              <span>{{ item.title }} x{{ item.quantity }}</span>
              <span>¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>
            <div class="summary-total">
              总计: ¥{{ cartTotal.toFixed(2) }}
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-default" @click="closeOrderModal">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="!orderForm.leaderId">确认下单</button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="showDetailModal" class="modal-overlay" @click.self="closeDetailModal">
      <div class="modal-content">
        <h3>订单详情</h3>
        <div class="order-detail">
          <div class="detail-row">
            <span class="detail-label">订单ID:</span>
            <span class="detail-value">{{ selectedOrder?.orderId }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">用户ID:</span>
            <span class="detail-value">{{ selectedOrder?.userId }}</span>
          </div>


          <div v-if="selectedOrder?.leaderAddress" class="leader-address">
            <div class="detail-row">
              <span class="detail-label">团长姓名:</span>
              <span class="detail-value">{{ selectedOrder.leaderAddress.leaderName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">联系电话:</span>
              <span class="detail-value">{{ selectedOrder.leaderAddress.leaderPhone }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">社区名称:</span>
              <span class="detail-value">{{ selectedOrder.leaderAddress.communityName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">详细地址:</span>
              <span class="detail-value">{{ selectedOrder.leaderAddress.detailAddress }}</span>
            </div>
          </div>
          <div class="detail-row">
            <span class="detail-label">订单状态:</span>
            <span :class="['detail-value', 'status-text', getStatusClass(selectedOrder?.status)]">
              {{ getStatusText(selectedOrder?.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">下单时间:</span>
            <span class="detail-value">{{ formatDate(selectedOrder?.createTime) }}</span>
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
                <tr v-for="item in selectedOrder?.orderItems" :key="item.id">
                  <td>{{ item.productName || '商品' }}</td>
                  <td>¥{{ item.productPrice }}</td>
                  <td>x{{ item.quantity }}</td>
                  <td>¥{{ (item.productPrice * item.quantity).toFixed(2) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="detail-row total-row">
            <span class="detail-label">总金额:</span>
            <span class="detail-value total-amount">¥{{ selectedOrder?.totalAmount }}</span>
          </div>
        </div>
        <div class="form-actions" v-if="canCancelOrder">
          <button class="btn btn-danger" @click="cancelOrder(selectedOrder)">取消订单</button>
          <button class="btn btn-default" @click="closeDetailModal">关闭</button>
        </div>
        <div class="form-actions" v-else>
          <button class="btn btn-default" @click="closeDetailModal">关闭</button>
        </div>
      </div>
    </div>

    <div v-if="message" :class="['message', messageType]">{{ message }}</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { productAPI, orderAPI, cartAPI, userAPI } from '../api'

const viewTab = ref('products')
const products = ref([])
const orders = ref([])
const currentUserId = ref(1)
const searchKeyword = ref('')
const cartItems = ref([])
const showOrderModal = ref(false)
const showDetailModal = ref(false)
const selectedOrder = ref(null)
const message = ref('')
const messageType = ref('success')

const orderForm = ref({
  userId: 1,
  leaderId: ''
})

const leaderAddresses = ref([])
const selectedLeaderAddress = ref(null)

const cartTotal = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const loadCart = async () => {
  if (!currentUserId.value) return
  try {
    const response = await cartAPI.getCartByUserId(currentUserId.value)
    cartItems.value = response.data.map(item => ({
      id: item.id,
      productId: item.productId,
      title: item.productTitle,
      price: item.productPrice,
      quantity: item.quantity,
      stock: item.stock
    }))
  } catch (error) {
    console.error('加载购物车失败', error)
  }
}

const statusMap = {
  0: { text: '待付款', class: 'status-pending' },
  1: { text: '待接单', class: 'status-shipping' },
  2: { text: '待取货', class: 'status-receiving' },
  3: { text: '已完成', class: 'status-completed' },
  4: { text: '已取消', class: 'status-canceled' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusClass = (status) => statusMap[status]?.class || 'status-unknown'

// 判断订单是否可以取消（待付款、待接单状态可以取消）
const canCancelOrder = computed(() => {
  const status = selectedOrder.value?.status
  return status === 0 || status === 1
})

const loadProducts = async () => {
  try {
    const response = await productAPI.getAllProducts()
    products.value = response.data.filter(p => p.status === 1).map(p => ({
      ...p,
      buyQuantity: 1
    }))
  } catch (error) {
    showMessage('加载商品失败', 'error')
  }
}

const searchProducts = async () => {
  if (!searchKeyword.value) {
    loadProducts()
    return
  }
  products.value = products.value.filter(p => 
    p.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
}

const clearSearch = () => {
  searchKeyword.value = ''
  loadProducts()
}

const loadOrders = async () => {
  try {
    const response = await orderAPI.getAllOrders()
    orders.value = response.data.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } catch (error) {
    showMessage('加载订单失败', 'error')
  }
}

const addToCart = async (product) => {
  try {
    const cartItem = {
      userId: currentUserId.value || 1,
      productId: product.id,
      productTitle: product.title,
      productPrice: product.price,
      productImage: product.image,
      unit: product.unit,
      quantity: product.buyQuantity,
      stock: product.stock
    }
    await cartAPI.addToCart(cartItem)
    showMessage('已加入购物车', 'success')
    loadCart()
  } catch (error) {
    showMessage('加入购物车失败', 'error')
  }
}

const removeFromCart = async (item) => {
  try {
    await cartAPI.removeFromCart(item.id)
    showMessage('已删除', 'success')
    loadCart()
  } catch (error) {
    showMessage('删除失败', 'error')
  }
}

const clearCart = async () => {
  if (!confirm('确定要清空购物车吗？')) return
  try {
    await cartAPI.clearCart(currentUserId.value)
    showMessage('购物车已清空', 'success')
    loadCart()
  } catch (error) {
    showMessage('清空失败', 'error')
  }
}

const loadLeaderAddresses = async () => {
  try {
    const response = await userAPI.getAllLeaderAddresses()
    leaderAddresses.value = response.data
  } catch (error) {
    console.error('加载团长地址失败', error)
  }
}

const placeOrder = () => {
  if (cartItems.value.length === 0) {
    showMessage('购物车为空', 'error')
    return
  }
  loadLeaderAddresses()
  showOrderModal.value = true
}

const submitOrder = async () => {
  try {
    // 先从商品服务获取最新价格，确保金额准确
    const updatedOrderItems = []
    for (const item of cartItems.value) {
      const productResponse = await productAPI.getProductById(item.productId)
      const latestPrice = productResponse.data.price
      updatedOrderItems.push({
        productId: item.productId,
        productName: item.title,
        productPrice: latestPrice,
        quantity: item.quantity
      })
    }
    
    const orderData = {
      userId: orderForm.value.userId,
      leaderId: orderForm.value.leaderId,
      orderItems: updatedOrderItems
    }
    
    const response = await orderAPI.createOrder(orderData)
    await cartAPI.clearCart(orderForm.value.userId)
    showMessage('订单提交成功', 'success')
    closeOrderModal()
    loadCart()
    loadOrders()
    viewTab.value = 'orders'
    
    setTimeout(() => {
      const createdOrder = response.data
      if (createdOrder) {
        showOrderDetail(createdOrder)
      }
    }, 500)
  } catch (error) {
    showMessage(error.response?.data?.message || '下单失败', 'error')
  }
}

const selectLeaderAddress = (address) => {
  selectedLeaderAddress.value = address
  orderForm.value.leaderId = address.id
}

const closeOrderModal = () => {
  showOrderModal.value = false
  orderForm.value = { userId: 1, leaderId: '' }
  selectedLeaderAddress.value = null
}

const showOrderDetail = async (order) => {
  selectedOrder.value = order
  // 如果有团长ID，获取团长地址信息
  if (order.leaderId) {
    try {
      const response = await userAPI.getLeaderAddressById(order.leaderId)
      if (response.data) {
        selectedOrder.value.leaderAddress = response.data
      }
    } catch (error) {
      console.error('获取团长地址信息失败', error)
    }
  }
  showDetailModal.value = true
}

const closeDetailModal = () => {
  showDetailModal.value = false
  selectedOrder.value = null
}

const payOrder = async (order) => {
  if (!confirm('确认支付该订单？')) return
  try {
    await orderAPI.updateOrderStatus(order.id, 1)
    showMessage('支付成功', 'success')
    loadOrders()
  } catch (error) {
    showMessage(error.response?.data?.message || '支付失败', 'error')
  }
}

const cancelOrder = async (order) => {
  if (!confirm('确认取消该订单？')) return
  try {
    await orderAPI.updateOrderStatus(order.id, 4)
    showMessage('订单已取消', 'success')
    closeDetailModal()
    loadOrders()
  } catch (error) {
    showMessage(error.response?.data?.message || '取消失败', 'error')
  }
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
  loadOrders()
  loadCart()
})
</script>

<style scoped>
.customer-view {
  position: relative;
}

.view-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.view-tab {
  padding: 10px 24px;
  border: none;
  border-radius: 4px;
  background-color: #e0e0e0;
  color: #333;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.view-tab:hover {
  background-color: #d0d0d0;
}

.view-tab.active {
  background-color: #409EFF;
  color: white;
}

.search-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.search-bar input {
  flex: 1;
  max-width: 300px;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.product-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.product-card:hover {
  transform: translateY(-4px);
}

.product-image {
  height: 160px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  color: #999;
  font-size: 14px;
}

.product-info {
  padding: 12px;
}

.product-title {
  font-size: 16px;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  margin-bottom: 4px;
}

.current-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
  margin-right: 8px;
}

.origin-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-stock {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.product-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.quantity-input {
  width: 60px;
  padding: 4px 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 12px;
}

.cart-sidebar {
  position: fixed;
  right: 24px;
  top: 200px;
  width: 280px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  z-index: 100;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
}

.cart-header h3 {
  margin: 0;
  font-size: 16px;
}

.cart-items {
  max-height: 200px;
  overflow-y: auto;
  padding: 8px 16px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 13px;
}

.item-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-qty {
  margin: 0 8px;
  color: #666;
}

.item-price {
  color: #f56c6c;
  font-weight: bold;
}

.btn-remove {
  margin-left: 8px;
  border: none;
  background: none;
  color: #999;
  cursor: pointer;
  font-size: 18px;
}

.btn-remove:hover {
  color: #f56c6c;
}

.cart-footer {
  padding: 12px 16px;
  border-top: 1px solid #eee;
}

.cart-total {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 12px;
  text-align: right;
}

.btn-block {
  width: 100%;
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
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.order-id {
  font-size: 14px;
  color: #666;
}

.order-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.status-pending { background: #fdf6ec; color: #e6a23c; }
.status-shipping { background: #ecf5ff; color: #409eff; }
.status-receiving { background: #f0f9ff; color: #1989fa; }
.status-completed { background: #f0f9eb; color: #67c23a; }
.status-canceled { background: #f4f4f5; color: #909399; }

.order-items {
  margin-bottom: 12px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.order-info p {
  margin: 4px 0;
  font-size: 13px;
  color: #666;
}

.order-amount {
  font-size: 16px !important;
  font-weight: bold;
  color: #f56c6c !important;
}

.delivery-details {
  padding: 16px 0;
}

.delivery-details p {
  margin: 8px 0;
  font-size: 14px;
}

.status-timeline {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.timeline-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  color: #999;
}

.timeline-item.active {
  color: #67c23a;
}

.timeline-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ddd;
  margin-right: 12px;
}

.timeline-item.active .timeline-dot {
  background: #67c23a;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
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
  backdrop-filter: blur(4px);
  animation: fadeIn 0.2s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.modal-content {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 16px;
  padding: 28px;
  width: 90%;
  max-width: 520px;
  max-height: 85vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15), 0 10px 20px rgba(0, 0, 0, 0.1);
  animation: slideUp 0.3s ease-out;
  border: 1px solid rgba(255, 255, 255, 0.8);
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.modal-content h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  text-align: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8e8e8;
  position: relative;
}

.modal-content h3::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: linear-gradient(90deg, #409EFF, #67c23a);
  border-radius: 2px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fff;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #409EFF;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.cart-summary {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid #e8e8e8;
}

.cart-summary h4 {
  margin: 0 0 14px 0;
  font-size: 15px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
}

.cart-summary h4::before {
  content: '';
  width: 4px;
  height: 14px;
  background: linear-gradient(180deg, #409EFF, #67c23a);
  border-radius: 2px;
  margin-right: 8px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  font-size: 14px;
  border-bottom: 1px dashed #e0e0e0;
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-total {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 2px solid #409EFF;
  font-weight: 700;
  text-align: right;
  font-size: 18px;
  color: #e74c3c;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.btn:hover::before {
  left: 100%;
}

.btn-primary {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

.btn-primary:disabled {
  background: #ccc;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

.btn-success {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.btn-success:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.4);
}

.btn-default {
  background: linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 100%);
  color: #666;
  border: 1px solid #dcdfe6;
}

.btn-default:hover {
  background: linear-gradient(135deg, #e8e8e8 0%, #d9d9d9 100%);
  transform: translateY(-2px);
}

.btn-danger {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

.btn-danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(245, 108, 108, 0.4);
}

.btn-info {
  background: linear-gradient(135deg, #909399 0%, #a6a9ab 100%);
  color: white;
}

.btn-info:hover {
  transform: translateY(-2px);
}

.btn-sm {
  padding: 8px 16px;
  font-size: 13px;
  border-radius: 6px;
}

.btn-block {
  width: 100%;
}

.btn-block:hover {
  transform: none;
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

.leader-address {
  margin-top: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  border: 1px solid #e0e0e0;
}

.leader-address .detail-row {
  border-bottom: none;
  padding: 8px 0;
}

.order-modal {
  max-width: 580px;
}

.leader-address-list {
  max-height: 280px;
  overflow-y: auto;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  padding: 10px;
  background: #fff;
}

.leader-address-list::-webkit-scrollbar {
  width: 6px;
}

.leader-address-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.leader-address-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.leader-address-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.leader-address-item {
  padding: 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 10px;
  border: 2px solid transparent;
  background: #fafafa;
}

.leader-address-item:hover {
  background: linear-gradient(135deg, #f0f7ff 0%, #f5f9ff 100%);
  transform: translateX(4px);
  border-color: rgba(64, 158, 255, 0.2);
}

.leader-address-item.selected {
  border-color: #409EFF;
  background: linear-gradient(135deg, #ecf5ff 0%, #e6f7ff 100%);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.leader-address-item.selected::before {
  content: '✓';
  position: absolute;
  top: 10px;
  right: 12px;
  width: 20px;
  height: 20px;
  background: #409EFF;
  color: white;
  border-radius: 50%;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.leader-address-item:last-child {
  margin-bottom: 0;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  position: relative;
  padding-right: 28px;
}

.leader-name {
  font-weight: 600;
  color: #2c3e50;
  font-size: 15px;
}

.leader-phone {
  font-size: 13px;
  color: #409EFF;
  font-weight: 500;
}

.address-body {
  padding-left: 4px;
}

.address-body p {
  margin: 6px 0;
  font-size: 14px;
  color: #5a6c7d;
  line-height: 1.6;
}

.address-body p:first-child {
  color: #2c3e50;
  font-weight: 500;
}

.no-leader {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
  font-size: 14px;
}

.no-leader::before {
  content: '';
  display: block;
  width: 60px;
  height: 60px;
  margin: 0 auto 12px;
  background: #f5f5f5;
  border-radius: 50%;
  line-height: 60px;
  font-size: 28px;
  color: #ccc;
}

.detail-row {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-label {
  width: 110px;
  color: #666;
  font-weight: 500;
  flex-shrink: 0;
}

.detail-value {
  color: #333;
  flex: 1;
}

.detail-value.status-text {
  padding: 4px 12px;
  border-radius: 20px;
  display: inline-block;
  font-size: 13px;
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
  padding: 10px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.detail-table th {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  font-weight: 600;
  color: #666;
}

.total-row {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 2px solid #409EFF;
  border-bottom: none;
}

.total-amount {
  font-size: 20px;
  font-weight: 700;
  color: #e74c3c;
}

.status-pending { background: #fdf6ec; color: #e6a23c; }
.status-shipping { background: #ecf5ff; color: #409eff; }
.status-receiving { background: #f0f9ff; color: #1989fa; }
.status-completed { background: #f0f9eb; color: #67c23a; }
.status-canceled { background: #f4f4f5; color: #909399; }

.order-detail {
  padding: 8px 0;
}

.order-info p {
  margin: 6px 0;
  font-size: 14px;
  color: #666;
}

.order-amount {
  font-size: 18px !important;
  font-weight: 700;
  color: #e74c3c !important;
}

.delivery-details {
  padding: 16px 0;
}

.delivery-details p {
  margin: 8px 0;
  font-size: 14px;
}

.status-timeline {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
}

.timeline-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  color: #999;
  font-size: 14px;
}

.timeline-item.active {
  color: #67c23a;
}

.timeline-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #ddd;
  margin-right: 14px;
  position: relative;
}

.timeline-item.active .timeline-dot {
  background: #67c23a;
  box-shadow: 0 0 0 4px rgba(103, 194, 58, 0.2);
}

.timeline-item:not(:last-child)::after {
  content: '';
  position: absolute;
  left: 6px;
  top: 24px;
  width: 2px;
  height: calc(100% - 20px);
  background: #ddd;
}

.timeline-item.active:not(:last-child)::after {
  background: #67c23a;
}

.empty-order {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.status-done {
  color: #67c23a;
  font-weight: 600;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #999;
  font-size: 16px;
}

.empty-state::before {
  content: '';
  display: block;
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;
  background: #f5f5f5;
  border-radius: 50%;
}

.message {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  padding: 14px 28px;
  border-radius: 8px;
  z-index: 2000;
  animation: slideDown 0.3s ease-out;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.message.success {
  background: linear-gradient(135deg, #f0f9eb 0%, #e8f5e9 100%);
  color: #67c23a;
  border: 1px solid #c2e7b0;
}

.message.error {
  background: linear-gradient(135deg, #fef0f0 0%, #ffebee 100%);
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}
</style>