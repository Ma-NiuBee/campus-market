<template>
  <div>
    <AppHeader />
    <main class="page">
      <div class="container narrow">
        <div class="page-head">
          <h2 class="section-title">{{ isEdit ? '编辑商品' : '发布闲置' }}</h2>
          <p class="muted">如实描述商品成色，上传清晰实物图，提交后由管理员审核，通过后自动上架。</p>
        </div>

        <div v-if="isEdit" class="alert alert-warn">修改已上架/被驳回的商品后，商品会重新进入“待审核”状态，需要管理员再次审核。</div>
        <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
        <div v-if="okMsg" class="alert alert-success">{{ okMsg }}</div>

        <form class="card publish-card" @submit.prevent="handleSubmit">
          <div class="field">
            <label class="field-label">商品标题 <span class="req">*</span></label>
            <input class="input" v-model.trim="form.title" maxlength="100" placeholder="例如：iPad Air 5 64G 蓝色 九成新" />
            <div v-if="errors.title" class="field-error">{{ errors.title }}</div>
          </div>

          <div class="form-row">
            <div class="field">
              <label class="field-label">商品分类 <span class="req">*</span></label>
              <select class="select" v-model="form.categoryId">
                <option :value="null" disabled>请选择分类</option>
                <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
              <div v-if="errors.categoryId" class="field-error">{{ errors.categoryId }}</div>
            </div>
            <div class="field">
              <label class="field-label">转让价格（元） <span class="req">*</span></label>
              <input class="input" v-model="form.price" type="number" min="0.01" step="0.01" placeholder="例如：99.00" />
              <div v-if="errors.price" class="field-error">{{ errors.price }}</div>
            </div>
          </div>

          <div class="field">
            <label class="field-label">商品描述 <span class="req">*</span></label>
            <textarea class="textarea" v-model="form.description" maxlength="2000" placeholder="介绍成色、购买时间、使用情况、是否含配件、交易方式等…"></textarea>
            <div class="char-count muted">{{ form.description.length }} / 2000</div>
            <div v-if="errors.description" class="field-error">{{ errors.description }}</div>
          </div>

          <div class="field">
            <label class="field-label">商品图片 <span class="req">*</span>（支持 jpg/png/gif/webp，不超过 5MB）</label>
            <div class="upload-box">
              <div class="upload-preview" :class="{ empty: !form.coverImage }">
                <img v-if="form.coverImage" :src="form.coverImage" alt="商品图片预览" />
                <div v-else class="upload-placeholder">
                  <div style="font-size: 28px">🖼️</div>
                  <span>点击右侧按钮上传实物图</span>
                </div>
              </div>
              <div class="upload-actions">
                <input ref="fileInput" type="file" accept="image/*" class="hidden-file" @change="onFileChange" />
                <button type="button" class="btn" :disabled="uploading" @click="fileInput && fileInput.click()">
                  {{ uploading ? '上传中…' : form.coverImage ? '更换图片' : '选择图片' }}
                </button>
                <span class="muted file-name">{{ fileName || '未选择文件' }}</span>
                <div v-if="errors.coverImage" class="field-error">{{ errors.coverImage }}</div>
                <div class="upload-tips muted">上传成功后图片地址会填入表单，并实时预览。</div>
              </div>
            </div>
          </div>

          <div class="submit-row">
            <button class="btn btn-primary btn-lg" type="submit" :disabled="submitting">
              {{ submitting ? '提交中…' : isEdit ? '保存并重新提交审核' : '提交发布，等待审核' }}
            </button>
            <button class="btn btn-lg" type="button" @click="router.back()">取消</button>
          </div>
        </form>
      </div>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppHeader from '../components/AppHeader.vue'
import { getCategories, getMyProducts, createProduct, updateProduct, uploadImage } from '../api/modules'

