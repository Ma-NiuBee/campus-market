<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container">
        <div class="admin-banner">
          <div>
            <h2>管理后台</h2>
            <p>商品审核 · 用户管理 · 数据看板（仅 ADMIN 角色可访问，前端路由守卫 + 后端拦截器双重校验）</p>
          </div>
          <span class="admin-badge">ADMIN</span>
        </div>

        <div class="admin-layout">
          <aside class="admin-nav card">
            <router-link to="/admin/products" class="admin-link">
              <span class="nav-ico">📋</span>商品审核
            </router-link>
            <router-link to="/admin/users" class="admin-link">
              <span class="nav-ico">👥</span>用户管理
            </router-link>
            <router-link to="/admin/stats" class="admin-link">
              <span class="nav-ico">📊</span>数据看板
            </router-link>
          </aside>
          <section class="admin-main">
            <router-view />
          </section>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import AppHeader from '../../components/AppHeader.vue'
</script>

<style scoped>
.admin-banner {
  background: linear-gradient(120deg, #312e81, #4f46e5); color: #fff; border-radius: 16px;
  padding: 22px 26px; margin-bottom: 18px; display: flex; align-items: center; justify-content: space-between;
}
.admin-banner h2 { font-size: 22px; margin-bottom: 4px; }
.admin-banner p { color: rgba(255, 255, 255, 0.8); font-size: 13px; }
.admin-badge { background: rgba(255, 255, 255, 0.2); border-radius: 999px; padding: 4px 14px; font-weight: 700; letter-spacing: 1px; }
.admin-layout { display: grid; grid-template-columns: 200px 1fr; gap: 18px; align-items: start; }
.admin-nav { padding: 10px; display: flex; flex-direction: column; gap: 4px; position: sticky; top: 84px; }
.admin-link {
  display: flex; align-items: center; gap: 10px; padding: 10px 14px; border-radius: 10px;
  color: var(--text-secondary); font-weight: 500; transition: all 0.15s;
}
.admin-link:hover { background: var(--primary-light); color: var(--primary); }
.admin-link.router-link-active { background: var(--primary); color: #fff; font-weight: 600; }
.nav-ico { font-size: 15px; }
.admin-main { min-width: 0; }
@media (max-width: 820px) { .admin-layout { grid-template-columns: 1fr; } .admin-nav { flex-direction: row; position: static; } }
</style>
