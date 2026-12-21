<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container">
        <div class="head-row">
          <div>
            <h2 class="section-title">我的发布</h2>
            <p class="muted">共 {{ list.length }} 件商品：待审核 {{ count('PENDING') }} 件，在售 {{ count('ON_SALE') }} 件</p>
          </div>
          <router-link to="/publish" class="btn btn-primary">＋ 发布新商品</router-link>
        </div>

        <div v-if="msg" class="alert" :class="msgType === 'error' ? 'alert-error' : 'alert-success'">{{ msg }}</div>
        <div v-if="loading" class="empty">正在加载…</div>
        <div v-else-if="list.length === 0" class="empty">
          <div class="empty-icon">📦</div>
          <div>你还没有发布过商品</div>
          <router-link to="/publish" class="btn btn-primary btn-sm" style="margin-top: 14px">去发布第一件闲置</router-link>
        </div>

        <div v-else class="card table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th style="width: 72px">图片</th>
                <th>商品</th>
                <th>分类</th>
                <th>价格</th>
                <th>状态</th>
                <th>发布时间</th>
                <th style="width: 210px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="p in list" :key="p.id">
                <td><img class="thumb" :src="p.coverImage" :alt="p.title" /></td>
                <td>
                  <router-link :to="`/product/${p.id}`" class="p-title">{{ p.title }}</router-link>
                  <div v-if="p.status === 'REJECTED' && p.rejectReason" class="reject-reason">驳回原因：{{ p.rejectReason }}</div>
                </td>
                <td><span class="tag">{{ p.categoryName }}</span></td>
                <td class="price">{{ Number(p.price).toFixed(2) }}</td>
                <td><span class="badge" :class="statusOf(p.status).cls">{{ statusOf(p.status).label }}</span></td>
                <td class="muted nowrap">{{ formatTime(p.createdAt) }}</td>
                <td>
                  <div class="row-actions">
                    <router-link
                      v-if="['ON_SALE', 'PENDING', 'REJECTED', 'OFF_SHELF'].includes(p.status)"
                      :to="{ path: '/publish', query: { id: p.id } }"
                      class="btn btn-sm"
                    >编辑</router-link>
                    <button v-if="p.status === 'ON_SALE'" class="btn btn-sm btn-danger" @click="doOff(p)">下架</button>
                    <button v-if="p.status === 'OFF_SHELF'" class="btn btn-sm btn-primary" @click="doOn(p)">重新上架</button>
                    <span v-if="p.status === 'LOCKED'" class="muted small">买家下单锁定中</span>
                    <span v-if="p.status === 'SOLD'" class="muted small">交易已完成</span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AppHeader from '../components/AppHeader.vue'
import { getMyProducts, offShelf, onShelf } from '../api/modules'
import { PRODUCT_STATUS, formatTime } from '../utils/format'

const list = ref([])
const loading = ref(true)
const msg = ref('')
const msgType = ref('success')

const statusOf = (s) => PRODUCT_STATUS[s] || { label: s, cls: 'badge-gray' }
const count = (s) => list.value.filter((p) => p.status === s).length

function flash(text, type = 'success') {
  msg.value = text
  msgType.value = type
}

async function load() {
  loading.value = true
  try {
    const res = await getMyProducts()
    list.value = res.data
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    loading.value = false
  }
}

async function doOff(p) {
  try {
    await offShelf(p.id)
    flash(`「${p.title}」已下架`)
    await load()
  } catch (e) {
    flash(e.message, 'error')
  }
}

async function doOn(p) {
  try {
    await onShelf(p.id)
    flash(`「${p.title}」已重新上架`)
    await load()
  } catch (e) {
    flash(e.message, 'error')
  }
}

onMounted(load)
</script>

<style scoped>
.head-row { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 18px; gap: 14px; }
.table-wrap { overflow-x: auto; }
.p-title { font-weight: 600; color: #111827; }
.p-title:hover { color: var(--primary); }
.reject-reason { color: var(--danger); font-size: 12px; margin-top: 3px; }
.nowrap { white-space: nowrap; }
.small { font-size: 12px; }
</style>
