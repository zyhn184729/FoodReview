<template>
  <div class="admin-list-page">
    <div class="admin-page-head">
      <div>
        <p class="admin-eyebrow">COMMENT MANAGEMENT</p>
        <h1>评论管理</h1>
        <p class="admin-sub">审核社区讨论，处理不友善或违规评论。删除后各端会立即隐藏该评论。</p>
      </div>
      <div class="head-actions">
        <button class="admin-action-btn" type="button" :disabled="exporting" @click="exportComments">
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
          placeholder="搜索评论内容、作者或帖子标题"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <button class="mini-search" type="button" @click="search">搜索</button>
      </div>
      <div class="filter-right">
        <span class="total-label">
          共 <b>{{ total }}</b> 条评论
          <span v-if="appliedPid" class="filter-chip">帖子 {{ appliedPid }}<el-icon @click="clearPid"><Close /></el-icon></span>
        </span>
        <el-input
          v-model="pidFilter"
          class="pid-filter"
          placeholder="帖子 PID"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Document /></el-icon></template>
        </el-input>
      </div>
    </div>

    <div v-loading="loading" class="comment-admin-wrap">
      <div v-if="comments.length" class="comment-admin-grid">
        <article v-for="comment in comments" :key="comment.cid" class="comment-admin-card">
          <div class="comment-topline">
            <span class="cid-badge">CID {{ comment.cid }}</span>
            <span class="comment-time" :title="formatDateTime(comment.createdAt)">{{ timeAgo(comment.createdAt) }}</span>
            <span v-if="comment.authorStatus === 'ANONYMIZED'" class="anon-tag">匿名用户</span>
          </div>

          <div class="comment-quote">
            <span class="quote-mark">“</span>
            <p>{{ comment.content }}</p>
          </div>

          <a
            :href="`#/posts/${comment.pid}`"
            target="_blank"
            rel="noopener"
            class="post-link"
            title="在新窗口查看原帖"
          >
            <span class="post-link-icon"><el-icon><Document /></el-icon></span>
            <span class="post-link-copy">
              <small>评论于</small>
              <strong>{{ comment.postTitle }}</strong>
            </span>
            <span class="post-link-meta">PID {{ comment.pid }}<el-icon><TopRight /></el-icon></span>
          </a>

          <div class="comment-footer">
            <div class="comment-author">
              <UserAvatar :name="comment.authorName" :src="comment.authorAvatar" :size="30" />
              <div>
                <strong>{{ comment.authorName }}</strong>
                <span>UID {{ comment.uid }}</span>
              </div>
            </div>
            <div class="comment-actions">
              <a :href="`#/posts/${comment.pid}`" target="_blank" rel="noopener" class="view-link">
                <el-icon><View /></el-icon>查看原帖
              </a>
              <button class="delete-btn" type="button" @click="deleteComment(comment)">
                <el-icon><Delete /></el-icon>删除
              </button>
            </div>
          </div>
        </article>
      </div>

      <div v-else-if="!loading" class="comment-empty">
        <span class="empty-mark"><el-icon><ChatDotSquare /></el-icon></span>
        <h3>没有找到匹配的评论</h3>
        <p>换一个关键词或 PID 试试，也可以清除筛选查看全部评论。</p>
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
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserAvatar from '@/components/UserAvatar.vue'
import { adminApi } from '@/api'
import { formatDateTime, timeAgo } from '@/utils/format'

const comments = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const appliedKeyword = ref('')
const pidFilter = ref('')
const appliedPid = ref(null)
const loading = ref(true)
const exporting = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await adminApi.comments({
      page: page.value,
      size,
      keyword: appliedKeyword.value || undefined,
      pid: appliedPid.value || undefined
    })
    comments.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  const rawPid = String(pidFilter.value || '').trim()
  if (rawPid && !/^\d+$/.test(rawPid)) {
    ElMessage.warning('帖子 PID 应为数字')
    return
  }
  appliedKeyword.value = keyword.value.trim()
  appliedPid.value = rawPid ? Number(rawPid) : null
  page.value = 1
  load()
}

function clearPid() {
  pidFilter.value = ''
  appliedPid.value = null
  page.value = 1
  load()
}

function resetFilter() {
  keyword.value = ''
  appliedKeyword.value = ''
  pidFilter.value = ''
  appliedPid.value = null
  page.value = 1
  load()
}

async function exportComments() {
  exporting.value = true
  try {
    await adminApi.exportComments(appliedKeyword.value, appliedPid.value)
    ElMessage.success('评论数据已导出')
  } finally {
    exporting.value = false
  }
}

