<template>
  <div class="reg-page">
    <div class="reg-card card">
      <div class="reg-head">
        <router-link to="/login" class="back-link">← 返回登录</router-link>
        <h2>创建账号</h2>
        <p class="muted">注册后即可发布闲置、下单购买与查看订单</p>
      </div>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="okMsg" class="alert alert-success">{{ okMsg }}</div>

      <form @submit.prevent="handleSubmit">
        <div class="form-row">
          <div class="field">
            <label class="field-label">用户名 <span class="req">*</span></label>
            <input class="input" v-model.trim="form.username" placeholder="3-20 位字母、数字或下划线" autocomplete="username" />
            <div v-if="errors.username" class="field-error">{{ errors.username }}</div>
          </div>
          <div class="field">
            <label class="field-label">昵称 <span class="req">*</span></label>
            <input class="input" v-model.trim="form.nickname" placeholder="展示给其他同学的名字" />
            <div v-if="errors.nickname" class="field-error">{{ errors.nickname }}</div>
          </div>
        </div>
        <div class="form-row">
          <div class="field">
            <label class="field-label">密码 <span class="req">*</span></label>
            <input class="input" v-model="form.password" type="password" placeholder="6-32 位密码" autocomplete="new-password" />
            <div v-if="errors.password" class="field-error">{{ errors.password }}</div>
          </div>
          <div class="field">
            <label class="field-label">确认密码 <span class="req">*</span></label>
            <input class="input" v-model="form.confirm" type="password" placeholder="再次输入密码" autocomplete="new-password" />
            <div v-if="errors.confirm" class="field-error">{{ errors.confirm }}</div>
          </div>
        </div>
        <div class="field">
          <label class="field-label">手机号（选填）</label>
          <input class="input" v-model.trim="form.phone" placeholder="用于交易联系，如 13800001111" />
        </div>
        <button class="btn btn-primary btn-lg btn-block" type="submit" :disabled="loading">
          {{ loading ? '提交中…' : '注 册' }}
        </button>
      </form>

      <p class="reg-foot muted">已有账号？<router-link to="/login">直接登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/modules'

const router = useRouter()
const form = reactive({ username: '', nickname: '', password: '', confirm: '', phone: '' })
const errors = reactive({ username: '', nickname: '', password: '', confirm: '' })
const errorMsg = ref('')
const okMsg = ref('')
const loading = ref(false)

function validate() {
  errors.username = /^[a-zA-Z0-9_]{3,20}$/.test(form.username) ? '' : '用户名须为 3-20 位字母、数字或下划线'
  errors.nickname = form.nickname ? '' : '请输入昵称'
  errors.password = form.password.length >= 6 && form.password.length <= 32 ? '' : '密码长度须为 6-32 位'
  errors.confirm = form.confirm === form.password ? '' : '两次输入的密码不一致'
  return !errors.username && !errors.nickname && !errors.password && !errors.confirm
}

async function handleSubmit() {
  errorMsg.value = ''
  okMsg.value = ''
  if (!validate()) return
  loading.value = true
  try {
    await register({ username: form.username, password: form.password, nickname: form.nickname, phone: form.phone })
    okMsg.value = '注册成功，即将跳转到登录页…'
    setTimeout(() => router.push({ path: '/login', query: { username: form.username } }), 900)
  } catch (e) {
    errorMsg.value = e.message || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reg-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 32px 16px; background: linear-gradient(160deg, #eef2ff 0%, #f5f6fb 55%); }
.reg-card { width: 100%; max-width: 560px; padding: 34px 36px 28px; border-radius: 20px; }
.reg-head { margin-bottom: 22px; }
.back-link { font-size: 13px; color: var(--muted); }
.back-link:hover { color: var(--primary); }
.reg-head h2 { font-size: 26px; margin: 12px 0 4px; }
.req { color: var(--danger); }
.reg-foot { text-align: center; margin-top: 18px; font-size: 13px; }
.reg-foot a { color: var(--primary); font-weight: 600; }
</style>
