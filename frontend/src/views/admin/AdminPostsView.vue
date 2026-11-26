<template>
  <div class="admin-list-page">
    <div class="admin-page-head">
      <div>
        <p class="admin-eyebrow">POST MANAGEMENT</p>
        <h1>帖子管理</h1>
        <p class="admin-sub">所有帖子按 PID 排序。处理违规内容、修正商家归属，守住社区的内容边界。</p>
      </div>
      <div class="head-actions">
        <button class="admin-action-btn" type="button" :disabled="exporting" @click="exportPosts">
          <el-icon v-if="exporting" class="is-loading"><Loading /></el-icon>
          <el-icon v-else><Download /></el-icon>导出 Excel
        </button>
        <button class="admin-action-btn primary" type="button" @click="load">
          <el-icon><Refresh /></el-icon>刷新
        </button>
      </div>
    </div>

    <div class="toolbar-panel">
      <div class="search-group">
        <el-input
          v-model="keyword"
          placeholder="搜索标题、正文或商家"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <button class="mini-search" type="button" @click="search">搜索</button>
      </div>
      <div class="filter-right">
        <span class="total-label">共 <b>{{ total }}</b> 篇帖子</span>
        <el-checkbox v-model="featuredOnly" class="featured-filter" @change="search">只看精华帖</el-checkbox>
        <el-select
          v-model="merchantFilter"
          class="sort-select merchant-filter"
          filterable
          clearable
          placeholder="按商家筛选"
          @change="search"
        >
          <el-option
            v-for="merchant in filterMerchants"
            :key="merchant.sid"
            :label="merchant.name"
            :value="merchant.sid"
          />
        </el-select>
      </div>
    </div>

    <div v-loading="loading" class="post-admin-grid-wrap">
      <div v-if="posts.length" class="post-admin-grid">
        <article v-for="post in posts" :key="post.pid" class="post-admin-card">
          <div class="card-cover" :class="{ 'cover-fallback': !post.images?.[0] }">
            <img v-if="post.images?.[0]" :src="post.images[0]" :alt="post.title" />
            <div class="cover-shade" />
            <span class="pid-badge">PID {{ post.pid }}</span>
            <span class="rating-badge"><el-icon><StarFilled /></el-icon>{{ Number(post.rating || 0).toFixed(1) }}</span>
            <span v-if="post.merchantName" class="merchant-badge"><el-icon><Shop /></el-icon>{{ post.merchantName }}</span>
            <span v-else class="merchant-badge no-merchant">未关联商家</span>
          </div>

          <div class="card-body">
            <div class="card-meta">
              <span>{{ timeAgo(post.createdAt) }}</span>
              <span>{{ post.commentCount || 0 }} 条评论</span>
              <span v-if="post.featured" class="featured-tag"><el-icon><StarFilled /></el-icon>站长精选</span>
              <span v-if="post.authorStatus === 'ANONYMIZED'" class="anon-tag">匿名</span>
            </div>
            <a :href="`#/posts/${post.pid}`" target="_blank" class="card-title">{{ post.title }}</a>
            <p class="card-excerpt">{{ excerpt(post.content, 74) }}</p>

            <div class="card-author">
              <UserAvatar :name="post.authorName" :src="post.authorAvatar" :size="26" />
              <span>{{ post.authorName }}</span>
              <span class="uid">UID {{ post.uid }}</span>
            </div>

            <div class="card-actions">
              <button class="card-action" type="button" @click="openMerchantDialog(post)">
                <el-icon><Switch /></el-icon>修改归属
              </button>
              <button
                class="card-action"
                type="button"
                :disabled="!post.sid"
                @click="unlinkPost(post)"
              >
                <el-icon><Link /></el-icon>解除关联
              </button>
              <button
                class="card-action featured-action"
                :class="{ active: post.featured }"
                type="button"
                @click="toggleFeatured(post)"
              >
                <el-icon><StarFilled /></el-icon>{{ post.featured ? '取消精华' : '设为精华' }}
              </button>
              <button class="card-action danger" type="button" @click="deletePost(post)">
                <el-icon><Delete /></el-icon>删除
              </button>
            </div>
          </div>
        </article>
      </div>

      <div v-else-if="!loading" class="table-empty post-empty">
        <el-icon><Document /></el-icon>
        <p>没有找到匹配的帖子</p>
        <button class="text-reset" type="button" @click="resetFilter">清除筛选</button>
      </div>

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

    <el-dialog v-model="merchantDialog" title="修改帖子归属" width="480px" :close-on-click-modal="false">
      <div v-if="editingPost" class="merchant-dialog">
        <div class="editing-post-preview">
          <span class="preview-cover">
            <img v-if="editingPost.images?.[0]" :src="editingPost.images[0]" alt="" />
          </span>
          <div>
            <strong>{{ editingPost.title }}</strong>
            <span>PID {{ editingPost.pid }} · 当前：{{ editingPost.merchantName || '未关联' }}</span>
          </div>
        </div>

        <el-form label-position="top">
          <el-form-item label="重新选择关联商家">
            <el-select
              v-model="selectedSid"
              filterable
              remote
              clearable
              reserve-keyword
              placeholder="搜索商家名称"
              :remote-method="searchMerchantOptions"
              :loading="merchantLoading"
              style="width: 100%"
            >
              <el-option
                v-for="merchant in merchantOptions"
                :key="merchant.sid"
                :label="merchant.name"
                :value="merchant.sid"
              >
                <div class="option-content">
                  <span>{{ merchant.name }}</span>
                  <small>{{ merchant.category }} · {{ Number(merchant.avgRating || 0).toFixed(1) }} 分</small>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>

        <div class="dialog-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>修改归属后，商家评分会立即按新关联重新计算。留空保存可解除当前关联。</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="merchantDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingMerchant" @click="saveMerchantChange">保存归属</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserAvatar from '@/components/UserAvatar.vue'
