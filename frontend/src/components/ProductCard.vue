<template>
  <router-link :to="`/product/${product.id}`" class="pcard">
    <div class="pcard-cover">
      <img :src="product.coverImage || ''" :alt="product.title" loading="lazy" />
      <span v-if="product.status && product.status !== 'ON_SALE'" class="pcard-status" :class="statusCls">
        {{ statusLabel }}
      </span>
    </div>
    <div class="pcard-body">
      <h3 class="pcard-title">{{ product.title }}</h3>
      <div class="pcard-price-row">
        <span class="price pcard-price">{{ Number(product.price).toFixed(2) }}</span>
        <span class="tag">{{ product.categoryName }}</span>
      </div>
      <div class="pcard-meta">
        <span class="seller"><i class="dot"></i>{{ product.sellerName }}</span>
        <span>{{ fromNow(product.createdAt) }}</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { computed } from 'vue'
import { PRODUCT_STATUS, fromNow } from '../utils/format'

const props = defineProps({ product: { type: Object, required: true } })
const statusLabel = computed(() => (PRODUCT_STATUS[props.product.status] || {}).label || props.product.status)
const statusCls = computed(() => (PRODUCT_STATUS[props.product.status] || {}).cls || 'badge-gray')
</script>

<style scoped>
.pcard {
  display: flex; flex-direction: column; overflow: hidden;
  background: #fff; border: 1px solid var(--border); border-radius: 14px;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}
.pcard:hover { transform: translateY(-3px); box-shadow: 0 12px 26px rgba(17, 24, 39, 0.1); border-color: #c7d2fe; }
.pcard-cover { position: relative; aspect-ratio: 4 / 3; background: #eef2ff; overflow: hidden; }
.pcard-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s ease; }
.pcard:hover .pcard-cover img { transform: scale(1.03); }
.pcard-status { position: absolute; top: 10px; left: 10px; }
.pcard-body { padding: 12px 14px 14px; display: flex; flex-direction: column; gap: 8px; flex: 1; }
.pcard-title {
  font-size: 15px; font-weight: 600; line-height: 1.45; color: #111827;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
  min-height: 43px;
}
.pcard-price-row { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.pcard-price { font-size: 20px; }
.pcard-meta { display: flex; align-items: center; justify-content: space-between; color: var(--muted); font-size: 12px; margin-top: auto; }
.seller { display: inline-flex; align-items: center; gap: 5px; }
.dot { width: 7px; height: 7px; border-radius: 50%; background: #a5b4fc; display: inline-block; }
</style>
