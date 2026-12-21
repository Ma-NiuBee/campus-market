<template>
  <header class="header">
    <div class="container header-inner">
      <router-link to="/home" class="brand">
        <span class="brand-logo">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 9l9-5 9 5-9 5-9-5z" />
            <path d="M3 9v6l9 5 9-5V9" />
            <path d="M12 14v6" />
          </svg>
        </span>
        <span class="brand-text">
          <strong>校园二手交易平台</strong>
          <small>校园闲置 · 安心流转</small>
        </span>
      </router-link>

      <nav class="nav">
        <router-link to="/home" class="nav-link">首页</router-link>
        <router-link to="/publish" class="nav-link">发布闲置</router-link>
        <router-link to="/my-products" class="nav-link">我的发布</router-link>
        <router-link to="/my-orders" class="nav-link">我的订单</router-link>
        <router-link v-if="isAdminUser" to="/admin/products" class="nav-link nav-admin">管理后台</router-link>
      </nav>

      <div class="user-area">
        <template v-if="user">
          <span class="avatar">{{ (user.nickname || user.username || '?').slice(0, 1) }}</span>
          <span class="user-info">
            <strong>{{ user.nickname }}</strong>
            <small>{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</small>
          </span>
          <button class="btn btn-sm" @click="logout">退出登录</button>
        </template>
        <template v-else>
          <router-link to="/login" class="btn btn-sm">登录</router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getUser, clearAuth, isAdmin } from '../utils/auth'

const router = useRouter()
const user = ref(getUser())
const isAdminUser = computed(() => isAdmin())

function logout() {
  clearAuth()
  user.value = null
  router.push('/login')
}
</script>

<style scoped>
.header {
  height: 68px;
  background: #fff;
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 20;
}
.header-inner { height: 68px; display: flex; align-items: center; gap: 28px; }
.brand { display: flex; align-items: center; gap: 10px; }
.brand-logo {
  width: 38px; height: 38px; border-radius: 11px;
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: #fff; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 10px rgba(79, 70, 229, 0.3);
}
.brand-text { display: flex; flex-direction: column; line-height: 1.25; }
.brand-text strong { font-size: 16px; }
.brand-text small { color: var(--muted); font-size: 11px; }
.nav { display: flex; align-items: center; gap: 4px; margin-left: 8px; flex: 1; }
.nav-link {
  padding: 8px 14px; border-radius: 9px; color: var(--text-secondary);
  font-weight: 500; transition: all 0.15s;
}
.nav-link:hover { background: var(--primary-light); color: var(--primary); }
.nav-link.router-link-active { background: var(--primary-light); color: var(--primary); font-weight: 600; }
.nav-admin { color: #7c3aed; }
.user-area { display: flex; align-items: center; gap: 10px; }
.avatar {
  width: 34px; height: 34px; border-radius: 50%;
  background: linear-gradient(135deg, #a5b4fc, #818cf8);
  color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 700;
}
.user-info { display: flex; flex-direction: column; line-height: 1.25; margin-right: 4px; }
.user-info strong { font-size: 13px; }
.user-info small { font-size: 11px; color: var(--muted); }
@media (max-width: 900px) {
  .brand-text small { display: none; }
  .nav-link { padding: 8px 8px; font-size: 13px; }
  .user-info { display: none; }
}
</style>
