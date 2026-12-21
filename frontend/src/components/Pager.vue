<template>
  <div v-if="totalPages > 1" class="pager">
    <button class="btn btn-sm" :disabled="page <= 1" @click="go(page - 1)">上一页</button>
    <button
      v-for="p in pages"
      :key="p"
      class="btn btn-sm page-btn"
      :class="{ active: p === page }"
      @click="go(p)"
    >{{ p }}</button>
    <button class="btn btn-sm" :disabled="page >= totalPages" @click="go(page + 1)">下一页</button>
    <span class="pager-info">第 {{ page }} / {{ totalPages }} 页</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  totalPages: { type: Number, default: 1 }
})
const emit = defineEmits(['change'])

const pages = computed(() => {
  const list = []
  for (let i = 1; i <= props.totalPages; i++) list.push(i)
  return list
})

function go(p) {
  if (p < 1 || p > props.totalPages || p === props.page) return
  emit('change', p)
}
</script>

<style scoped>
.pager { display: flex; align-items: center; justify-content: center; gap: 6px; margin-top: 26px; }
.page-btn { min-width: 34px; padding: 0 10px; }
.page-btn.active { background: var(--primary); color: #fff; border-color: var(--primary); }
.pager-info { margin-left: 10px; color: var(--muted); font-size: 13px; }
</style>
