<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container">
        <div class="crumb"><router-link to="/home">← 返回商品列表</router-link></div>

        <div v-if="loading" class="empty">正在加载商品详情…</div>
        <div v-else-if="errorMsg && !product" class="empty">
          <div class="empty-icon">😕</div>
          <div>{{ errorMsg }}</div>
          <router-link to="/home" class="btn btn-sm" style="margin-top: 14px">回到首页</router-link>
        </div>

        <template v-else-if="product">
          <div v-if="msg" class="alert" :class="msgType === 'error' ? 'alert-error' : 'alert-success'">{{ msg }}</div>

          <div class="detail-grid">
            <div class="cover-card card">
              <img :src="product.coverImage" :alt="product.title" />
            </div>

            <div class="info card">
              <div class="info-top">
                <span class="badge" :class="statusInfo.cls">{{ statusInfo.label }}</span>
                <span class="muted">商品编号 #{{ product.id }}</span>
              </div>
              <h1 class="title">{{ product.title }}</h1>
              <div class="price-line">
                <span class="price big-price">{{ Number(product.price).toFixed(2) }}</span>
                <span class="tag">{{ product.categoryName }}</span>
              </div>

              <div v-if="product.status === 'REJECTED' && product.rejectReason" class="reject-box">
                <strong>驳回原因：</strong>{{ product.rejectReason }}
              </div>

              <div class="meta-box">
                <div class="meta-row"><span>卖家</span><strong>{{ product.sellerName }}</strong></div>
                <div class="meta-row"><span>分类</span><strong>{{ product.categoryName }}</strong></div>
                <div class="meta-row"><span>发布时间</span><strong>{{ formatTime(product.createdAt) }}</strong></div>
                <div class="meta-row"><span>最近更新</span><strong>{{ formatTime(product.updatedAt) }}</strong></div>
              </div>

              <div class="desc-block">
                <div class="desc-title">商品描述</div>
                <p class="desc-text">{{ product.description }}</p>
              </div>

              <!-- 操作区 -->
              <div class="action-row">
                <template v-if="!user">
                  <router-link :to="{ path: '/login', query: { redirect: `/product/${product.id}` } }" class="btn btn-primary btn-lg">登录后购买</router-link>
                </template>
                <template v-else-if="isOwner">
                  <router-link v-if="['ON_SALE', 'PENDING', 'REJECTED', 'OFF_SHELF'].includes(product.status)" :to="{ path: '/publish', query: { id: product.id } }" class="btn btn-lg">编辑商品</router-link>
                  <button v-if="product.status === 'ON_SALE'" class="btn btn-lg btn-danger" @click="doOffShelf">下架商品</button>
                  <button v-if="product.status === 'OFF_SHELF'" class="btn btn-lg btn-primary" @click="doOnShelf">重新上架</button>
                </template>
                <template v-else>
                  <button v-if="product.status === 'ON_SALE'" class="btn btn-primary btn-lg buy-btn" @click="showBuy = true">立即购买</button>
                  <span v-else-if="product.status === 'LOCKED'" class="hint-text">该商品已被其他同学下单锁定，等待卖家确认交易</span>
                  <span v-else-if="product.status === 'SOLD'" class="hint-text">该商品已售出</span>
                  <span v-else class="hint-text">该商品暂不可购买</span>
                </template>
              </div>
            </div>
          </div>
        </template>
      </div>
    </main>

    <!-- 购买确认弹窗 -->
    <div v-if="showBuy" class="modal-mask" @click.self="showBuy = false">
      <div class="modal">
        <div class="modal-title">确认下单</div>
        <p style="color: var(--text-secondary); line-height: 1.8">
          即将购买「{{ product.title }}」，价格 <strong class="price">{{ Number(product.price).toFixed(2) }}</strong>。<br />
          下单后商品将被锁定，等待卖家确认交易；卖家确认前你可以在“我的订单”中取消。
        </p>
        <div class="modal-footer">
          <button class="btn" @click="showBuy = false">再想想</button>
          <button class="btn btn-primary" :disabled="buying" @click="doBuy">{{ buying ? '提交中…' : '确认下单' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppHeader from '../components/AppHeader.vue'
import { getProduct, createOrder, offShelf, onShelf } from '../api/modules'
import { getUser } from '../utils/auth'
import { PRODUCT_STATUS, formatTime } from '../utils/format'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const loading = ref(true)
const errorMsg = ref('')
const msg = ref('')
const msgType = ref('success')
const showBuy = ref(false)
const buying = ref(false)
const user = ref(getUser())

const isOwner = computed(() => !!user.value && !!product.value && user.value.id === product.value.sellerId)
const statusInfo = computed(() => PRODUCT_STATUS[product.value.status] || { label: product.value.status, cls: 'badge-gray' })

async function load() {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await getProduct(route.params.id)
    product.value = res.data
  } catch (e) {
    errorMsg.value = e.message
    product.value = null
  } finally {
    loading.value = false
  }
}

function flash(text, type = 'success') {
  msg.value = text
  msgType.value = type
}

async function doBuy() {
  buying.value = true
  try {
    const res = await createOrder(product.value.id)
    showBuy.value = false
    flash(`下单成功！订单号：${res.data.orderNo}，请到“我的订单”查看或取消。`)
    await load()
  } catch (e) {
    showBuy.value = false
    flash(e.message, 'error')
  } finally {
    buying.value = false
  }
}

async function doOffShelf() {
  try {
    await offShelf(product.value.id)
    flash('商品已下架')
    await load()
  } catch (e) {
    flash(e.message, 'error')
  }
}

async function doOnShelf() {
  try {
    await onShelf(product.value.id)
    flash('商品已重新上架')
    await load()
  } catch (e) {
    flash(e.message, 'error')
  }
}

onMounted(load)
</script>

<style scoped>
.crumb { margin-bottom: 16px; font-size: 13px; color: var(--muted); }
.crumb a:hover { color: var(--primary); }
.detail-grid { display: grid; grid-template-columns: 1.05fr 1fr; gap: 24px; align-items: start; }
.cover-card { overflow: hidden; border-radius: 18px; background: #eef2ff; }
.cover-card img { width: 100%; aspect-ratio: 4 / 3; object-fit: cover; }
.info { padding: 26px 28px; }
.info-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; font-size: 12px; }
.title { font-size: 24px; line-height: 1.4; margin-bottom: 14px; }
.price-line { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.big-price { font-size: 32px; }
.reject-box { background: var(--danger-light); border: 1px solid #fecaca; color: var(--danger); padding: 10px 14px; border-radius: 10px; margin-bottom: 14px; font-size: 13px; }
.meta-box { background: #f9fafb; border-radius: 12px; padding: 6px 16px; margin-bottom: 18px; }
.meta-row { display: flex; justify-content: space-between; padding: 7px 0; font-size: 13px; color: var(--muted); border-bottom: 1px dashed #eceef2; }
.meta-row:last-child { border-bottom: none; }
.meta-row strong { color: var(--text); font-weight: 500; }
.desc-block { margin-bottom: 22px; }
.desc-title { font-weight: 600; margin-bottom: 8px; }
.desc-text { color: var(--text-secondary); white-space: pre-wrap; line-height: 1.8; }
.action-row { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.buy-btn { min-width: 160px; }
.hint-text { color: var(--muted); }
@media (max-width: 820px) { .detail-grid { grid-template-columns: 1fr; } }
</style>
