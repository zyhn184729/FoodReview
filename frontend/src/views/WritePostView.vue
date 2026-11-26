<template>
  <div class="write-page page-main">
    <div class="container write-container">
      <button class="back-link" type="button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>{{ isEditing ? '返回帖子' : '再想想' }}
      </button>

      <div class="write-heading fade-up">
        <p class="eyebrow">{{ isEditing ? 'Edit a Review · 修改这一餐' : 'Write a Review · 写下这一餐' }}</p>
        <h1 class="display-title">{{ isEditing ? '把这一餐，写得更准确。' : '好味道，值得被记住。' }}</h1>
        <p>{{ isEditing ? '调整标题、星级、正文、商家或图片，保存后会立即更新到这条食评。' : '不用写得很专业，真实就够了。你的这篇评价会帮助到下一位正在纠结吃什么的同学。' }}</p>
      </div>

      <div class="write-layout">
        <section v-loading="loadingPost" class="form-card surface-card fade-up delay-1">
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-position="top"
            @submit.prevent="submit"
          >
            <div class="form-section">
              <div class="form-section-title">
                <span class="step">01</span>
                <div>
                  <h3>这次吃了什么？</h3>
                  <p>给这段味道一个让人想点开的标题。</p>
                </div>
              </div>
              <el-form-item prop="title" label="评价标题">
                <el-input
                  v-model="form.title"
                  size="large"
                  maxlength="80"
                  show-word-limit
                  placeholder="例如：川味小厨的辣子鸡，干香到停不下来"
                />
              </el-form-item>
            </div>

            <div class="form-section">
              <div class="form-section-title">
                <span class="step">02</span>
                <div>
                  <h3>味道打几星？</h3>
                  <p>只评价这次真实的用餐体验。</p>
                </div>
              </div>
              <el-form-item prop="rating" class="rating-form-item">
                <div class="rating-picker">
                  <el-rate
                    v-model="form.rating"
                    size="large"
                    :texts="ratingTexts"
                  />
                  <span class="rating-hint">{{ ratingHint }}</span>
                </div>
              </el-form-item>
            </div>

            <div class="form-section">
              <div class="form-section-title">
                <span class="step">03</span>
                <div>
                  <h3>展开说说</h3>
                  <p>口味、分量、包装、性价比，想到什么写什么。</p>
                </div>
              </div>
              <el-form-item prop="content" label="评价正文">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="8"
                  maxlength="5000"
                  show-word-limit
                  resize="none"
                  placeholder="从第一口开始写起吧……&#10;&#10;比如：辣子鸡是炸过再炒的，外皮干香，里面的肉还嫩，配米饭很下饭。"
                />
              </el-form-item>
            </div>

            <div class="form-section">
              <div class="form-section-title">
                <span class="step">04</span>
                <div>
                  <h3>补充一些细节</h3>
                  <p>图片和商家都是可选的，但会让评价更有帮助。</p>
                </div>
              </div>

              <el-form-item label="关联商家（可选）">
                <el-select
                  v-model="form.sid"
                  filterable
                  remote
                  clearable
                  reserve-keyword
                  size="large"
                  placeholder="搜索店名，或从列表中选择"
                  :remote-method="searchMerchants"
                  :loading="merchantLoading"
                  class="merchant-select"
                  @change="onMerchantChange"
                >
                  <el-option
                    v-for="merchant in merchantOptions"
                    :key="merchant.sid"
                    :label="merchant.name"
                    :value="merchant.sid"
                  >
                    <div class="merchant-option">
                      <span class="merchant-option-image">
                        <img v-if="merchant.image" :src="merchant.image" alt="" />
                      </span>
                      <span class="merchant-option-name">{{ merchant.name }}</span>
                      <span class="merchant-option-cat">{{ merchant.category }}</span>
                      <span class="merchant-option-score">{{ Number(merchant.avgRating || 0).toFixed(1) }}</span>
                    </div>
                  </el-option>
                </el-select>
                <p class="field-hint">找不到？可以先不关联，管理员后续可以帮你修正归属。</p>
              </el-form-item>

              <el-form-item label="实拍图片（可选，最多 9 张）">
                <ImageUploader v-model="form.images" :max="9" />
              </el-form-item>
            </div>

            <div class="form-actions">
              <button class="ct-btn publish-btn" type="submit" :disabled="submitting || loadingPost">
                <el-icon v-if="submitting" class="is-loading"><Loading /></el-icon>
                <el-icon v-else-if="isEditing"><Check /></el-icon>
                <el-icon v-else><Promotion /></el-icon>
                {{ submitting ? (isEditing ? '正在保存…' : '正在发布…') : (isEditing ? '保存修改' : '发布这篇评价') }}
              </button>
              <button class="cancel-btn" type="button" @click="goBack">取消</button>
              <span class="submit-note"><el-icon><Lock /></el-icon>{{ isEditing ? '修改后保留原发布时间与作者' : '发布后自动记录作者与时间' }}</span>
            </div>
          </el-form>
        </section>

        <aside class="preview-column fade-up delay-2">
          <div class="preview-label">
            <span><el-icon><View /></el-icon>实时预览</span>
            <span class="preview-pill">FEED CARD</span>
          </div>

          <div class="preview-card">
            <div class="preview-cover" :class="{ 'cover-fallback': !previewCover }">
              <img v-if="previewCover" :src="previewCover" alt="预览封面" />
              <span v-if="form.merchantName" class="preview-merchant">
                <el-icon><Shop /></el-icon>{{ form.merchantName }}
              </span>
              <span class="preview-rating">
                <el-icon><StarFilled /></el-icon>{{ form.rating ? Number(form.rating).toFixed(1) : '—' }}
              </span>
              <span v-if="form.images.length > 1" class="preview-photos">
                <el-icon><Picture /></el-icon>{{ form.images.length }}
              </span>
            </div>
            <div class="preview-body">
              <span class="preview-time">{{ isEditing ? '修改预览' : '刚刚 · 预览' }}</span>
              <h3>{{ form.title || '在这里写下你的标题' }}</h3>
              <p>{{ form.content ? excerpt(form.content, 76) : '你的评价正文会出现在这里，真实、具体、有温度。' }}</p>
              <div class="preview-footer">
                <div class="preview-author">
                  <UserAvatar :name="auth.nickname" :src="auth.user?.avatar" :size="27" />
                  <span>{{ auth.nickname }}</span>
                </div>
                <RatingStars :rating="form.rating" :size="10" :show-value="false" />
              </div>
            </div>
          </div>

          <div class="tips-card">
            <div class="tips-head">
              <span class="tips-icon"><el-icon><MagicStick /></el-icon></span>
              <h4>写得更受欢迎的 3 个小技巧</h4>
            </div>
            <ul>
              <li><strong>具体一点</strong><span>写清楚口味、分量和等待时间，比“好吃”更有用。</span></li>
              <li><strong>放一张实拍</strong><span>不用滤镜，真实的光线和餐盒就很有说服力。</span></li>
              <li><strong>关联商家</strong><span>方便其他同学直接找到这家店，也能让评分更准确。</span></li>
            </ul>
          </div>

          <div class="preview-note">
            <el-icon><Warning /></el-icon>
            <p>本平台为纯 UGC 点评社区，不提供下单、支付和配送服务。请勿发布广告或人身攻击内容。</p>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUploader from '@/components/ImageUploader.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import RatingStars from '@/components/RatingStars.vue'
