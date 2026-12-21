<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container">
        <!-- Hero -->
        <section class="hero">
          <div class="hero-text">
            <h1>校园闲置，好物低价流转</h1>
            <p>教材、数码、生活用品……让闲置遇见真正需要的同学，买卖之间安心又环保。</p>
          </div>
          <form class="hero-search" @submit.prevent="searchNow">
            <input class="input hero-input" v-model.trim="filters.keyword" placeholder="搜索商品名称、描述，例如： iPad、高数、台灯" />
            <button class="btn btn-primary hero-btn" type="submit">搜索</button>
          </form>
        </section>

        <!-- 筛选区 -->
        <section class="filter-card card">
          <div class="filter-row">
            <span class="filter-label">分类</span>
            <div class="category-list">
              <button class="cat-chip" :class="{ active: !filters.categoryId }" @click="selectCategory(null)">全部</button>
              <button
                v-for="c in categories"
                :key="c.id"
                class="cat-chip"
                :class="{ active: filters.categoryId === c.id }"
                @click="selectCategory(c.id)"
              >{{ c.name }}</button>
            </div>
          </div>

          <div class="filter-row lower">
            <div class="price-filter">
              <span class="filter-label">价格</span>
              <div class="price-inputs">
                <input class="input" type="number" min="0" v-model="filters.minPrice" placeholder="最低价" />
                <span class="dash">—</span>
                <input class="input" type="number" min="0" v-model="filters.maxPrice" placeholder="最高价" />
                <button class="btn btn-sm" @click="applyPrice">确定</button>
              </div>
            </div>
            <div class="sort-filter">
              <span class="filter-label">排序</span>
              <select class="select sort-select" v-model="filters.sort" @change="searchNow">
                <option value="newest">最新发布</option>
                <option value="priceAsc">价格从低到高</option>
                <option value="priceDesc">价格从高到低</option>
              </select>
              <button class="btn btn-sm btn-ghost" @click="resetFilters">重置筛选</button>
            </div>
          </div>
        </section>

        <!-- 结果栏 -->
        <div class="result-bar">
          <span>共找到 <strong>{{ total }}</strong> 件在售闲置</span>
          <span v-if="activeDesc" class="active-desc">{{ activeDesc }}</span>
        </div>

        <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>

        <div v-if="loading" class="empty">正在加载商品…</div>
        <div v-else-if="products.length === 0" class="empty">
          <div class="empty-icon">🔍</div>
          <div>没有找到符合条件的商品，换个关键词或筛选条件试试</div>
          <button class="btn btn-sm" style="margin-top: 14px" @click="resetFilters">清空筛选条件</button>
        </div>
        <div v-else class="product-grid">
          <ProductCard v-for="p in products" :key="p.id" :product="p" />
        </div>

        <Pager :page="page" :total-pages="totalPages" @change="goPage" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import AppHeader from '../components/AppHeader.vue'
import ProductCard from '../components/ProductCard.vue'
import Pager from '../components/Pager.vue'
import { getCategories, getProducts } from '../api/modules'

const categories = ref([])
const products = ref([])
const total = ref(0)
const totalPages = ref(1)
const page = ref(1)
const loading = ref(false)
const errorMsg = ref('')
const filters = reactive({ keyword: '', categoryId: null, minPrice: '', maxPrice: '', sort: 'newest' })

const activeDesc = computed(() => {
  const parts = []
  if (filters.keyword) parts.push(`关键词“${filters.keyword}”`)
  if (filters.categoryId) {
    const c = categories.value.find((x) => x.id === filters.categoryId)
    if (c) parts.push(`分类：${c.name}`)
  }
  if (filters.minPrice !== '' || filters.maxPrice !== '') parts.push(`价格 ${filters.minPrice || 0} ~ ${filters.maxPrice || '不限'}`)
  return parts.length ? '当前条件：' + parts.join(' · ') : ''
})