import { adminApi, merchantApi } from '@/api'
import { excerpt, timeAgo } from '@/utils/format'

const posts = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const keyword = ref('')
const appliedKeyword = ref('')
const merchantFilter = ref(null)
const featuredOnly = ref(false)
const filterMerchants = ref([])
const loading = ref(true)
const exporting = ref(false)

const merchantDialog = ref(false)
const editingPost = ref(null)
const selectedSid = ref(null)
const merchantOptions = ref([])
const merchantLoading = ref(false)
const savingMerchant = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await adminApi.posts({
      page: page.value,
      size,
      keyword: appliedKeyword.value || undefined,
      sid: merchantFilter.value || undefined,
      featured: featuredOnly.value || undefined
    })
    posts.value = data.list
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

function resetFilter() {
  keyword.value = ''
  appliedKeyword.value = ''
  merchantFilter.value = null
  featuredOnly.value = false
  page.value = 1
  load()
}

async function loadFilterMerchants() {
  try {
    filterMerchants.value = await merchantApi.options('')
  } catch {
    filterMerchants.value = []
  }
}

async function exportPosts() {
  exporting.value = true
  try {
    await adminApi.exportPosts(appliedKeyword.value)
    ElMessage.success('帖子数据已导出')
  } finally {
    exporting.value = false
  }
}

async function loadMerchantOptions(query = '') {
  merchantLoading.value = true
  try {
    merchantOptions.value = await merchantApi.options(query)
  } finally {
    merchantLoading.value = false
  }
}

function searchMerchantOptions(query) {
  loadMerchantOptions(query)
}

function openMerchantDialog(post) {
  editingPost.value = post
  selectedSid.value = post.sid || null
  merchantDialog.value = true
  loadMerchantOptions('')
}

async function saveMerchantChange() {
  if (!editingPost.value) return
  savingMerchant.value = true
  try {
    await adminApi.changePostMerchant(editingPost.value.pid, selectedSid.value || null)
    ElMessage.success(selectedSid.value ? '帖子归属已修改' : '帖子商家关联已解除')
    merchantDialog.value = false
    await load()
    await loadFilterMerchants()
  } finally {
    savingMerchant.value = false
  }
}

