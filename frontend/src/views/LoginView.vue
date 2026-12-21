<template>
  <div class="auth-page">
    <section class="auth-brand">
      <div class="brand-top">
        <span class="brand-logo">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 9l9-5 9 5-9 5-9-5z" /><path d="M3 9v6l9 5 9-5V9" /><path d="M12 14v6" />
          </svg>
        </span>
        <span>校园二手交易平台</span>
      </div>
      <div class="brand-main">
        <h1>让每一件闲置<br />都遇见对的同学</h1>
        <p>前端 Vue 3 + Vite + Axios，后端 Spring Boot + MySQL 前后端分离实践</p>
        <ul class="features">
          <li><i>✓</i>发布闲置、图片上传、等待管理员审核后上架</li>
          <li><i>✓</i>关键词、分类、价格区间、多种排序组合检索</li>
          <li><i>✓</i>下单锁定库存，卖家确认完成交易，支持取消</li>
          <li><i>✓</i>管理员审核、用户管理、ECharts 数据看板</li>
        </ul>
      </div>
      <div class="brand-foot">实验五 · 校园二手交易平台 · 2026</div>
    </section>

    <section class="auth-form-wrap">
      <div class="auth-card">
        <h2>欢迎登录</h2>
        <p class="auth-sub">请使用用户名与密码登录校园二手交易平台</p>

        <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>

        <form @submit.prevent="handleSubmit">
          <div class="field">
            <label class="field-label">用户名</label>
            <input class="input auth-input" v-model.trim="form.username" placeholder="请输入用户名" autocomplete="username" />
            <div v-if="errors.username" class="field-error">{{ errors.username }}</div>
          </div>
          <div class="field">
            <label class="field-label">密码</label>
            <input class="input auth-input" v-model="form.password" type="password" placeholder="请输入登录密码" autocomplete="current-password" />
            <div v-if="errors.password" class="field-error">{{ errors.password }}</div>
          </div>
          <button class="btn btn-primary btn-lg btn-block" type="submit" :disabled="loading">
            {{ loading ? '登录中…' : '登 录' }}
          </button>
        </form>

        <div class="demo-accounts">
          <div class="demo-title">演示账号（点击一键填入）</div>
          <div class="demo-btns">
            <button type="button" class="demo-btn" @click="fill('xiaolin', '123456')">买家 xiaolin</button>
            <button type="button" class="demo-btn" @click="fill('xiaomei', '123456')">卖家 xiaomei</button>
            <button type="button" class="demo-btn" @click="fill('admin', 'admin123')">管理员 admin</button>
          </div>
        </div>

        <p class="auth-switch">还没有账号？<router-link to="/register">立即注册</router-link></p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '../api/modules'
import { setAuth } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const form = reactive({ username: '', password: '' })
const errors = reactive({ username: '', password: '' })
const errorMsg = ref('')
const loading = ref(false)
if (typeof route.query.username === 'string') form.username = route.query.username

function fill(username, password) {
  form.username = username
  form.password = password
  errors.username = ''
  errors.password = ''
  errorMsg.value = ''
}

async function handleSubmit() {
  errors.username = form.username ? '' : '请输入用户名'
  errors.password = form.password ? '' : '请输入密码'
  errorMsg.value = ''
  if (errors.username || errors.password) return
  loading.value = true
  try {
    const res = await login({ username: form.username, password: form.password })
    setAuth(res.data.token, res.data.user)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/home'
    router.push(redirect)
  } catch (e) {
    errorMsg.value = e.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; background: #f5f6fb; }
.auth-brand {
  width: 44%;
  background: linear-gradient(160deg, #312e81 0%, #4338ca 48%, #6366f1 100%);
  color: #fff; padding: 44px 54px; display: flex; flex-direction: column; position: relative; overflow: hidden;
}
.auth-brand::after {
  content: ""; position: absolute; width: 420px; height: 420px; border-radius: 50%;
  border: 60px solid rgba(255, 255, 255, 0.06); right: -140px; top: -120px;
}
.auth-brand::before {
  content: ""; position: absolute; width: 300px; height: 300px; border-radius: 50%;
  background: rgba(255, 255, 255, 0.05); left: -80px; bottom: -100px;
}
.brand-top { display: flex; align-items: center; gap: 10px; font-size: 16px; font-weight: 600; z-index: 1; }
.brand-logo {
  width: 38px; height: 38px; border-radius: 11px; background: rgba(255, 255, 255, 0.16);
  display: flex; align-items: center; justify-content: center;
}
.brand-main { margin: auto 0; z-index: 1; }
.brand-main h1 { font-size: 40px; line-height: 1.32; letter-spacing: 1px; margin-bottom: 16px; }
.brand-main p { color: rgba(255, 255, 255, 0.78); font-size: 15px; margin-bottom: 28px; }
.features li { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; color: rgba(255, 255, 255, 0.92); font-size: 14px; }
.features i {
  width: 20px; height: 20px; border-radius: 50%; background: rgba(255, 255, 255, 0.2);
  font-style: normal; font-size: 12px; display: inline-flex; align-items: center; justify-content: center; flex: none;
}
.brand-foot { color: rgba(255, 255, 255, 0.6); font-size: 13px; z-index: 1; }
.auth-form-wrap { flex: 1; display: flex; align-items: center; justify-content: center; padding: 40px 24px; }
.auth-card { width: 100%; max-width: 420px; background: #fff; border-radius: 20px; padding: 38px 36px 30px; box-shadow: 0 12px 40px rgba(30, 41, 120, 0.1); }
.auth-card h2 { font-size: 26px; margin-bottom: 6px; }
.auth-sub { color: var(--muted); margin-bottom: 24px; }
.auth-input { padding: 11px 14px; font-size: 15px; }
.demo-accounts { margin-top: 22px; padding-top: 18px; border-top: 1px dashed var(--border); }
.demo-title { font-size: 12px; color: var(--muted); margin-bottom: 10px; }
.demo-btns { display: flex; gap: 8px; flex-wrap: wrap; }
.demo-btn {
  border: 1px solid var(--border); background: #fafafa; border-radius: 8px; padding: 5px 10px;
  font-size: 12px; color: var(--text-secondary); cursor: pointer; transition: all 0.15s;
}
.demo-btn:hover { border-color: var(--primary); color: var(--primary); background: var(--primary-light); }
.auth-switch { text-align: center; margin-top: 20px; color: var(--muted); font-size: 13px; }
.auth-switch a { color: var(--primary); font-weight: 600; }
@media (max-width: 900px) {
  .auth-brand { display: none; }
}
</style>