import { merchantApi, postApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { excerpt } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref(null)
const submitting = ref(false)
const loadingPost = ref(false)
const merchantLoading = ref(false)
const merchantOptions = ref([])

const pid = computed(() => Number(route.params.pid))
const isEditing = computed(() => route.name === 'post-edit')

const form = reactive({
  title: '',
  content: '',
  rating: 0,
  sid: null,
  merchantName: '',
  images: []
})

const ratingTexts = ['踩雷', '一般', '还行', '推荐', '强烈推荐']
const ratingHint = computed(() => {
  if (!form.rating) return '点亮星星，给出你的真实评分'
  return ratingTexts[form.rating - 1]
})

const rules = {
  title: [
    { required: true, message: '请填写标题', trigger: 'blur' },
    { min: 4, message: '标题至少 4 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请填写评价正文', trigger: 'blur' },
    { min: 10, message: '再多写一点吧，至少 10 个字符', trigger: 'blur' }
  ],
  rating: [
    { required: true, type: 'number', min: 1, message: '请选择星级', trigger: 'change' }
  ]
}

const previewCover = computed(() => form.images[0] || '')

function onMerchantChange(value) {
  const selected = merchantOptions.value.find((item) => item.sid === value)
  form.merchantName = selected?.name || ''
}

async function searchMerchants(keyword) {
  merchantLoading.value = true
  try {
    merchantOptions.value = await merchantApi.options(keyword)
  } finally {
    merchantLoading.value = false
  }
}

async function loadInitialMerchants() {
  merchantLoading.value = true
  try {
    const options = await merchantApi.options('')
    const sid = isEditing.value ? form.sid : (route.query.sid ? Number(route.query.sid) : null)
    if (sid && !options.some((item) => item.sid === sid)) {
      try {
        const merchant = await merchantApi.detail(sid)
        options.unshift(merchant)
      } catch {
        // 商家不存在时保持未选择
      }
    }
    merchantOptions.value = options
    if (sid) {
      form.sid = sid
      const selected = options.find((item) => item.sid === sid)
      form.merchantName = selected?.name || form.merchantName
    }
  } finally {
    merchantLoading.value = false
  }
}

async function loadPostForEdit() {
  if (!isEditing.value) return true
  loadingPost.value = true
  try {
    const post = await postApi.detail(pid.value)
    if (Number(post.uid) !== Number(auth.uid)) {
      ElMessage.error('只能修改自己发布的帖子')
      router.replace(`/posts/${pid.value}`)
      return false
    }
    form.title = post.title
    form.content = post.content
    form.rating = post.rating
    form.sid = post.sid || null
    form.merchantName = post.merchantName || ''
    form.images = post.images || []
    return true
  } catch {
    ElMessage.error('帖子加载失败，可能已被删除')
    router.replace('/')
    return false
  } finally {
    loadingPost.value = false
  }
}

async function submit() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (!form.rating) {
    ElMessage.warning('请先选择星级')
    return
  }
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content.trim(),
      rating: form.rating,
      sid: form.sid || null,
      images: form.images
    }
    const post = isEditing.value
      ? await postApi.update(pid.value, payload)
      : await postApi.create(payload)
    ElMessage.success(isEditing.value ? '修改已保存' : '发布成功，感谢你的真实分享')
    router.push(`/posts/${post.pid}`)
  } finally {
    submitting.value = false
  }
}