async function deleteComment(comment) {
  const preview = comment.content.length > 46
    ? `${comment.content.slice(0, 46)}…`
    : comment.content
  try {
    await ElMessageBox.confirm(
      `确定删除这条评论吗？\n\n“${preview}”\n\n删除后用户端和管理端都将不再展示，且无法恢复。`,
      '删除评论',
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
  await adminApi.deleteComment(comment.cid)
  ElMessage.success('评论已删除')
  if (comments.value.length === 1 && page.value > 1) {
    page.value -= 1
    await load()
  } else {
    comments.value = comments.value.filter((item) => item.cid !== comment.cid)
    total.value = Math.max(0, total.value - 1)
  }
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
  max-width: 430px;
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
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: var(--ct-muted);
  font-size: 9px;
  white-space: nowrap;
}

.total-label b {
  color: var(--ct-primary-deep);
  font-size: 11px;
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 3px 7px;
  border-radius: 999px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 7.5px;
}

.filter-chip .el-icon {
  font-size: 8px;
  cursor: pointer;
}

.pid-filter {
  width: 130px;
}

.pid-filter :deep(.el-input__wrapper) {
  min-height: 35px;
  border-radius: 8px;
  font-size: 9.5px;
}

.comment-admin-wrap {
  min-height: 300px;
}

.comment-admin-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 15px;
}

.comment-admin-card {
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 17px 18px 14px;
  border: 1px solid var(--ct-line);
  border-radius: 15px;
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-xs);
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.comment-admin-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 18px;
  right: 18px;
  height: 2px;
  border-radius: 0 0 3px 3px;
  background: linear-gradient(90deg, transparent, rgba(226, 91, 53, 0.45), transparent);
  opacity: 0;
  transition: opacity 0.25s ease;
}

.comment-admin-card:hover {
  transform: translateY(-2px);
  border-color: rgba(58, 45, 27, 0.16);
  box-shadow: var(--ct-shadow-sm);
}

.comment-admin-card:hover::before {
  opacity: 1;
}

.comment-topline {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cid-badge {
  padding: 3px 8px;
  border-radius: 999px;
  background: var(--ct-bg);
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 8px;
  letter-spacing: 0.02em;
}

.comment-time {
  color: var(--ct-muted);
  font-size: 8px;
}

.anon-tag {
  margin-left: auto;
  padding: 2px 6px;
  border-radius: 99px;
  background: #eee8dd;
  color: var(--ct-muted);
  font-size: 7px;
}

.comment-quote {
  display: flex;
  gap: 7px;
  padding: 12px 0 13px;
}

.quote-mark {
  flex: 0 0 auto;
  color: rgba(226, 91, 53, 0.35);
  font-family: Georgia, serif;
  font-size: 34px;
  font-weight: 700;
  line-height: 0.9;
}

.comment-quote p {
  flex: 1;
  margin: 0;
  color: var(--ct-ink);
  font-size: 12px;
  line-height: 1.85;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-link {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 9px 10px;
  border: 1px solid transparent;
  border-radius: 9px;
  background: var(--ct-surface-soft);
  transition: all 0.2s ease;
}

.post-link:hover {
  border-color: var(--ct-line);
  background: var(--ct-bg);
}

.post-link-icon {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: var(--ct-gold-soft);
  color: #a4772f;
  font-size: 13px;
}

.post-link-copy {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  gap: 1px;
}

.post-link-copy small {
  color: var(--ct-muted);
  font-size: 7px;
}

.post-link-copy strong {
  overflow: hidden;
  color: var(--ct-ink-soft);
  font-size: 9.5px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.post-link-meta {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  flex: 0 0 auto;
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 7px;
}

.post-link-meta .el-icon {
  font-size: 8px;
}

.comment-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 12px;
}

.comment-author {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.comment-author > div {
  display: flex;
  flex-direction: column;
  min-width: 0;
  line-height: 1.35;
}

.comment-author strong {
  max-width: 110px;
  overflow: hidden;
  font-size: 9.5px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.comment-author span {
  color: var(--ct-muted);
  font-family: "Consolas", monospace;
  font-size: 7px;
}

.comment-actions {
  display: flex;
  align-items: center;
  gap: 3px;
  flex: 0 0 auto;
}

.view-link {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 5px 7px;
  border-radius: 6px;
  color: var(--ct-muted);
  font-size: 8px;
  transition: all 0.2s ease;
}

.view-link:hover {
  background: var(--ct-bg);
  color: var(--ct-ink);
}

.delete-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 5px 7px;
  border: 1px solid transparent;
  border-radius: 6px;
  background: transparent;
  color: rgba(199, 68, 43, 0.72);
  font-size: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.delete-btn:hover {
  border-color: rgba(199, 68, 43, 0.2);
  background: rgba(199, 68, 43, 0.06);
  color: var(--ct-danger);
}

.comment-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  padding: 70px 0;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 15px;
  color: var(--ct-muted);
}

.empty-mark {
  display: grid;
  place-items: center;
  width: 58px;
  height: 58px;
  margin-bottom: 5px;
  border-radius: 18px;
  background: var(--ct-gold-soft);
  color: #a37831;
  font-size: 25px;
}

.comment-empty h3 {
  margin: 0;
  color: var(--ct-ink);
  font-size: 14px;
}

.comment-empty p {
  margin: 0;
  font-size: 9.5px;
}

.text-reset {
  margin-top: 5px;
  padding: 6px 12px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: var(--ct-surface);
  color: var(--ct-primary-deep);
  font-size: 9px;
  cursor: pointer;
}

.comment-admin-wrap :deep(.el-pagination) {
  margin-top: 20px;
}

@media (max-width: 1100px) {
  .comment-admin-grid {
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

  .total-label {
    flex-wrap: wrap;
  }
}

@media (max-width: 560px) {
  .pid-filter {
    width: 112px;
  }

  .pid-filter :deep(.el-input__inner) {
    font-size: 9px;
  }

  .comment-admin-card {
    padding: 14px 13px 12px;
  }

  .comment-actions .view-link {
    display: none;
  }
}
</style>
