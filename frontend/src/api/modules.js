import http from './http'

// ---------- 认证 ----------
export const login = (data) => http.post('/api/auth/login', data)
export const register = (data) => http.post('/api/auth/register', data)
export const getMe = () => http.get('/api/auth/me')

// ---------- 分类与商品 ----------
export const getCategories = () => http.get('/api/categories')
export const getProducts = (params) => http.get('/api/products', { params })
export const getProduct = (id) => http.get(`/api/products/${id}`)
export const getMyProducts = () => http.get('/api/seller/products')
export const createProduct = (data) => http.post('/api/seller/products', data)
export const updateProduct = (id, data) => http.put(`/api/seller/products/${id}`, data)
export const offShelf = (id) => http.post(`/api/seller/products/${id}/offshelf`)
export const onShelf = (id) => http.post(`/api/seller/products/${id}/onshelf`)

// ---------- 订单 ----------
export const createOrder = (productId) => http.post('/api/orders', { productId })
export const getBoughtOrders = () => http.get('/api/orders/bought')
export const getSoldOrders = () => http.get('/api/orders/sold')
export const confirmOrder = (id) => http.post(`/api/orders/${id}/confirm`)
export const cancelOrder = (id) => http.post(`/api/orders/${id}/cancel`)

// ---------- 文件上传 ----------
export const uploadImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return http.post('/api/files/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}

// ---------- 管理员 ----------
export const adminGetProducts = (params) => http.get('/api/admin/products', { params })
export const adminApprove = (id) => http.post(`/api/admin/products/${id}/approve`)
export const adminReject = (id, reason) => http.post(`/api/admin/products/${id}/reject`, { reason })
export const adminGetUsers = (params) => http.get('/api/admin/users', { params })
export const adminToggleUser = (id) => http.post(`/api/admin/users/${id}/toggle`)
export const adminGetStats = () => http.get('/api/admin/stats')
export const adminExportProducts = () =>
  http.get('/api/admin/products/export', { responseType: 'blob', transformResponse: [(d) => d] })