function goBack() {
  if (isEditing.value) {
    router.push(`/posts/${pid.value}`)
  } else if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

function syncMerchantName() {
  if (!form.sid) {
    form.merchantName = ''
    return
  }
  const selected = merchantOptions.value.find((item) => item.sid === form.sid)
  form.merchantName = selected?.name || form.merchantName
}

onMounted(async () => {
  const ready = await loadPostForEdit()
  if (!ready) return
  await loadInitialMerchants()
  syncMerchantName()
})
</script>

<style scoped>
.write-page {
  overflow: hidden;
}

.write-container {
  max-width: 1120px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 15px;
  padding: 5px 0;
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-size: 12px;
  cursor: pointer;
}

.back-link:hover {
  color: var(--ct-primary);
}

.write-heading {
  margin-bottom: 30px;
}

.write-heading .display-title {
  margin: 14px 0 10px;
  font-size: clamp(36px, 4.5vw, 52px);
}

.write-heading > p:last-child {
  max-width: 620px;
  margin: 0;
  color: var(--ct-muted);
  font-size: 13.5px;
  line-height: 1.8;
}

.write-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 26px;
  align-items: start;
}

.form-card {
  padding: 30px 32px 28px;
}

.form-section {
  padding-bottom: 25px;
  margin-bottom: 25px;
  border-bottom: 1px solid var(--ct-line);
}

.form-section:last-of-type {
  padding-bottom: 6px;
  margin-bottom: 6px;
  border-bottom: 0;
}

.form-section-title {
  display: flex;
  gap: 12px;
  margin-bottom: 17px;
}

.step {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 27px;
  height: 27px;
  border: 1px solid var(--ct-line);
  border-radius: 50%;
  background: var(--ct-bg);
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 10px;
  font-style: italic;
}

.form-section-title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.form-section-title p {
  margin: 2px 0 0;
  color: var(--ct-muted);
  font-size: 11px;
}

.form-card :deep(.el-form-item) {
  margin-bottom: 18px;
}

.form-card :deep(.el-form-item__label) {
  padding-bottom: 7px;
}

.form-card :deep(.el-input__wrapper) {
  min-height: 46px;
}

.rating-form-item {
  margin-bottom: 0 !important;
}

.rating-picker {
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 55px;
  padding: 12px 17px;
  border: 1px solid var(--ct-line);
  border-radius: 13px;
  background: var(--ct-surface-soft);
}

.rating-picker :deep(.el-rate__item) {
  margin-right: 3px;
}

.rating-picker :deep(.el-rate__text) {
  color: var(--ct-primary-deep);
  font-size: 12px;
  font-weight: 700;
}

.rating-hint {
  margin-left: auto;
  color: var(--ct-muted);
  font-size: 10.5px;
}

.field-hint {
  margin: 7px 0 0;
  color: var(--ct-muted);
  font-size: 10px;
}

.merchant-select {
  width: 100%;
}

.merchant-option {
  display: flex;
  align-items: center;
  gap: 9px;
}

.merchant-option-image {
  flex: 0 0 auto;
  width: 24px;
  height: 24px;
  overflow: hidden;
  border-radius: 7px;
  background: var(--ct-bg-deep);
}

.merchant-option-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-option-name {
  font-weight: 650;
}