async function unlinkPost(post) {
  if (!post.sid) {
    ElMessage.info('该帖子当前没有关联商家')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定解除《${post.title}》与「${post.merchantName}」的关联吗？帖子仍会保留在社区。`,
      '解除商家关联',
      { confirmButtonText: '解除关联', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }
  await adminApi.unlinkPostMerchant(post.pid)
  ElMessage.success('已解除关联')
  await load()
}

async function toggleFeatured(post) {
  const next = !post.featured
  await adminApi.setPostFeatured(post.pid, next)
  ElMessage.success(next ? '已设为站长精选' : '已取消站长精选')
  if (!next && featuredOnly.value && posts.value.length === 1 && page.value > 1) {
    page.value -= 1
  }
  await load()
}

async function deletePost(post) {
  try {
    await ElMessageBox.confirm(
      `确定删除《${post.title}》吗？帖子及其下所有评论将一并隐藏，操作不可恢复。`,
      '强制删除帖子',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }
  await adminApi.deletePost(post.pid)
  ElMessage.success('帖子及其评论已删除')
  if (posts.value.length === 1 && page.value > 1) page.value -= 1
  await load()
}

onMounted(() => {
  load()
  loadFilterMerchants()
})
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

.head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.admin-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 9px 13px;
  border: 1px solid var(--ct-line);
  border-radius: 9px;
  background: var(--ct-surface);
  color: var(--ct-ink-soft);
  font-size: 9.5px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s ease;
}

.admin-action-btn:hover {
  border-color: var(--ct-primary);
  color: var(--ct-primary-deep);
}

.admin-action-btn.primary {
  border-color: var(--ct-ink);
  background: var(--ct-ink);
  color: #fff9ef;
}

.admin-action-btn.primary:hover {
  background: var(--ct-primary);
  border-color: var(--ct-primary);
  color: #fff;
}

.toolbar-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 12px 14px;
  margin-bottom: 16px;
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

.featured-filter {
  white-space: nowrap;
}

.featured-filter :deep(.el-checkbox__label) {
  color: var(--ct-ink-soft);
  font-size: 9.5px;
}

.featured-filter :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  border-color: #b47a22;
  background: #b47a22;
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

.merchant-filter {
  width: 170px;
}

.sort-select :deep(.el-select__wrapper) {
  min-height: 35px;
  font-size: 9.5px;
}

.post-admin-grid-wrap {
  min-height: 300px;
}

.post-admin-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.post-admin-card {
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: 15px;
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-xs);
  transition: box-shadow 0.25s ease, transform 0.25s ease;
}

.post-admin-card:hover {
  box-shadow: var(--ct-shadow-sm);
  transform: translateY(-2px);
}

.card-cover {
  position: relative;
  height: 155px;
  overflow: hidden;
  background: var(--ct-bg-deep);
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.post-admin-card:hover .card-cover img {
  transform: scale(1.03);
}

.cover-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(25, 18, 10, 0.3), transparent 45%, rgba(25, 18, 10, 0.3));
}

.pid-badge,
.rating-badge,
.merchant-badge {
  position: absolute;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 999px;
  font-size: 8px;
  font-weight: 650;
  backdrop-filter: blur(7px);
}

.pid-badge {
  top: 10px;
  left: 10px;
  background: rgba(27, 22, 15, 0.62);
  color: rgba(255, 249, 238, 0.85);
  font-family: "Consolas", monospace;
  letter-spacing: 0.03em;
}

.rating-badge {
  top: 10px;
  right: 10px;
  background: rgba(255, 251, 243, 0.9);
  color: var(--ct-primary-deep);
}

.rating-badge .el-icon {
  color: #d99a36;
}

.merchant-badge {
  left: 10px;
  bottom: 10px;
  max-width: calc(100% - 20px);
  overflow: hidden;
  background: rgba(255, 251, 243, 0.9);
  color: var(--ct-ink);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.merchant-badge .el-icon {
  color: var(--ct-primary);
}

.merchant-badge.no-merchant {
  background: rgba(255, 251, 243, 0.7);
  color: var(--ct-muted);
}

.card-body {
  padding: 13px 15px 12px;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--ct-muted);
  font-size: 8px;
}

.card-meta span + span::before {
  content: "·";
  margin-right: 8px;
}

.anon-tag {
  padding: 1px 5px;
  border-radius: 99px;
  background: #eee8dd;
  font-size: 7px;
}

.featured-tag {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 1px 5px;
  border-radius: 99px;
  background: #f5e7c8;
  color: #8b6427;
  font-size: 7px;
  font-weight: 700;
}

.featured-tag .el-icon {
  color: #c18a2e;
  font-size: 7px;
}

.card-title {
  display: -webkit-box;
  margin-top: 5px;
  overflow: hidden;
  font-size: 14px;
  font-weight: 750;
  line-height: 1.45;
  letter-spacing: -0.02em;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.card-title:hover {
  color: var(--ct-primary-deep);
}

.card-excerpt {
  margin: 5px 0 11px;
  overflow: hidden;
  color: var(--ct-muted);
  font-size: 9px;
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 6px;
  padding-top: 10px;
  border-top: 1px solid var(--ct-line);
  font-size: 9px;
}

.card-author > span:first-of-type {
  font-weight: 650;
}

.card-author .uid {
  margin-left: auto;
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 7.5px;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid var(--ct-line);
}

.card-action {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 5px 8px;
  border: 1px solid transparent;
  border-radius: 6px;
  background: transparent;
  color: var(--ct-muted);
  font-size: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.card-action:hover {
  border-color: var(--ct-line);
  background: var(--ct-surface-soft);
  color: var(--ct-ink);
}

.card-action:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.card-action.featured-action.active {
  border-color: rgba(180, 122, 34, 0.24);
  background: #f6ead0;
  color: #8b6427;
}

.card-action.danger {
  margin-left: auto;
  color: rgba(199, 68, 43, 0.7);
}

.card-action.danger:hover {
  border-color: rgba(199, 68, 43, 0.2);
  background: rgba(199, 68, 43, 0.06);
  color: var(--ct-danger);
}

.post-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  padding: 70px 0;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 15px;
  color: var(--ct-muted);
}

.post-empty .el-icon {
  font-size: 30px;
  color: #bba98d;
}

.post-empty p {
  margin: 0;
  font-size: 10px;
}

.text-reset {
  margin-top: 3px;
  border: 0;
  background: transparent;
  color: var(--ct-primary-deep);
  font-size: 9px;
  cursor: pointer;
}

.post-admin-grid-wrap :deep(.el-pagination) {
  margin-top: 20px;
}

.merchant-dialog {
  padding-top: 2px;
}

.editing-post-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px;
  margin-bottom: 17px;
  border-radius: 10px;
  background: var(--ct-surface-soft);
}

.preview-cover {
  display: block;
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
}

.preview-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.editing-post-preview > div {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.editing-post-preview strong {
  overflow: hidden;
  font-size: 10.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.editing-post-preview span {
  color: var(--ct-muted);
  font-size: 8px;
}

.merchant-dialog :deep(.el-form-item__label) {
  font-size: 10px;
}

.merchant-dialog :deep(.el-select__wrapper) {
  min-height: 42px;
}

.option-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.option-content small {
  color: var(--ct-muted);
  font-size: 8px;
}

.dialog-tip {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  padding: 9px 11px;
  border-radius: 8px;
  background: var(--ct-gold-soft);
  color: #8c672e;
  font-size: 8.5px;
  line-height: 1.65;
}

.dialog-tip .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
}

@media (max-width: 950px) {
  .post-admin-grid {
    grid-template-columns: 1fr;
  }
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

  .merchant-filter {
    width: 150px;
  }
}
</style>