const route = useRoute()
const router = useRouter()
const isEdit = ref(false)
const editId = ref(null)
const categories = ref([])
const form = reactive({ title: '', categoryId: null, price: '', description: '', coverImage: '' })
const errors = reactive({ title: '', categoryId: '', price: '', description: '', coverImage: '' })
const errorMsg = ref('')
const okMsg = ref('')
const submitting = ref(false)
const uploading = ref(false)
const fileName = ref('')
const fileInput = ref(null)

function validate() {
  errors.title = form.title ? '' : '请输入商品标题'
  errors.categoryId = form.categoryId ? '' : '请选择商品分类'
  const priceNum = Number(form.price)
  errors.price = form.price !== '' && !Number.isNaN(priceNum) && priceNum >= 0.01 ? '' : '请输入大于 0 的价格'
  errors.description = form.description && form.description.trim().length >= 5 ? '' : '请填写至少 5 个字的商品描述'
  errors.coverImage = form.coverImage ? '' : '请上传一张商品图片'
  return !errors.title && !errors.categoryId && !errors.price && !errors.description && !errors.coverImage
}

async function onFileChange(e) {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  fileName.value = file.name
  errorMsg.value = ''
  if (!file.type.startsWith('image/')) {
    errors.coverImage = '只能上传图片文件'
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    errors.coverImage = '图片不能超过 5MB'
    return
  }
  uploading.value = true
  try {
    const res = await uploadImage(file)
    form.coverImage = res.data.url
    errors.coverImage = ''
  } catch (err) {
    errors.coverImage = err.message
  } finally {
    uploading.value = false
  }
}

async function handleSubmit() {
  errorMsg.value = ''
  okMsg.value = ''
  if (!validate()) return
  submitting.value = true
  try {
    const payload = {
      title: form.title,
      description: form.description,
      price: Number(form.price),
      categoryId: form.categoryId,
      coverImage: form.coverImage
    }
    if (isEdit.value) {
      await updateProduct(editId.value, payload)
      okMsg.value = '修改成功，已重新提交审核，正在返回“我的发布”…'
    } else {
      await createProduct(payload)
      okMsg.value = '发布成功，等待管理员审核，正在返回“我的发布”…'
    }
    setTimeout(() => router.push('/my-products'), 900)
  } catch (e) {
    errorMsg.value = e.message
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (e) {
    errorMsg.value = e.message
  }
  if (route.query.id) {
    isEdit.value = true
    editId.value = Number(route.query.id)
    try {
      const res = await getMyProducts()
      const item = res.data.find((p) => p.id === editId.value)
      if (item) {
        form.title = item.title
        form.categoryId = item.categoryId
        form.price = Number(item.price).toFixed(2)
        form.description = item.description
        form.coverImage = item.coverImage || ''
      } else {
        errorMsg.value = '未找到要编辑的商品'
      }
    } catch (e) {
      errorMsg.value = e.message
    }
  }
})
</script>

<style scoped>
.narrow { max-width: 820px; }
.page-head { margin-bottom: 18px; }
.page-head p { font-size: 13px; }
.publish-card { padding: 26px 28px; }
.req { color: var(--danger); }
.char-count { text-align: right; font-size: 12px; margin-top: 4px; }
.upload-box { display: flex; gap: 18px; align-items: flex-start; }
.upload-preview {
  width: 210px; height: 158px; border-radius: 12px; overflow: hidden; flex: none;
  border: 1px solid var(--border); background: #eef2ff;
}
.upload-preview img { width: 100%; height: 100%; object-fit: cover; }
.upload-preview.empty { border: 1.5px dashed #c7d2fe; }
.upload-placeholder {
  height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: var(--muted); font-size: 12px; gap: 6px; background: #f8faff;
}
.hidden-file { display: none; }
.upload-actions { display: flex; flex-direction: column; align-items: flex-start; gap: 8px; }
.file-name { font-size: 12px; }
.upload-tips { font-size: 12px; }
.submit-row { display: flex; gap: 12px; margin-top: 22px; padding-top: 20px; border-top: 1px dashed var(--border); }
@media (max-width: 620px) { .upload-box { flex-direction: column; } }
</style>