.merchant-option-cat {
  color: var(--ct-muted);
  font-size: 10px;
}

.merchant-option-score {
  margin-left: auto;
  color: var(--ct-primary-deep);
  font-size: 11px;
  font-weight: 800;
}

.form-actions {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-top: 22px;
}

.publish-btn {
  min-width: 178px;
}

.cancel-btn {
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-size: 12px;
  cursor: pointer;
}

.cancel-btn:hover {
  color: var(--ct-ink);
}

.submit-note {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.preview-column {
  position: sticky;
  top: calc(var(--ct-nav-height) + 20px);
}

.preview-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  color: var(--ct-muted);
  font-size: 10.5px;
}

.preview-label > span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-weight: 650;
}

.preview-pill {
  padding: 2px 7px;
  border-radius: 99px;
  border: 1px solid var(--ct-line);
  font-size: 7.5px;
  font-weight: 800;
  letter-spacing: 0.1em;
}

.preview-card {
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-md);
}

.preview-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  background: #e7ddce;
}

.preview-cover.cover-fallback {
  background:
    radial-gradient(circle at 18% 18%, rgba(255, 255, 255, 0.55), transparent 36%),
    linear-gradient(135deg, #ebd3b1 0%, #d8ad84 55%, #b98763 100%) !important;
}

.preview-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-merchant,
.preview-rating,
.preview-photos {
  position: absolute;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 700;
  backdrop-filter: blur(7px);
}

.preview-merchant {
  top: 11px;
  left: 11px;
  max-width: 60%;
  overflow: hidden;
  background: rgba(255, 252, 245, 0.91);
  color: var(--ct-ink);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.preview-merchant .el-icon {
  color: var(--ct-primary);
}

.preview-rating {
  right: 11px;
  bottom: 11px;
  background: rgba(33, 27, 18, 0.73);
  color: #fff5e3;
}

.preview-rating .el-icon {
  color: #efb34c;
}

.preview-photos {
  left: 11px;
  bottom: 11px;
  background: rgba(33, 27, 18, 0.52);
  color: rgba(255, 250, 240, 0.9);
}

.preview-body {
  padding: 17px 18px 16px;
}

.preview-time {
  color: var(--ct-muted);
  font-size: 10px;
}

.preview-body h3 {
  margin: 6px 0 7px;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -0.03em;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.preview-body p {
  margin: 0 0 17px;
  color: var(--ct-muted);
  font-size: 12px;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.preview-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 13px;
  border-top: 1px solid var(--ct-line);
}

.preview-author {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 11px;
  font-weight: 650;
}

.tips-card {
  margin-top: 18px;
  padding: 20px;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.55);
}

.tips-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 13px;
}

.tips-icon {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 9px;
  background: var(--ct-gold-soft);
  color: #a5772e;
  font-size: 14px;
}

.tips-head h4 {
  margin: 0;
  font-size: 12px;
  font-weight: 800;
}

.tips-card ul {
  margin: 0;
  padding: 0;
  list-style: none;
}

.tips-card li {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 9px 0;
  border-top: 1px solid var(--ct-line);
}

.tips-card li strong {
  color: var(--ct-ink-soft);
  font-size: 10.5px;
}

.tips-card li span {
  color: var(--ct-muted);
  font-size: 10px;
  line-height: 1.65;
}

.preview-note {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--ct-gold-soft);
  color: #8f6a2d;
}

.preview-note .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
  font-size: 12px;
}

.preview-note p {
  margin: 0;
  font-size: 9.5px;
  line-height: 1.7;
}

@media (max-width: 1000px) {
  .write-layout {
    grid-template-columns: 1fr;
  }

  .preview-column {
    position: static;
    display: grid;
    grid-template-columns: minmax(280px, 360px) 1fr;
    gap: 18px;
    align-items: start;
  }

  .preview-label {
    grid-column: 1 / -1;
  }

  .tips-card {
    margin-top: 0;
  }

  .preview-note {
    grid-column: 1 / -1;
    margin-top: 0;
  }
}

@media (max-width: 680px) {
  .write-heading .display-title {
    font-size: 34px;
  }

  .form-card {
    padding: 22px 18px;
  }

  .form-actions {
    flex-wrap: wrap;
  }

  .publish-btn {
    width: 100%;
  }

  .submit-note {
    width: 100%;
    margin-left: 0;
    justify-content: center;
  }

  .rating-picker {
    flex-direction: column;
    align-items: flex-start;
    gap: 7px;
  }

  .rating-hint {
    margin-left: 0;
  }

  .preview-column {
    grid-template-columns: 1fr;
  }

  .preview-label {
    grid-column: auto;
  }

  .preview-note {
    grid-column: auto;
  }
}
</style>
