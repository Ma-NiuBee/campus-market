<template>
  <div>
    <div class="card audit-card">
      <div class="audit-head">
        <div class="status-tabs">
          <button
            v-for="s in statusTabs"
            :key="s.value"
            class="status-tab"
            :class="{ active: query.status === s.value }"
            @click="setStatus(s.value)"
          >{{ s.label }}</button>
        </div>
        <button class="btn btn-sm" @click="exportCsv">⬇ 导出商品 CSV</button>
      </div>

      <div class="search-row">
        <input class="input search-input" v-model.trim="query.keyword" placeholder="按商品标题 / 描述关键词搜索" @keyup.enter="searchNow" />
        <button class="btn btn-sm btn-primary" @click="searchNow">查询</button>
        <span class="muted total-info">共 {{ total }} 条记录</span>
      </div>

      <div v-if="msg" class="alert" :class="msgType === 'error' ? 'alert-error' : 'alert-success'">{{ msg }}</div>
      <div v-if="loading" class="empty">正在加载…</div>
      <div v-else-if="list.length === 0" class="empty">
        <div class="empty-icon">✅</div>
        <div>当前筛选条件下没有商品</div>
      </div>
      <div v-else class="table-scroll">
        <table class="table">
          <thead>
            <tr>
              <th style="width: 72px">图片</th>
              <th>商品信息</th>
              <th style="width: 86px">卖家</th>
              <th>价格</th>
              <th>状态</th>
              <th>发布时间</th>
              <th style="width: 190px">审核操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="p in list" :key="p.id">
              <td><img class="thumb" :src="p.coverImage" :alt="p.title" /></td>
              <td>
                <router-link :to="`/product/${p.id}`" class="p-title">{{ p.title }}</router-link>
                <div class="muted desc-line">{{ p.description }}</div>
                <div class="muted small">#{{ p.id }} · {{ p.categoryName }}</div>
              </td>
              <td class="nowrap">{{ p.sellerName }}</td>
              <td class="price">{{ Number(p.price).toFixed(2) }}</td>
              <td>
                <span class="badge" :class="statusOf(p.status).cls">{{ statusOf(p.status).label }}</span>
                <div v-if="p.status === 'REJECTED' && p.rejectReason" class="reject-line">原因：{{ p.rejectReason }}</div>
              </td>
              <td class="muted small nowrap">{{ formatTime(p.createdAt) }}</td>
              <td>
                <div class="row-actions" v-if="p.status === 'PENDING'">
                  <button class="btn btn-sm btn-primary" :disabled="busyId === p.id" @click="approve(p)">通过</button>
                  <button class="btn btn-sm btn-danger" :disabled="busyId === p.id" @click="openReject(p)">驳回</button>
                </div>
                <span v-else class="muted small">—</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <Pager :page="query.page" :total-pages="totalPages" @change="goPage" />
    </div>

    <!-- 驳回弹窗 -->
    <div v-if="rejectTarget" class="modal-mask" @click.self="rejectTarget = null">
      <div class="modal">
        <div class="modal-title">驳回商品</div>
        <p class="muted" style="font-size: 13px; margin-bottom: 12px">
          「{{ rejectTarget.title }}」将被标记为“已驳回”，卖家可修改后重新提交审核。
        </p>
        <div class="field">
          <label class="field-label">驳回原因 <span style="color: var(--danger)">*</span></label>
          <textarea class="textarea" v-model="rejectReason" maxlength="200" placeholder="请填写具体原因，例如：图片模糊、描述不完整、价格明显异常…"></textarea>
          <div v-if="rejectError" class="field-error">{{ rejectError }}</div>
        </div>
        <div class="quick-reasons">
          <button v-for="r in quickReasons" :key="r" class="demo-btn" type="button" @click="rejectReason = r">{{ r }}</button>
        </div>
        <div class="modal-footer">
          <button class="btn" @click="rejectTarget = null">取消</button>
          <button class="btn btn-danger" :disabled="busyId === rejectTarget.id" @click="doReject">确认驳回</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import Pager from '../../components/Pager.vue'
import { adminGetProducts, adminApprove, adminReject, adminExportProducts } from '../../api/modules'
import { PRODUCT_STATUS, formatTime } from '../../utils/format'

