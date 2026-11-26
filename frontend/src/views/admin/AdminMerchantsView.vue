<template>
  <div class="admin-list-page">
    <div class="admin-page-head">
      <div>
        <p class="admin-eyebrow">MERCHANT MANAGEMENT</p>
        <h1>商家管理</h1>
        <p class="admin-sub">维护商家资料与评分来源，及时修正帖子归属和违规关联。</p>
      </div>
      <div class="head-actions">
        <button class="admin-action-btn primary" type="button" @click="openCreate">
          <el-icon><Plus /></el-icon>新增商家
        </button>
      </div>
    </div>

    <div class="toolbar-panel">
      <div class="search-group">
        <el-input
          v-model="keyword"
          placeholder="搜索商家名称或分类"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <button class="mini-search" type="button" @click="search">搜索</button>
      </div>
      <div class="filter-right">
        <span class="total-label">共 <b>{{ total }}</b> 家商家</span>
        <el-select v-model="sort" class="sort-select" @change="search">
          <el-option label="按 SID 排序" value="sid" />
          <el-option label="按评分排序" value="rating" />
          <el-option label="按名称首字母" value="name" />
        </el-select>
      </div>
    </div>

    <div class="table-panel">
      <el-table v-loading="loading" :data="merchants" row-key="sid" class="admin-table">
        <el-table-column label="SID" width="95">
          <template #default="{ row }">
            <span class="uid-code">{{ row.sid }}</span>
          </template>
        </el-table-column>
        <el-table-column label="商家" min-width="255">
          <template #default="{ row }">
            <div class="merchant-cell">
              <span class="merchant-thumb">
                <img v-if="row.image" :src="row.image" :alt="row.name" />
                <el-icon v-else><Shop /></el-icon>
              </span>
              <div class="merchant-cell-info">
                <strong>{{ row.name }}</strong>
                <span>{{ row.description || '暂无简介' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <span class="category-tag">{{ row.category || '未分类' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="综合评分" width="135">
          <template #default="{ row }">
            <div class="rating-cell">
              <strong>{{ Number(row.avgRating || 0).toFixed(1) }}</strong>
              <RatingStars :rating="row.avgRating" :size="10" :show-value="false" />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="食评数" width="85">
          <template #default="{ row }">
            <span class="count-text">{{ row.postCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="收录时间" width="150">
          <template #default="{ row }">
            <span class="time-text">{{ formatDateTime(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <button class="action-text" type="button" @click="openDetail(row)">详情</button>
              <button class="action-text edit" type="button" @click="openEdit(row)">编辑</button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <el-icon><Shop /></el-icon>
            <p>没有找到匹配的商家</p>
          </div>
        </template>
      </el-table>

      <el-pagination
        v-if="total > size"
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        background
        layout="prev, pager, next"
        @current-change="load"
      />
    </div>

    <el-dialog
      v-model="formDialog"
      :title="editingSid ? '编辑商家' : '新增商家'"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="merchant-form">
        <div class="form-two-col">
          <el-form-item label="商家名称" prop="name">
            <el-input v-model="form.name" maxlength="60" placeholder="例如：川味小厨" />
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <el-input v-model="form.category" maxlength="20" placeholder="例如：川湘菜" />
          </el-form-item>
        </div>
        <el-form-item label="商家简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            resize="none"
            placeholder="一句话介绍这家店的特点"
          />
        </el-form-item>
        <el-form-item label="商家图片">
          <ImageUploader v-model="imageList" :max="1" admin />
          <div class="remote-image-row">
            <el-input v-model="remoteImageUrl" placeholder="或粘贴图片链接，从网络导入" clearable />
            <button type="button" class="remote-import-btn" :disabled="importingImage || !remoteImageUrl.trim()" @click="importRemoteImage">
              <el-icon v-if="importingImage" class="is-loading"><Loading /></el-icon>
              {{ importingImage ? '导入中' : '导入链接' }}
            </button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMerchant">
          {{ editingSid ? '保存修改' : '创建商家' }}
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" size="600px" :with-header="false">
      <div v-loading="detailLoading" class="drawer-inner">
        <template v-if="detail">
          <div class="drawer-head">
            <div>
              <span class="admin-eyebrow">MERCHANT DETAIL</span>
              <h2>商家详情</h2>
            </div>
            <button class="icon-btn" type="button" @click="drawerVisible = false">
              <el-icon><Close /></el-icon>
            </button>
          </div>

          <div class="merchant-detail-hero">
            <div class="detail-hero-image">
              <img v-if="detail.image" :src="detail.image" :alt="detail.name" />
            </div>
            <div class="detail-hero-overlay" />
            <div class="detail-hero-content">
              <span class="detail-category">{{ detail.category || '未分类' }}</span>
              <h3>{{ detail.name }}</h3>
              <p>{{ detail.description || '暂无简介' }}</p>
            </div>
          </div>

          <div class="detail-metrics">
            <div class="metric">
              <span>综合评分</span>
              <strong>{{ Number(detail.avgRating || 0).toFixed(1) }}</strong>
              <RatingStars :rating="detail.avgRating" :size="10" :show-value="false" />
            </div>
            <div class="metric">
              <span>关联食评</span>
              <strong>{{ detail.postCount || 0 }}</strong>
              <small>篇有效帖子</small>
            </div>
            <div class="metric">
              <span>商家 SID</span>
              <strong class="sid-value">{{ detail.sid }}</strong>
              <small>{{ formatDate(detail.createdAt) }} 收录</small>
            </div>
          </div>

          <div class="detail-section-head">
            <div>
              <h4>关联帖子</h4>
              <p>管理端专属：可强制解除违规帖子与该商家的关联，帖子本身仍保留。</p>
            </div>
            <button class="edit-link" type="button" @click="openEdit(detail)">编辑资料</button>
          </div>

          <div class="detail-posts">
            <div v-for="post in detailPosts" :key="post.pid" class="detail-post-item">
              <span class="detail-post-cover">
                <img v-if="post.images?.[0]" :src="post.images[0]" alt="" />
                <el-icon v-else><Document /></el-icon>
              </span>
              <div class="detail-post-info">
                <a :href="`#/posts/${post.pid}`" target="_blank">{{ post.title }}</a>
                <span>{{ post.authorName }} · {{ timeAgo(post.createdAt) }} · {{ post.commentCount || 0 }} 条评论</span>
              </div>
              <span class="detail-post-rating"><el-icon><StarFilled /></el-icon>{{ post.rating }}</span>
              <button class="unlink-btn" type="button" @click="unlinkPost(post)">解除关联</button>
            </div>
            <div v-if="!detailPosts.length" class="drawer-empty">该商家还没有关联帖子</div>
          </div>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import RatingStars from '@/components/RatingStars.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { adminApi } from '@/api'
import { formatDate, formatDateTime, timeAgo } from '@/utils/format'

const merchants = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const appliedKeyword = ref('')
const sort = ref('sid')
const loading = ref(true)

const formDialog = ref(false)
const formRef = ref(null)
const editingSid = ref(null)
const saving = ref(false)
const remoteImageUrl = ref('')
const importingImage = ref(false)
const form = reactive({ name: '', category: '', description: '', image: '' })

const imageList = computed({
  get: () => (form.image ? [form.image] : []),
  set: (value) => { form.image = value[0] || '' }
})

const rules = {
  name: [
    { required: true, message: '请输入商家名称', trigger: 'blur' },
    { max: 60, message: '最多 60 个字符', trigger: 'blur' }
  ],
  category: [{ max: 20, message: '最多 20 个字符', trigger: 'blur' }],
  description: [{ max: 200, message: '最多 200 个字符', trigger: 'blur' }]
}

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const detailPosts = ref([])

async function load() {
  loading.value = true
  try {
    const data = await adminApi.merchants({
      page: page.value,
      size,
      keyword: appliedKeyword.value || undefined,
      sort: sort.value
    })
    merchants.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  appliedKeyword.value = keyword.value.trim()
  page.value = 1
  load()
}

function resetForm() {
  form.name = ''
  form.category = ''
  form.description = ''
  form.image = ''
  remoteImageUrl.value = ''
}

async function importRemoteImage() {
  if (!remoteImageUrl.value.trim()) return
  importingImage.value = true
  try {
    const data = await adminApi.importImage(remoteImageUrl.value.trim())
    imageList.value = [data.url]
    remoteImageUrl.value = ''
    ElMessage.success('网络图片已导入并保存到本站')
  } finally {
    importingImage.value = false
  }
}

function openCreate() {
  editingSid.value = null
  resetForm()
  formDialog.value = true
  formRef.value?.clearValidate?.()
}

function openEdit(merchant) {
  editingSid.value = merchant.sid
  form.name = merchant.name || ''
  form.category = merchant.category || ''
  form.description = merchant.description || ''
  form.image = merchant.image || ''
  remoteImageUrl.value = ''
  formDialog.value = true
  if (drawerVisible.value) drawerVisible.value = false
  formRef.value?.clearValidate?.()
}

async function saveMerchant() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      category: form.category.trim() || null,
      description: form.description.trim() || null,
      image: form.image || null
    }
    if (editingSid.value) {
      await adminApi.updateMerchant(editingSid.value, payload)
      ElMessage.success('商家资料已更新')
    } else {
      await adminApi.createMerchant(payload)
      ElMessage.success('商家创建成功，已自动生成 SID')
    }
    formDialog.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  drawerVisible.value = true
  detail.value = null
  detailLoading.value = true
  try {
    detail.value = await adminApi.merchantDetail(row.sid)
    const posts = await adminApi.merchantPosts(row.sid, { page: 1, size: 30 })
    detailPosts.value = posts.list
  } finally {
    detailLoading.value = false
  }
}

async function unlinkPost(post) {
  try {
    await ElMessageBox.confirm(
      `确定将《${post.title}》与「${detail.value.name}」解除关联吗？帖子仍会保留在社区中。`,
      '强制解除关联',
      {
        confirmButtonText: '确认解除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  await adminApi.unlinkPostMerchant(post.pid)
  detailPosts.value = detailPosts.value.filter((item) => item.pid !== post.pid)
  detail.value.postCount = Math.max(0, Number(detail.value.postCount || 0) - 1)
  ElMessage.success('已解除该帖子的商家关联')
  load()
}

onMounted(load)
</script>

<style scoped>
.admin-page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 22px;
  margin-bottom: 22px;
}

.admin-eyebrow {
  margin: 0;
  color: #b06a3f;
  font-size: 8px;
  font-weight: 800;
  letter-spacing: 0.17em;
}

.admin-page-head h1 {
  margin: 7px 0 4px;
  font-size: 27px;
  font-weight: 850;
  letter-spacing: -0.04em;
}

.admin-sub {
  margin: 0;
  color: var(--ct-muted);
  font-size: 10.5px;
}

.admin-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 9px 14px;
  border: 1px solid var(--ct-line);
  border-radius: 9px;
  background: var(--ct-surface);
  color: var(--ct-ink-soft);
  font-size: 9.5px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s ease;
}

.admin-action-btn.primary {
  border-color: var(--ct-ink);
  background: var(--ct-ink);
  color: #fff9ef;
}

.admin-action-btn.primary:hover {
  border-color: var(--ct-primary);
  background: var(--ct-primary);
}

.toolbar-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 12px 14px;
  margin-bottom: 14px;
  border: 1px solid var(--ct-line);
  border-radius: 13px;
  background: rgba(255, 253, 249, 0.72);
}

.search-group {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  max-width: 390px;
}

.search-group :deep(.el-input__wrapper) {
  min-height: 35px;
  border-radius: 8px;
  font-size: 10px;
}

.mini-search {
  flex: 0 0 auto;
  height: 35px;
  padding: 0 13px;
  border: 0;
  border-radius: 8px;
  background: var(--ct-ink);
  color: #fff9ef;
  font-size: 9.5px;
  font-weight: 650;
  cursor: pointer;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 13px;
}

.total-label {
  color: var(--ct-muted);
  font-size: 9px;
}

.total-label b {
  color: var(--ct-primary-deep);
  font-size: 11px;
}

.sort-select {
  width: 140px;
}

.sort-select :deep(.el-select__wrapper) {
  min-height: 35px;
  font-size: 9.5px;
}

.table-panel {
  padding: 8px 16px 18px;
  border: 1px solid var(--ct-line);
  border-radius: 15px;
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-xs);
}

.admin-table {
  --el-table-border-color: var(--ct-line);
  --el-table-header-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-row-hover-bg-color: #fbf8f1;
  font-size: 10.5px;
}

.admin-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.admin-table :deep(th.el-table__cell) {
  padding: 12px 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  font-weight: 650;
  background: transparent;
}

.admin-table :deep(td.el-table__cell) {
  padding: 11px 0;
  border-bottom: 1px solid var(--ct-line);
}

.uid-code {
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 9px;
}

.merchant-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.merchant-thumb {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 44px;
  height: 38px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
  color: #b09a7c;
}

.merchant-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-cell-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 2px;
}

.merchant-cell-info strong {
  font-size: 11px;
  font-weight: 700;
}

.merchant-cell-info span {
  overflow: hidden;
  color: var(--ct-muted);
  font-size: 8.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.category-tag {
  padding: 3px 8px;
  border-radius: 999px;
  background: var(--ct-bg);
  color: var(--ct-muted);
  font-size: 8px;
}

.rating-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.rating-cell strong {
  color: var(--ct-primary-deep);
  font-size: 14px;
  font-weight: 850;
}

.count-text {
  color: var(--ct-green);
  font-size: 10.5px;
  font-weight: 700;
}

.time-text {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.row-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.action-text {
  padding: 3px 0;
  border: 0;
  background: transparent;
  color: var(--ct-green);
  font-size: 9px;
  font-weight: 600;
  cursor: pointer;
}

.action-text.edit {
  color: var(--ct-primary-deep);
}

.action-text:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.table-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  padding: 40px 0;
  color: var(--ct-muted);
}

.table-empty .el-icon {
  font-size: 26px;
  color: #bba98d;
}

.table-empty p {
  margin: 0;
  font-size: 10px;
}

.table-panel :deep(.el-pagination) {
  margin-top: 15px;
}

.form-two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 13px;
}

.remote-image-row {
  display: flex;
  align-items: center;
  gap: 7px;
  width: 100%;
  margin-top: 9px;
}

.remote-image-row :deep(.el-input__wrapper) {
  min-height: 34px;
  font-size: 10px;
}

.remote-import-btn {
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 34px;
  padding: 0 11px;
  border: 1px solid var(--ct-line);
  border-radius: 8px;
  background: var(--ct-surface);
  color: var(--ct-ink-soft);
  font-size: 9px;
  cursor: pointer;
}

.remote-import-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.merchant-form :deep(.el-form-item) {
  margin-bottom: 17px;
}

.merchant-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 10.5px;
}

.merchant-form :deep(.el-input__wrapper),
.merchant-form :deep(.el-textarea__inner) {
  border-radius: 9px;
}

.drawer-inner {
  min-height: 300px;
}

.drawer-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 17px;
}

.drawer-head h2 {
  margin: 5px 0 0;
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.04em;
}

.merchant-detail-hero {
  position: relative;
  height: 155px;
  overflow: hidden;
  border-radius: 14px;
  background: var(--ct-bg-deep);
}

.detail-hero-image,
.detail-hero-overlay {
  position: absolute;
  inset: 0;
}

.detail-hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-hero-overlay {
  background: linear-gradient(90deg, rgba(25, 19, 12, 0.82), rgba(25, 19, 12, 0.16));
}

.detail-hero-content {
  position: relative;
  z-index: 1;
  padding: 22px;
  color: #fff9ee;
}

.detail-category {
  display: inline-flex;
  padding: 3px 8px;
  border: 1px solid rgba(255, 249, 238, 0.25);
  border-radius: 999px;
  background: rgba(255, 249, 238, 0.1);
  color: #eec996;
  font-size: 8px;
}

.detail-hero-content h3 {
  margin: 8px 0 4px;
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.detail-hero-content p {
  max-width: 400px;
  margin: 0;
  color: rgba(255, 249, 238, 0.62);
  font-size: 9px;
  line-height: 1.6;
}

.detail-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1px;
  margin-top: 14px;
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: 11px;
  background: var(--ct-line);
}

.metric {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 3px;
  padding: 12px 13px;
  background: var(--ct-surface-soft);
}

.metric > span {
  color: var(--ct-muted);
  font-size: 7.5px;
}

.metric strong {
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 22px;
  font-weight: 700;
  line-height: 1.1;
}

.metric strong.sid-value {
  color: var(--ct-ink);
  font-family: "Consolas", monospace;
  font-size: 15px;
}

.metric small {
  color: var(--ct-muted);
  font-size: 7.5px;
}

.detail-section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin: 19px 0 5px;
}

.detail-section-head h4 {
  margin: 0;
  font-size: 12px;
  font-weight: 800;
}

.detail-section-head p {
  margin: 3px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.6;
}

.edit-link {
  flex: 0 0 auto;
  padding: 4px 8px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: transparent;
  color: var(--ct-primary-deep);
  font-size: 8.5px;
  cursor: pointer;
}

.detail-posts {
  max-height: calc(100vh - 480px);
  overflow-y: auto;
}

.detail-post-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 0;
  border-bottom: 1px solid var(--ct-line);
}

.detail-post-cover {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 40px;
  height: 40px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
  color: #b09a7c;
}

.detail-post-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-post-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.detail-post-info a {
  overflow: hidden;
  font-size: 10px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.detail-post-info span {
  color: var(--ct-muted);
  font-size: 8px;
}

.detail-post-rating {
  flex: 0 0 auto;
  color: #b17b28;
  font-size: 9px;
  font-weight: 700;
}

.detail-post-rating .el-icon {
  font-size: 8px;
}

.unlink-btn {
  flex: 0 0 auto;
  padding: 4px 7px;
  border: 1px solid rgba(199, 68, 43, 0.2);
  border-radius: 6px;
  background: transparent;
  color: var(--ct-danger);
  font-size: 7.5px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.unlink-btn:hover {
  background: rgba(199, 68, 43, 0.07);
}

.drawer-empty {
  padding: 35px 0;
  color: var(--ct-muted);
  font-size: 9.5px;
  text-align: center;
}

@media (max-width: 850px) {
  .admin-page-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 13px;
  }

  .toolbar-panel {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }

  .search-group {
    max-width: none;
  }

  .filter-right {
    justify-content: space-between;
  }

  .table-panel {
    padding: 5px 10px 15px;
    overflow-x: auto;
  }

  .admin-table {
    min-width: 820px;
  }

  .form-two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
