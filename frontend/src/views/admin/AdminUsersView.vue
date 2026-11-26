<template>
  <div class="admin-list-page">
    <div class="admin-page-head">
      <div>
        <p class="admin-eyebrow">USER MANAGEMENT</p>
        <h1>用户管理</h1>
        <p class="admin-sub">查看社区成员、内容贡献与账号状态，谨慎处理每一条内容。</p>
      </div>
      <div class="head-actions">
        <button class="admin-action-btn" type="button" :disabled="exporting" @click="exportUsers">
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
          placeholder="搜索用户名或昵称"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <button class="mini-search" type="button" @click="search">搜索</button>
      </div>
      <div class="filter-right">
        <span class="total-label">共 <b>{{ total }}</b> 位成员</span>
        <el-select v-model="sort" class="sort-select" @change="search">
          <el-option label="按 UID 排序" value="uid" />
          <el-option label="按昵称首字母" value="name" />
        </el-select>
      </div>
    </div>

    <div class="table-panel">
      <el-table v-loading="loading" :data="users" row-key="uid" class="admin-table">
        <el-table-column label="UID" width="100">
          <template #default="{ row }">
            <span class="uid-code">{{ row.uid }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成员" min-width="230">
          <template #default="{ row }">
            <div class="user-cell">
              <UserAvatar :name="row.nickname" :src="row.avatar" :size="35" />
              <div class="user-cell-info">
                <div class="name-row">
                  <strong>{{ row.nickname }}</strong>
                  <span v-if="row.status === 'ANONYMIZED'" class="status-mini">匿名</span>
                </div>
                <span>@{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="{ anonymized: row.status === 'ANONYMIZED' }">
              <i class="dot" />{{ row.status === 'ANONYMIZED' ? '已匿名' : '正常' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="内容贡献" width="150">
          <template #default="{ row }">
            <div class="contrib-cell">
              <span><el-icon><Document /></el-icon>{{ row.postCount || 0 }}</span>
              <span><el-icon><ChatDotRound /></el-icon>{{ row.commentCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            <span class="time-text">{{ formatDateTime(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="162" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <button class="action-text" type="button" @click="openDetail(row)">查看详情</button>
              <button v-if="row.status !== 'ANONYMIZED'" class="action-text danger" type="button" @click="openDelete(row)">删除</button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <el-icon><User /></el-icon>
            <p>没有找到匹配的用户</p>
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

    <el-drawer v-model="drawerVisible" size="560px" :with-header="false" class="user-detail-drawer">
      <div v-loading="detailLoading" class="drawer-inner">
        <template v-if="detail">
          <div class="drawer-head">
            <div class="drawer-head-title">
              <span class="admin-eyebrow">USER PROFILE</span>
              <h2>用户详情</h2>
            </div>
            <button class="icon-btn" type="button" @click="drawerVisible = false">
              <el-icon><Close /></el-icon>
            </button>
          </div>

          <div class="detail-user-card">
            <UserAvatar :name="detail.user.nickname" :src="detail.user.avatar" :size="58" ring />
            <div class="detail-user-main">
              <div class="detail-name-row">
                <h3>{{ detail.user.nickname }}</h3>
                <span v-if="detail.user.status === 'ANONYMIZED'" class="status-mini">已匿名</span>
              </div>
              <p>@{{ detail.user.username }} · UID {{ detail.user.uid }}</p>
              <span>{{ formatDate(detail.user.createdAt) }} 加入社区</span>
            </div>
            <div class="detail-stats">
              <div><strong>{{ detail.posts.length }}</strong><span>帖子</span></div>
              <div><strong>{{ detail.comments.length }}</strong><span>评论</span></div>
            </div>
          </div>

          <div class="detail-tabs">
            <button type="button" :class="{ active: detailTab === 'posts' }" @click="detailTab = 'posts'">
              发过的帖子 <span>{{ detail.posts.length }}</span>
            </button>
            <button type="button" :class="{ active: detailTab === 'comments' }" @click="detailTab = 'comments'">
              发过的评论 <span>{{ detail.comments.length }}</span>
            </button>
          </div>

          <div v-if="detailTab === 'posts'" class="detail-list">
            <a
              v-for="post in detail.posts"
              :key="post.pid"
              :href="`#/posts/${post.pid}`"
              target="_blank"
              class="detail-post-item"
            >
              <span class="detail-post-cover">
                <img v-if="post.images?.[0]" :src="post.images[0]" alt="" />
                <el-icon v-else><Dish /></el-icon>
              </span>
              <span class="detail-post-info">
                <strong>{{ post.title }}</strong>
                <span>{{ post.merchantName || '未关联商家' }} · {{ timeAgo(post.createdAt) }}</span>
              </span>
              <span class="detail-post-rating"><el-icon><StarFilled /></el-icon>{{ post.rating }}</span>
            </a>
            <div v-if="!detail.posts.length" class="drawer-empty">该用户还没有发布过帖子</div>
          </div>

          <div v-else class="detail-list">
            <a
              v-for="comment in detail.comments"
              :key="comment.cid"
              :href="`#/posts/${comment.pid}`"
              target="_blank"
              class="detail-comment-item"
            >
              <p>{{ comment.content }}</p>
              <span>{{ timeAgo(comment.createdAt) }} · 帖子 PID {{ comment.pid }}</span>
            </a>
            <div v-if="!detail.comments.length" class="drawer-empty">该用户还没有发表过评论</div>
          </div>

          <div class="drawer-footer">
            <button
              v-if="detail.user.status !== 'ANONYMIZED'"
              class="danger-outline-btn"
              type="button"
              @click="openDeleteFromDrawer"
            >
              <el-icon><Delete /></el-icon>删除该用户
            </button>
            <button class="close-text-btn" type="button" @click="drawerVisible = false">关闭</button>
          </div>
        </template>
      </div>
    </el-drawer>

    <el-dialog v-model="deleteDialog" title="删除用户" width="470px" :close-on-click-modal="false">
      <div v-if="deleteTarget" class="delete-dialog">
        <div class="delete-user-line">
          <UserAvatar :name="deleteTarget.nickname" :src="deleteTarget.avatar" :size="38" />
          <div>
            <strong>{{ deleteTarget.nickname }}</strong>
            <span>UID {{ deleteTarget.uid }} · {{ deleteTarget.postCount || 0 }} 篇帖子 / {{ deleteTarget.commentCount || 0 }} 条评论</span>
          </div>
        </div>

        <p class="delete-question">请选择删除方式，操作不可撤销：</p>

        <div class="mode-options">
          <button
            class="mode-option"
            :class="{ active: deleteMode === 'cascade' }"
            type="button"
            @click="deleteMode = 'cascade'"
          >
            <span class="radio-dot" />
            <span class="mode-content">
              <strong>连带删除全部内容</strong>
              <small>删除该用户，并删除其发布的所有帖子、评论，以及帖子下的全部评论。</small>
            </span>
          </button>
          <button
            class="mode-option"
            :class="{ active: deleteMode === 'anonymize' }"
            type="button"
            @click="deleteMode = 'anonymize'"
          >
            <span class="radio-dot" />
            <span class="mode-content">
              <strong>仅注销账号，保留内容</strong>
              <small>账号无法再登录，历史帖子与评论保留，作者显示为“匿名用户”。</small>
            </span>
          </button>
        </div>

        <div class="delete-warning">
          <el-icon><WarningFilled /></el-icon>
          <span>{{ deleteMode === 'cascade' ? '此操作会永久删除相关数据，无法恢复。' : '内容会保留在社区中，但作者将变为匿名。' }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="deleteDialog = false">取消</el-button>
        <el-button :type="deleteMode === 'cascade' ? 'danger' : 'primary'" :loading="deleting" @click="confirmDelete">
          {{ deleteMode === 'cascade' ? '确认连带删除' : '确认注销并匿名' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import UserAvatar from '@/components/UserAvatar.vue'
import { adminApi } from '@/api'
import { formatDate, formatDateTime, timeAgo } from '@/utils/format'

const users = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const appliedKeyword = ref('')
const sort = ref('uid')
const loading = ref(true)
const exporting = ref(false)

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const detailTab = ref('posts')

const deleteDialog = ref(false)
const deleteTarget = ref(null)
const deleteMode = ref('cascade')
const deleting = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await adminApi.users({
      page: page.value,
      size,
      keyword: appliedKeyword.value || undefined,
      sort: sort.value
    })
    users.value = data.list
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

async function exportUsers() {
  exporting.value = true
  try {
    await adminApi.exportUsers(appliedKeyword.value)
    ElMessage.success('用户数据已导出')
  } finally {
    exporting.value = false
  }
}

async function openDetail(row) {
  drawerVisible.value = true
  detailTab.value = 'posts'
  detail.value = null
  detailLoading.value = true
  try {
    detail.value = await adminApi.userDetail(row.uid)
  } finally {
    detailLoading.value = false
  }
}

function openDelete(row) {
  deleteTarget.value = row
  deleteMode.value = 'cascade'
  deleteDialog.value = true
}

function openDeleteFromDrawer() {
  if (!detail.value) return
  openDelete(detail.value.user)
  drawerVisible.value = false
}

async function confirmDelete() {
  if (!deleteTarget.value || deleting.value) return
  deleting.value = true
  try {
    await adminApi.deleteUser(deleteTarget.value.uid, deleteMode.value)
    ElMessage.success(deleteMode.value === 'cascade' ? '用户及关联内容已删除' : '账号已注销，内容已匿名保留')
    deleteDialog.value = false
    drawVisibleReset()
    if (users.value.length === 1 && page.value > 1) page.value -= 1
    await load()
  } finally {
    deleting.value = false
  }
}

function drawVisibleReset() {
  drawerVisible.value = false
  detail.value = null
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
  width: 135px;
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
  letter-spacing: 0.03em;
  background: transparent;
}

.admin-table :deep(td.el-table__cell) {
  padding: 11px 0;
  border-bottom: 1px solid var(--ct-line);
}

.admin-table :deep(.cell) {
  line-height: 1.4;
}

.uid-code {
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 9px;
  letter-spacing: 0.02em;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 9px;
}

.user-cell-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 5px;
}

.name-row strong {
  font-size: 11px;
  font-weight: 700;
}

.user-cell-info > span {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.status-mini {
  padding: 1px 5px;
  border-radius: 99px;
  background: #eee8dd;
  color: var(--ct-muted);
  font-size: 7px;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 8px;
  border-radius: 999px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 8px;
  font-weight: 600;
}

.status-tag .dot {
  width: 4px;
  height: 4px;
  background: currentColor;
}

.status-tag.anonymized {
  background: #eee8dd;
  color: var(--ct-muted);
}

.contrib-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.contrib-cell span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: var(--ct-ink-soft);
  font-size: 9.5px;
}

.contrib-cell .el-icon {
  color: var(--ct-muted);
  font-size: 10px;
}

.time-text {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.row-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 9px;
}

.action-text {
  padding: 3px 2px;
  border: 0;
  background: transparent;
  color: var(--ct-green);
  font-size: 9px;
  font-weight: 600;
  cursor: pointer;
}

.action-text:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.action-text.danger {
  color: var(--ct-danger);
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

.drawer-inner {
  min-height: 300px;
}

.drawer-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 18px;
}

.drawer-head-title h2 {
  margin: 5px 0 0;
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.04em;
}

.detail-user-card {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 17px;
  border: 1px solid var(--ct-line);
  border-radius: 14px;
  background: var(--ct-surface-soft);
}

.detail-user-main {
  flex: 1;
  min-width: 0;
}

.detail-name-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.detail-name-row h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
}

.detail-user-main p {
  margin: 3px 0 2px;
  color: var(--ct-muted);
  font-size: 9px;
}

.detail-user-main > span {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.detail-stats {
  display: flex;
  border-left: 1px solid var(--ct-line);
}

.detail-stats div {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 48px;
}

.detail-stats strong {
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 18px;
  line-height: 1.1;
}

.detail-stats span {
  color: var(--ct-muted);
  font-size: 8px;
}

.detail-tabs {
  display: flex;
  gap: 4px;
  margin: 20px 0 8px;
  padding-bottom: 7px;
  border-bottom: 1px solid var(--ct-line);
}

.detail-tabs button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 7px 11px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--ct-muted);
  font-size: 10px;
  font-weight: 600;
  cursor: pointer;
}

.detail-tabs button span {
  display: grid;
  place-items: center;
  min-width: 15px;
  height: 15px;
  padding: 0 3px;
  border-radius: 99px;
  background: var(--ct-bg-deep);
  font-size: 7.5px;
}

.detail-tabs button.active {
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
}

.detail-list {
  max-height: calc(100vh - 390px);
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
  width: 43px;
  height: 43px;
  overflow: hidden;
  border-radius: 9px;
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
  gap: 3px;
  min-width: 0;
}

.detail-post-info strong {
  overflow: hidden;
  font-size: 10.5px;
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

.detail-comment-item {
  display: block;
  padding: 11px 0;
  border-bottom: 1px solid var(--ct-line);
}

.detail-comment-item p {
  margin: 0 0 4px;
  color: var(--ct-ink-soft);
  font-size: 10.5px;
  line-height: 1.7;
}

.detail-comment-item span {
  color: var(--ct-muted);
  font-size: 8px;
}

.drawer-empty {
  padding: 35px 0;
  color: var(--ct-muted);
  font-size: 9.5px;
  text-align: center;
}

.drawer-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid var(--ct-line);
}

.danger-outline-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border: 1px solid rgba(199, 68, 43, 0.24);
  border-radius: 8px;
  background: rgba(199, 68, 43, 0.05);
  color: var(--ct-danger);
  font-size: 9px;
  cursor: pointer;
}

.close-text-btn {
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-size: 9.5px;
  cursor: pointer;
}

.delete-dialog {
  padding-top: 3px;
}

.delete-user-line {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px;
  border-radius: 11px;
  background: var(--ct-surface-soft);
}

.delete-user-line > div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.delete-user-line strong {
  font-size: 12px;
}

.delete-user-line span {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.delete-question {
  margin: 18px 0 10px;
  color: var(--ct-ink-soft);
  font-size: 10.5px;
  font-weight: 650;
}

.mode-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mode-option {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 12px;
  border: 1px solid var(--ct-line);
  border-radius: 10px;
  background: transparent;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s ease;
}

.mode-option:hover {
  border-color: var(--ct-line-strong);
  background: var(--ct-surface-soft);
}

.mode-option.active {
  border-color: var(--ct-primary);
  background: var(--ct-primary-soft);
}

.radio-dot {
  flex: 0 0 auto;
  width: 14px;
  height: 14px;
  margin-top: 2px;
  border: 1.5px solid #c7baa5;
  border-radius: 50%;
  background: #fff;
  transition: all 0.2s ease;
}

.mode-option.active .radio-dot {
  border: 4px solid var(--ct-primary);
}

.mode-content {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.mode-content strong {
  font-size: 10.5px;
  font-weight: 700;
}

.mode-content small {
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.6;
}

.delete-warning {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 14px;
  padding: 9px 11px;
  border-radius: 8px;
  background: #fdf0eb;
  color: var(--ct-danger);
  font-size: 8.5px;
  line-height: 1.6;
}

.delete-warning .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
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
    min-width: 730px;
  }
}
</style>