const statusTabs = [
  { value: 'PENDING', label: '待审核' },
  { value: '', label: '全部' },
  { value: 'ON_SALE', label: '在售' },
  { value: 'REJECTED', label: '已驳回' },
  { value: 'OFF_SHELF', label: '已下架' },
  { value: 'LOCKED', label: '交易中' },
  { value: 'SOLD', label: '已售出' }
]
const quickReasons = ['图片不清晰，请上传实物图', '商品描述过于简单，请补充成色与使用情况', '价格明显异常，请核实后重新提交']

const query = reactive({ status: 'PENDING', keyword: '', page: 1, size: 10 })
const list = ref([])
const total = ref(0)
const totalPages = ref(1)
const loading = ref(true)
const busyId = ref(null)
const msg = ref('')
const msgType = ref('success')
const rejectTarget = ref(null)
const rejectReason = ref('')
const rejectError = ref('')

const statusOf = (s) => PRODUCT_STATUS[s] || { label: s, cls: 'badge-gray' }

function flash(text, type = 'success') {
  msg.value = text
  msgType.value = type
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status) params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const res = await adminGetProducts(params)
    list.value = res.data.content
    total.value = res.data.totalElements
    totalPages.value = res.data.totalPages
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    loading.value = false
  }
}

function setStatus(s) {
  query.status = s
  query.page = 1
  msg.value = ''
  load()
}
function searchNow() {
  query.page = 1
  load()
}
function goPage(p) {
  query.page = p
  load()
}

async function approve(p) {
  busyId.value = p.id
  msg.value = ''
  try {
    await adminApprove(p.id)
    flash(`「${p.title}」审核通过，已上架`)
    await load()
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    busyId.value = null
  }
}

function openReject(p) {
  rejectTarget.value = p
  rejectReason.value = ''
  rejectError.value = ''
}

async function doReject() {
  if (!rejectReason.value.trim()) {
    rejectError.value = '请填写驳回原因'
    return
  }
  busyId.value = rejectTarget.value.id
  try {
    await adminReject(rejectTarget.value.id, rejectReason.value.trim())
    flash(`「${rejectTarget.value.title}」已驳回，已通知卖家修改`)
    rejectTarget.value = null
    await load()
  } catch (e) {
    rejectError.value = e.message
  } finally {
    busyId.value = null
  }
}

async function exportCsv() {
  try {
    const blob = await adminExportProducts()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'products.csv'
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
    flash('商品数据已导出为 products.csv（UTF-8 带 BOM，可直接用 Excel 打开）')
  } catch (e) {
    flash(e.message, 'error')
  }
}

onMounted(load)
</script>

<style scoped>
.audit-card { padding: 18px 20px 20px; }
.audit-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; margin-bottom: 14px; }
.status-tabs { display: flex; gap: 6px; flex-wrap: wrap; }
.status-tab {
  border: 1px solid var(--border); background: #fff; border-radius: 999px; padding: 5px 14px;
  cursor: pointer; font-size: 13px; color: var(--text-secondary);
}
.status-tab.active { background: var(--primary); color: #fff; border-color: var(--primary); font-weight: 600; }
.search-row { display: flex; align-items: center; gap: 10px; margin-bottom: 14px; }
.search-input { max-width: 320px; height: 34px; }
.total-info { font-size: 12px; margin-left: auto; }
.table-scroll { overflow-x: auto; }
.p-title { font-weight: 600; color: #111827; }
.p-title:hover { color: var(--primary); }
.desc-line { font-size: 12px; max-width: 320px; display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }
.small { font-size: 12px; }
.nowrap { white-space: nowrap; }
.reject-line { font-size: 12px; color: var(--danger); max-width: 180px; margin-top: 2px; }
.quick-reasons { display: flex; gap: 6px; flex-wrap: wrap; margin-top: -8px; }
.demo-btn {
  border: 1px solid var(--border); background: #fafafa; border-radius: 8px; padding: 4px 9px;
  font-size: 12px; color: var(--text-secondary); cursor: pointer;
}
.demo-btn:hover { border-color: var(--primary); color: var(--primary); background: var(--primary-light); }
</style>
