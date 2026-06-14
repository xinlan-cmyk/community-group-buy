import axios from 'axios'

const baseURL = '/api'

const axiosInstance = axios.create({
  baseURL,
  timeout: 10000
})

export const userAPI = {
  getAllUsers() {
    return axiosInstance.get('/users')
  },
  getUserById(id) {
    return axiosInstance.get(`/users/${id}`)
  },
  getUserByUsername(username) {
    return axiosInstance.get(`/users/username/${username}`)
  },
  register(user) {
    return axiosInstance.post('/users/register', user)
  },
  login(loginInfo) {
    return axiosInstance.post('/users/login', loginInfo)
  },
  updateUser(id, user) {
    return axiosInstance.put(`/users/${id}`, user)
  },
  deleteUser(id) {
    return axiosInstance.delete(`/users/${id}`)
  },
  getAllLeaderAddresses() {
    return axiosInstance.get('/users/leaders/address')
  },
  getLeaderAddressById(id) {
    return axiosInstance.get(`/users/leaders/address/${id}`)
  }
}

export const productAPI = {
  getAllProducts() {
    return axiosInstance.get('/products')
  },
  getProductById(id) {
    return axiosInstance.get(`/products/${id}`)
  },
  getProductsByStatus(status) {
    return axiosInstance.get(`/products/status/${status}`)
  },
  createProduct(product) {
    return axiosInstance.post('/products', product)
  },
  updateProduct(id, product) {
    return axiosInstance.put(`/products/${id}`, product)
  },
  deleteProduct(id) {
    return axiosInstance.delete(`/products/${id}`)
  },
  decreaseStock(id, quantity) {
    return axiosInstance.post(`/products/${id}/stock/decrease`, null, {
      params: { quantity }
    })
  }
}

export const orderAPI = {
  getAllOrders() {
    return axiosInstance.get('/orders')
  },
  getOrderById(id) {
    return axiosInstance.get(`/orders/${id}`)
  },
  getOrderByOrderNo(orderNo) {
    return axiosInstance.get(`/orders/orderId/${orderNo}`)
  },
  getOrdersByUserId(userId) {
    return axiosInstance.get(`/orders/user/${userId}`)
  },
  getOrdersByStatus(status) {
    return axiosInstance.get(`/orders/status/${status}`)
  },
  getOrdersByLeaderId(leaderId) {
    return axiosInstance.get(`/orders/leader/${leaderId}`)
  },
  createOrder(order) {
    return axiosInstance.post('/orders', order)
  },
  updateOrder(id, order) {
    return axiosInstance.put(`/orders/${id}`, order)
  },
  updateOrderStatus(id, status) {
    return axiosInstance.put(`/orders/${id}/status/${status}`)
  },
  deleteOrder(id) {
    return axiosInstance.delete(`/orders/${id}`)
  }
}

export const cartAPI = {
  getCartByUserId(userId) {
    return axiosInstance.get(`/cart/${userId}`)
  },
  addToCart(cart) {
    return axiosInstance.post('/cart', cart)
  },
  updateCartQuantity(id, quantity) {
    return axiosInstance.put(`/cart/${id}?quantity=${quantity}`)
  },
  removeFromCart(id) {
    return axiosInstance.delete(`/cart/${id}`)
  },
  clearCart(userId) {
    return axiosInstance.delete(`/cart/user/${userId}`)
  }
}
