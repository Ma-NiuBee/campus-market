<template>
  <div class="card users-card">
    <div class="users-head">
      <div class="search-row">
        <input class="input search-input" v-model.trim="query.keyword" placeholder="按用户名 / 昵称搜索" @keyup.enter="searchNow" />
        <button class="btn btn-sm btn-primary" @click="searchNow">查询</button>
        <button class="btn btn-sm btn-ghost" @click="reset">重置</button>
      </div>
      <span class="muted small">共 {{ total }} 个用户</span>
    </div>

    <div v-if="msg" class="alert" :class="msgType === 'error' ? 'alert-error' : 'alert-success'">{{ msg }}</div>
    <div v-if="loading" class="empty">正在加载…</div>
    <div v-else-if="list.length === 0" class="empty">没有匹配的用户</div>
    <div v-else class="table-scroll">
      <table class="table">
        <thead>
          <tr>
            <th style="width: 64px">ID</th>
            <th>用户名</th>
            <th>昵称</th>
            <th>手机号</th>
            <th>角色</th>
            <th>状态</th>
            <th>注册时间</th>
            <th style="width: 130px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in list" :key="u.id">
            <td class="muted">#{{ u.id }}</td>
            <td><strong>{{ u.username }}</strong></td>
            <td>{{ u.nickname }}</td>
            <td>{{ u.phone || '—' }}</td>
            <td>
              <span class="badge" :class="u.role === 'ADMIN' ? 'badge-blue' : 'badge-gray'">{{ u.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
            </td>
            <td>
              <span class="badge" :class="u.enabled ? 'badge-green' : 'badge-red'">{{ u.enabled ? '正常' : '已禁用' }}</span>
            </td>
            <td class="muted small nowrap">{{ formatTime(u.createdAt) }}</td>
            <td>
              <button
                v-if="u.role !== 'ADMIN'"
                class="btn btn-sm"
                :class="u.enabled ? 'btn-danger' : 'btn-primary'"
                :disabled="busyId === u.id"
                @click="toggle(u)"
              >{{ u.enabled ? '禁用账号' : '启用账号' }}</button>
              <span v-else class="muted small">不可操作</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pager :page="query.page" :total-pages="totalPages" @change="goPage" />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import Pager from '../../components/Pager.vue'
import { adminGetUsers, adminToggleUser } from '../../api/modules'
import { formatTime } from '../../utils/format'

const query = reactive({ keyword: '', page: 1, size: 10 })
const list = ref([])
const total = ref(0)
const totalPages = ref(1)
const loading = ref(true)
const busyId = ref(null)
const msg = ref('')
const msgType = ref('success')

function flash(text, type = 'success') {
  msg.value = text
  msgType.value = type
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    const res = await adminGetUsers(params)
    list.value = res.data.content
    total.value = res.data.totalElements
    totalPages.value = res.data.totalPages
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    loading.value = false
  }
}

function searchNow() {
  query.page = 1
  load()
}
function reset() {
  query.keyword = ''
  query.page = 1
  load()
}
function goPage(p) {
  query.page = p
  load()
}

async function toggle(u) {
  busyId.value = u.id
  msg.value = ''
  try {
    const res = await adminToggleUser(u.id)
    flash(`已将用户「${u.username}」${res.data.enabled ? '启用' : '禁用'}`)
    await load()
  } catch (e) {
    flash(e.message, 'error')
  } finally {
    busyId.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.users-card { padding: 18px 20px 20px; }
.users-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; gap: 12px; }
.search-row { display: flex; align-items: center; gap: 10px; }
.search-input { width: 280px; height: 34px; }
.table-scroll { overflow-x: auto; }
.small { font-size: 12px; }
.nowrap { white-space: nowrap; }
</style>