async function load() {
  loading.value = true
  errorMsg.value = ''
  try {
    const params = { page: page.value, size: 8, sort: filters.sort }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.categoryId) params.categoryId = filters.categoryId
    if (filters.minPrice !== '' && !Number.isNaN(Number(filters.minPrice))) params.minPrice = filters.minPrice
    if (filters.maxPrice !== '' && !Number.isNaN(Number(filters.maxPrice))) params.maxPrice = filters.maxPrice
    const res = await getProducts(params)
    products.value = res.data.content
    total.value = res.data.totalElements
    totalPages.value = res.data.totalPages
  } catch (e) {
    errorMsg.value = e.message
  } finally {
    loading.value = false
  }
}

function searchNow() {
  page.value = 1
  load()
}
function selectCategory(id) {
  filters.categoryId = id
  searchNow()
}
function applyPrice() {
  if (filters.minPrice !== '' && filters.maxPrice !== '' && Number(filters.minPrice) > Number(filters.maxPrice)) {
    errorMsg.value = '最低价不能高于最高价'
    return
  }
  searchNow()
}
function resetFilters() {
  filters.keyword = ''
  filters.categoryId = null
  filters.minPrice = ''
  filters.maxPrice = ''
  filters.sort = 'newest'
  searchNow()
}
function goPage(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (e) {
    /* 分类加载失败不影响商品列表 */
  }
  load()
})
</script>

<style scoped>
.hero {
  background: linear-gradient(120deg, #4338ca 0%, #4f46e5 50%, #6366f1 100%);
  border-radius: 20px; padding: 34px 38px; color: #fff; margin-bottom: 20px;
  display: flex; align-items: center; justify-content: space-between; gap: 30px; flex-wrap: wrap;
  position: relative; overflow: hidden;
}
.hero::after {
  content: ""; position: absolute; width: 260px; height: 260px; border-radius: 50%;
  background: rgba(255, 255, 255, 0.08); right: -60px; top: -100px;
}
.hero-text { position: relative; z-index: 1; }
.hero-text h1 { font-size: 28px; margin-bottom: 8px; letter-spacing: 0.5px; }
.hero-text p { color: rgba(255, 255, 255, 0.82); font-size: 14px; }
.hero-search { display: flex; gap: 10px; position: relative; z-index: 1; flex: 1; min-width: 320px; max-width: 440px; }
.hero-input { height: 46px; border-radius: 12px; border: none; font-size: 14px; box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1); }
.hero-btn { height: 46px; padding: 0 22px; border-radius: 12px; background: #fff; color: var(--primary); border: none; font-weight: 600; }
.hero-btn:hover { background: #eef2ff; color: var(--primary-dark); }

.filter-card { padding: 16px 20px; margin-bottom: 16px; }
.filter-row { display: flex; align-items: center; gap: 14px; }
.filter-row.lower { margin-top: 12px; padding-top: 12px; border-top: 1px dashed var(--border); flex-wrap: wrap; gap: 18px; }
.filter-label { color: var(--muted); font-size: 13px; white-space: nowrap; }
.category-list { display: flex; gap: 8px; flex-wrap: wrap; }
.cat-chip {
  border: 1px solid var(--border); background: #fff; border-radius: 999px; padding: 5px 16px;
  cursor: pointer; color: var(--text-secondary); font-size: 13px; transition: all 0.15s;
}
.cat-chip:hover { border-color: #a5b4fc; color: var(--primary); }
.cat-chip.active { background: var(--primary); color: #fff; border-color: var(--primary); font-weight: 600; }
.price-filter, .sort-filter { display: flex; align-items: center; gap: 10px; }
.price-inputs { display: flex; align-items: center; gap: 6px; }
.price-inputs .input { width: 96px; height: 34px; padding: 4px 10px; border-radius: 8px; }
.dash { color: var(--muted); }
.sort-select { width: 150px; height: 34px; padding: 4px 10px; border-radius: 8px; }

.result-bar { display: flex; align-items: center; gap: 12px; color: var(--muted); margin: 4px 2px 14px; font-size: 13px; }
.result-bar strong { color: var(--primary); font-size: 15px; }
.active-desc { background: var(--primary-light); color: var(--primary); padding: 2px 10px; border-radius: 999px; }

.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 18px; }
@media (max-width: 1000px) { .product-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 720px) { .product-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; } .hero { padding: 24px 20px; } }
</style>
