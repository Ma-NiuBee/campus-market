<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container">
        <h2 class="section-title">我的订单</h2>
        <div class="tabs">
          <button class="tab-btn" :class="{ active: tab === 'bought' }" @click="switchTab('bought')">
            我买到的 <span class="tab-count">{{ bought.length }}</span>
          </button>
          <button class="tab-btn" :class="{ active: tab === 'sold' }" @click="switchTab('sold')">
            我卖出的 <span class="tab-count">{{ sold.length }}</span>
          </button>
        </div>

        <div v-if="msg" class="alert" :class="msgType === 'error' ? 'alert-error' : 'alert-success'">{{ msg }}</div>
        <div v-if="loading" class="empty">正在加载订单…</div>

        <template v-else>
          <div v-if="current.length === 0" class="empty">
            <div class="empty-icon">🧾</div>
            <div>{{ tab === 'bought' ? '你还没有购买过商品' : '你还没有卖出过商品' }}</div>
            <router-link v-if="tab === 'bought'" to="/home" class="btn btn-sm" style="margin-top: 14px">去逛逛</router-link>
          </div>

          <div v-else class="order-list">
            <div v-for="o in current" :key="o.id" class="order-card card">
              <div class="order-head">
                <span class="order-no">订单号：{{ o.orderNo }}</span>
                <span class="badge" :class="statusOf(o.status).cls">{{ statusOf(o.status).label }}</span>
              </div>
              <div class="order-body">
                <img class="order-img" :src="o.productImage" :alt="o.productTitle" />
                <div class="order-info">
                  <router-link :to="`/product/${o.productId}`" class="order-title">{{ o.productTitle }}</router-link>
                  <div class="order-meta muted">
                    <span>买家：{{ o.buyerName }}</span>
                    <span>卖家：{{ o.sellerName }}</span>
                    <span>下单时间：{{ formatTime(o.createdAt) }}</span>
                  </div>
                </div>
                <div class="order-price price">{{ Number(o.price).toFixed(2) }}</div>
              </div>
              <div class="order-foot">
                <div class="order-actions">
                  <template v-if="o.status === 'PENDING'">
                    <button v-if="tab === 'sold'" class="btn btn-sm btn-primary" @click="act(o, 'confirm')">确认完成交易</button>
                    <button class="btn btn-sm btn-danger" @click="act(o, 'cancel')">取消订单</button>
                  </template>
                  <span v-else-if="o.status === 'COMPLETED'" class="muted small">交易已完成</span>
                  <span v-else class="muted small">订单已取消，商品重新上架</span>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import AppHeader from '../components/AppHeader.vue'
import { getBoughtOrders, getSoldOrders, confirmOrder, cancelOrder } from '../api/modules'
import { ORDER_STATUS, formatTime } from '../utils/format'

const tab = ref('bought')
const bought = ref([])
const sold = ref([])
const loading = ref(true)
const msg = ref('')
const msgType = ref('success')

const current = computed(() => (tab.value === 'bought' ? bought.value : sold.value))
const statusOf = (s) => ORDER_STATUS[s] || { label: s, cls: 'badge-gray' }

function flash(text, type = 'success') {
  msg.value = text
  msgType.value = type
}

async function load() {
  loading.value = true
  try {
    const [b, s] = await Promise.all([getBoughtOrders(), getSoldOrders()])
    bought.value = b.data
    sold.value = s.data
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    loading.value = false
  }
}

function switchTab(t) {
  tab.value = t
  msg.value = ''
}

async function act(order, type) {
  msg.value = ''
  try {
    if (type === 'confirm') {
      await confirmOrder(order.id)
      flash(`订单 ${order.orderNo} 已确认完成，交易结束`)
    } else {
      await cancelOrder(order.id)
      flash(`订单 ${order.orderNo} 已取消，商品已重新上架`)
    }
    await load()
  } catch (e) {
    flash(e.message, 'error')
  }
}

onMounted(load)
</script>

<style scoped>
.tabs { display: flex; gap: 8px; margin-bottom: 18px; }
.tab-btn {
  border: 1px solid var(--border); background: #fff; border-radius: 10px; padding: 8px 18px;
  cursor: pointer; color: var(--text-secondary); font-weight: 500; transition: all 0.15s;
}
.tab-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; }
.tab-count { display: inline-block; margin-left: 4px; font-size: 12px; opacity: 0.85; }
.order-list { display: flex; flex-direction: column; gap: 14px; }
.order-card { overflow: hidden; }
.order-head { display: flex; align-items: center; justify-content: space-between; padding: 12px 18px; background: #f9fafb; border-bottom: 1px solid #eef0f4; }
.order-no { font-size: 12px; color: var(--muted); }
.order-body { display: flex; align-items: center; gap: 16px; padding: 16px 18px; }
.order-img { width: 88px; height: 66px; border-radius: 10px; object-fit: cover; background: #eef2ff; flex: none; }
.order-info { flex: 1; min-width: 0; }
.order-title { font-size: 15px; font-weight: 600; color: #111827; }
.order-title:hover { color: var(--primary); }
.order-meta { display: flex; gap: 18px; flex-wrap: wrap; font-size: 12px; margin-top: 6px; }
.order-price { font-size: 20px; white-space: nowrap; }
.order-foot { padding: 10px 18px 14px; border-top: 1px dashed var(--border); }
.order-actions { display: flex; gap: 8px; }
.small { font-size: 12px; }
</style>
