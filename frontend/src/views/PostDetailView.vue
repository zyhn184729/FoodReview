<template>
  <div class="post-page page-main">
    <div class="container">
      <div class="breadcrumb">
        <router-link to="/"><el-icon><House /></el-icon>推荐</router-link>
        <span>/</span>
        <router-link v-if="post?.merchantName" :to="`/merchants/${post.sid}`">{{ post.merchantName }}</router-link>
        <span v-else>食评详情</span>
        <span>/</span>
        <span class="current">这篇评价</span>
      </div>

      <div v-if="loading" class="detail-loading">
        <div class="article-skeleton shimmer" />
      </div>

      <EmptyState
        v-else-if="notFound"
        icon="DocumentDelete"
        title="这篇食评不在了"
        description="它可能已被作者或管理员删除，去推荐流看看别的好味道吧。"
      >
        <router-link to="/" class="ct-btn is-sm">回到推荐</router-link>
      </EmptyState>

      <div v-else-if="post" class="detail-layout">
        <main class="article-column">
          <article class="article-card surface-card">
            <header class="article-head">
              <div class="article-labels">
                <router-link
                  v-if="post.merchantName"
                  :to="`/merchants/${post.sid}`"
                  class="merchant-label"
                >
                  <el-icon><Shop /></el-icon>{{ post.merchantName }}
                  <el-icon class="arrow"><Right /></el-icon>
                </router-link>
                <span v-else class="merchant-label is-plain">未关联商家</span>
                <span v-if="post.featured" class="featured-label">
                  <el-icon><StarFilled /></el-icon>站长精选
                </span>
                <span v-if="post.authorStatus === 'ANONYMIZED'" class="anonymous-label">匿名内容</span>
              </div>

              <h1 class="article-title">{{ post.title }}</h1>

              <div class="article-meta">
                <div class="meta-author">
                  <UserAvatar :name="post.authorName" :src="post.authorAvatar" :size="44" ring />
                  <div>
                    <strong>{{ post.authorName }}</strong>
                    <span>{{ formatDateTime(post.createdAt) }} 发布 · UID {{ post.uid }}</span>
                  </div>
                </div>
                <div class="meta-right">
                  <div class="rating-block">
                    <span class="rating-score">{{ Number(post.rating || 0).toFixed(1) }}</span>
                    <div>
                      <RatingStars :rating="post.rating" :size="13" :show-value="false" />
                      <small>{{ ratingLabel(post.rating) }}</small>
                    </div>
                  </div>
                  <button class="icon-btn share-btn" type="button" title="复制链接" @click="copyLink">
                    <el-icon><Link /></el-icon>
                  </button>
                </div>
              </div>
            </header>

            <div v-if="post.images?.length" class="post-gallery" :class="`count-${Math.min(post.images.length, 3)}`">
              <el-image
                v-for="(image, index) in post.images"
                :key="image"
                :src="image"
                fit="cover"
                :preview-src-list="post.images"
                :initial-index="index"
                preview-teleported
                hide-on-click-modal
                lazy
              />
            </div>

            <div class="article-body">
              <p>{{ post.content }}</p>
            </div>

            <div class="article-actions">
              <div class="action-note">
                <el-icon><CircleCheck /></el-icon>
                这是一条真实 UGC 评价，不代表平台交易推荐
              </div>
              <div class="action-buttons">
                <button class="text-action" type="button" @click="copyLink">
                  <el-icon><Share /></el-icon>分享
                </button>
                <button
                  v-if="isPostOwner"
                  class="text-action"
                  type="button"
                  @click="editPost"
                >
                  <el-icon><EditPen /></el-icon>修改帖子
                </button>
                <button
                  v-if="isPostOwner"
                  class="text-action danger"
                  type="button"
                  @click="removePost"
                >
                  <el-icon><Delete /></el-icon>删除帖子
                </button>
              </div>
            </div>
          </article>

          <section class="comments-card surface-card">
            <div class="comments-head">
              <div>
                <h2>评论 <span>{{ comments.length }}</span></h2>
                <p>按时间正序排列 · 友善交流，对事不对人</p>
              </div>
              <span class="live-status" :class="{ on: connected }">
                <i class="dot" />{{ connected ? '实时更新' : '连接中' }}
              </span>
            </div>

            <div v-if="auth.isLoggedIn" class="comment-editor">
              <UserAvatar :name="auth.nickname" :src="auth.user?.avatar" :size="38" />
              <div class="editor-main">
                <el-input
                  v-model="commentContent"
                  type="textarea"
                  :rows="3"
                  maxlength="500"
                  show-word-limit
                  resize="none"
                  placeholder="说点什么吧，你的评论也许能帮到下一位同学…"
                  @keydown.ctrl.enter.prevent="submitComment"
                />
                <div class="editor-footer">
                  <span class="editor-tip"><el-icon><InfoFilled /></el-icon>Ctrl + Enter 快速发布</span>
                  <button class="ct-btn is-sm" type="button" :disabled="commenting" @click="submitComment">
                    <el-icon v-if="commenting" class="is-loading"><Loading /></el-icon>
                    {{ commenting ? '发布中' : '发布评论' }}
                  </button>
                </div>
              </div>
            </div>

            <div v-else class="login-comment">
              <div class="login-comment-icon"><el-icon><ChatDotRound /></el-icon></div>
              <div>
                <strong>登录后参与讨论</strong>
                <p>和同学们聊聊这家店，分享你的真实体验。</p>
              </div>
              <button class="ct-btn is-sm" type="button" @click="goLogin">登录 / 注册</button>
            </div>

            <div v-if="commentsLoading" class="comments-loading">
              <el-icon class="is-loading"><Loading /></el-icon>加载评论中…
            </div>

            <div v-else-if="comments.length" class="comment-list">
              <div v-for="comment in comments" :key="comment.cid" class="comment-item">
                <UserAvatar :name="comment.authorName" :src="comment.authorAvatar" :size="37" />
                <div class="comment-main">
                  <div class="comment-head">
                    <div class="comment-author">
                      <strong>{{ comment.authorName }}</strong>
                      <span v-if="comment.authorStatus === 'ANONYMIZED'" class="anon-mini">匿名</span>
                      <span class="comment-time">{{ timeAgo(comment.createdAt) }}</span>
                    </div>
                    <button
                      v-if="comment.uid === auth.uid"
                      class="comment-delete"
                      type="button"
                      @click="removeComment(comment)"
                    >
                      删除
                    </button>
                  </div>
                  <p>{{ comment.content }}</p>
                </div>
              </div>
            </div>

            <div v-else class="no-comments">
              <el-icon><CoffeeCup /></el-icon>
              <p>还没有评论。坐下来说两句，沙发就是你的。</p>
            </div>
          </section>
        </main>

        <aside class="article-aside">
          <div v-if="post.merchantName" class="merchant-aside surface-card">
            <div class="merchant-aside-image">
              <img v-if="merchant?.image" :src="merchant.image" :alt="post.merchantName" />
              <span class="aside-category">{{ merchant?.category || '商家' }}</span>
            </div>
            <div class="merchant-aside-body">
              <span class="aside-kicker">THE PLACE</span>
              <h3>{{ post.merchantName }}</h3>
              <div class="merchant-aside-score">
                <strong>{{ Number(merchant?.avgRating || 0).toFixed(1) }}</strong>
                <RatingStars :rating="merchant?.avgRating" :size="11" :show-value="false" />
                <span>{{ merchant?.postCount || 0 }} 篇食评</span>
              </div>
              <p>{{ merchant?.description || '一家值得被认真记录的校园周边小店。' }}</p>
              <router-link :to="`/merchants/${post.sid}`" class="merchant-aside-link">
                查看商家详情 <el-icon><Right /></el-icon>
              </router-link>
            </div>
          </div>

          <div v-else class="merchant-aside no-merchant surface-card">
            <div class="no-merchant-icon"><el-icon><Shop /></el-icon></div>
            <h3>这条评价暂未关联商家</h3>
            <p>作者可能还没找到对应店铺，或者管理员已解除关联。</p>
          </div>

          <div class="author-aside surface-card">
            <span class="aside-kicker">ABOUT THE AUTHOR</span>
            <div class="author-aside-head">
              <UserAvatar :name="post.authorName" :src="post.authorAvatar" :size="43" />
              <div>
                <strong>{{ post.authorName }}</strong>
                <span>矿大食评人</span>
              </div>
            </div>
            <p>“今天的这顿饭，值得被认真记录。”</p>
            <div class="author-aside-meta">
              <span><el-icon><Calendar /></el-icon>{{ formatDate(post.createdAt) }}</span>
              <span><el-icon><ChatDotRound /></el-icon>{{ comments.length }} 条评论</span>
            </div>
          </div>

          <div v-if="relatedPosts.length" class="related-aside surface-card">
            <div class="related-head">
              <h3>同店食评</h3>
              <span>{{ post.merchantName }}</span>
            </div>
            <router-link
              v-for="related in relatedPosts"
              :key="related.pid"
              :to="`/posts/${related.pid}`"
              class="related-item"
            >
              <span class="related-cover">
                <img v-if="related.images?.[0]" :src="related.images[0]" alt="" />
              </span>
              <span class="related-info">
                <strong>{{ related.title }}</strong>
                <small>{{ Number(related.rating).toFixed(1) }} 星 · {{ timeAgo(related.createdAt) }}</small>
              </span>
              <el-icon><Right /></el-icon>
            </router-link>
          </div>

          <div class="aside-tip">
            <el-icon><Warning /></el-icon>
            <p>如果发现不实或违规内容，可联系管理员处理。请理性表达，尊重每一位同学。</p>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import UserAvatar from '@/components/UserAvatar.vue'
import RatingStars from '@/components/RatingStars.vue'
import EmptyState from '@/components/EmptyState.vue'
import { merchantApi, postApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useRealtime } from '@/composables/useRealtime'
import { formatDate, formatDateTime, ratingLabel, timeAgo } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const post = ref(null)
const merchant = ref(null)
const comments = ref([])
const relatedPosts = ref([])
const loading = ref(true)
const notFound = ref(false)
const commentsLoading = ref(true)
const commentContent = ref('')
const commenting = ref(false)

const pid = computed(() => Number(route.params.pid))
const isPostOwner = computed(() => auth.isLoggedIn && post.value && Number(post.value.uid) === Number(auth.uid))

const { connected } = useRealtime((message) => {
  if (message.type === 'NEW_COMMENT' && Number(message.pid) === pid.value) {
    const comment = message.data
    if (!comment || comments.value.some((item) => item.cid === comment.cid)) return
    comments.value.push(comment)
    if (comment.uid !== auth.uid) {
      ElNotification({
        title: '收到一条新评论',
        message: `${comment.authorName}：${comment.content.slice(0, 32)}${comment.content.length > 32 ? '…' : ''}`,
        type: 'info',
        duration: 3000
      })
    }
    if (post.value) post.value.commentCount = comments.value.length
  }
  if (message.type === 'COMMENT_DELETED' && Number(message.pid) === pid.value) {
    comments.value = comments.value.filter((item) => item.cid !== Number(message.cid))
    if (post.value) post.value.commentCount = comments.value.length
  }
})

async function loadDetail() {
  loading.value = true
  notFound.value = false
  commentsLoading.value = true
  try {
    const [postData, commentData] = await Promise.all([
      postApi.detail(pid.value),
      postApi.comments(pid.value)
    ])
    post.value = postData
    comments.value = commentData
    commentsLoading.value = false
    if (postData.sid) {
      loadMerchantAndRelated(postData.sid)
    }
  } catch {
    notFound.value = true
  } finally {
    loading.value = false
    commentsLoading.value = false
  }
}

async function loadMerchantAndRelated(sid) {
  try {
    merchant.value = await merchantApi.detail(sid)
    const data = await merchantApi.posts(sid, { page: 1, size: 4 })
    relatedPosts.value = data.list.filter((item) => item.pid !== pid.value).slice(0, 3)
  } catch {
    // 商家信息加载失败不影响正文
  }
}

async function submitComment() {
  if (!auth.isLoggedIn) {
    goLogin()
    return
  }
  const content = commentContent.value.trim()
  if (!content) {
    ElMessage.warning('先写点什么再发布吧')
    return
  }
  if (commenting.value) return
  commenting.value = true
  try {
    const comment = await postApi.addComment(pid.value, { content })
    if (!comments.value.some((item) => item.cid === comment.cid)) {
      comments.value.push(comment)
    }
    commentContent.value = ''
    if (post.value) post.value.commentCount = comments.value.length
    ElMessage.success('评论发布成功')
  } finally {
    commenting.value = false
  }
}

function editPost() {
  router.push({ name: 'post-edit', params: { pid: pid.value } })
}

async function removePost() {
  try {
    await ElMessageBox.confirm(
      '删除后帖子与全部评论将不再展示，且无法恢复。确定删除吗？',
      '删除这条评价',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '再想想',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }
  await postApi.remove(pid.value)
  ElMessage.success('帖子已删除')
  router.replace('/')
}

async function removeComment(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  await postApi.deleteComment(comment.cid)
  comments.value = comments.value.filter((item) => item.cid !== comment.cid)
  if (post.value) post.value.commentCount = comments.value.length
  ElMessage.success('评论已删除')
}

async function copyLink() {
  try {
    await navigator.clipboard.writeText(location.href)
    ElMessage.success('链接已复制，可以分享给同学了')
  } catch {
    ElMessage.info(location.href)
  }
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: route.fullPath } })
}

onMounted(loadDetail)
watch(pid, () => {
  if (Number.isFinite(pid.value)) loadDetail()
})
</script>

<style scoped>
.post-page {
  overflow: hidden;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: 17px;
  color: var(--ct-muted);
  font-size: 10.5px;
}

.breadcrumb a {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  transition: color 0.2s ease;
}

.breadcrumb a:hover {
  color: var(--ct-primary);
}

.breadcrumb .current {
  color: var(--ct-ink-soft);
}

.detail-loading {
  padding: 10px 0;
}

.article-skeleton {
  height: 540px;
  border-radius: var(--ct-radius);
  background: #eee6da;
}

.shimmer {
  position: relative;
  overflow: hidden;
}

.shimmer::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.45), transparent);
  transform: translateX(-100%);
  animation: shimmer 1.6s infinite;
}

@keyframes shimmer {
  100% { transform: translateX(100%); }
}

.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 306px;
  gap: 32px;
  align-items: start;
}

.article-card {
  overflow: hidden;
  margin-bottom: 22px;
}

.article-head {
  padding: 34px 38px 26px;
}

.article-labels {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 17px;
}

.merchant-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 11px;
  border: 1px solid rgba(226, 91, 53, 0.2);
  border-radius: 999px;
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
  font-size: 10.5px;
  font-weight: 700;
  transition: all 0.2s ease;
}

.merchant-label:hover {
  background: var(--ct-primary);
  color: #fff;
}

.merchant-label .arrow {
  font-size: 9px;
}

.merchant-label.is-plain {
  border-color: var(--ct-line);
  background: var(--ct-bg);
  color: var(--ct-muted);
}

.anonymous-label {
  padding: 4px 9px;
  border-radius: 999px;
  background: #eee8dd;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.featured-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 10px;
  border: 1px solid rgba(176, 122, 46, 0.24);
  border-radius: 999px;
  background: #f7ecd4;
  color: #8c6427;
  font-size: 10px;
  font-weight: 750;
}

.featured-label .el-icon {
  color: #c89436;
}

.article-title {
  margin: 0 0 25px;
  font-size: clamp(30px, 3.5vw, 43px);
  font-weight: 850;
  line-height: 1.28;
  letter-spacing: -0.045em;
}

.article-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--ct-line);
}

.meta-author {
  display: flex;
  align-items: center;
  gap: 11px;
}

.meta-author > div {
  display: flex;
  flex-direction: column;
  line-height: 1.45;
}

.meta-author strong {
  font-size: 13px;
  font-weight: 750;
}

.meta-author span {
  color: var(--ct-muted);
  font-size: 9.5px;
}

.meta-right {
  display: flex;
  align-items: center;
  gap: 11px;
}

.rating-block {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 13px;
  border: 1px solid var(--ct-line);
  border-radius: 13px;
  background: var(--ct-surface-soft);
}

.rating-score {
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.04em;
}

.rating-block > div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.rating-block small {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.share-btn {
  width: 37px;
  height: 37px;
  font-size: 14px;
}

.post-gallery {
  display: grid;
  grid-template-columns: 1fr;
  gap: 5px;
  padding: 0 38px;
}

.post-gallery :deep(.el-image) {
  width: 100%;
  overflow: hidden;
  border-radius: 12px;
  background: var(--ct-bg-deep);
  cursor: zoom-in;
}

.post-gallery :deep(.el-image img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.post-gallery :deep(.el-image:hover img) {
  transform: scale(1.02);
}

.post-gallery.count-1 :deep(.el-image) {
  aspect-ratio: 16 / 9;
}

.post-gallery.count-2,
.post-gallery.count-3 {
  grid-template-columns: 1fr 1fr;
}

.post-gallery.count-2 :deep(.el-image),
.post-gallery.count-3 :deep(.el-image) {
  aspect-ratio: 4 / 3;
}

.post-gallery.count-3 :deep(.el-image:first-child) {
  grid-row: span 2;
  aspect-ratio: auto;
}

.article-body {
  padding: 28px 38px 30px;
}

.article-body p {
  margin: 0;
  color: var(--ct-ink-soft);
  font-size: 15px;
  line-height: 2.05;
  white-space: pre-wrap;
  word-break: break-word;
}

.article-body p::first-letter {
  font-size: 1.3em;
  font-weight: 700;
  color: var(--ct-ink);
}

.article-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 17px 38px 20px;
  border-top: 1px solid var(--ct-line);
  background: rgba(251, 248, 241, 0.55);
}

.action-note {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.action-note .el-icon {
  color: var(--ct-green);
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 15px;
}

.text-action {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-size: 10.5px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.text-action:hover {
  color: var(--ct-primary);
}

.text-action.danger:hover {
  color: var(--ct-danger);
}

.comments-card {
  padding: 27px 32px 18px;
}

.comments-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 15px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--ct-line);
}

.comments-head h2 {
  margin: 0;
  font-size: 21px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.comments-head h2 span {
  margin-left: 3px;
  color: var(--ct-primary);
  font-family: var(--ct-font-serif);
  font-size: 17px;
}

.comments-head p {
  margin: 3px 0 0;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.live-status {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 9px;
  border-radius: 999px;
  background: var(--ct-bg);
  color: var(--ct-muted);
  font-size: 8.5px;
  white-space: nowrap;
}

.live-status .dot {
  background: #b8ad9b;
}

.live-status.on {
  background: var(--ct-green-soft);
  color: var(--ct-green);
}

.live-status.on .dot {
  background: #55a37b;
  animation: pulse-dot 2s infinite;
}

.comment-editor {
  display: flex;
  gap: 11px;
  padding: 20px 0;
  border-bottom: 1px solid var(--ct-line);
}

.editor-main {
  flex: 1;
  min-width: 0;
}

.editor-main :deep(.el-textarea__inner) {
  min-height: 82px !important;
  background: var(--ct-surface-soft);
}

.editor-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 9px;
}

.editor-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ct-muted);
  font-size: 8.5px;
}

.login-comment {
  display: flex;
  align-items: center;
  gap: 13px;
  margin: 20px 0;
  padding: 16px 17px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 14px;
  background: var(--ct-surface-soft);
}

.login-comment-icon {
  display: grid;
  place-items: center;
  width: 37px;
  height: 37px;
  border-radius: 11px;
  background: var(--ct-gold-soft);
  color: #a0742e;
  font-size: 17px;
}

.login-comment strong {
  display: block;
  font-size: 12px;
}

.login-comment p {
  margin: 2px 0 0;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.login-comment .ct-btn {
  margin-left: auto;
  flex: 0 0 auto;
}

.comments-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 40px 0;
  color: var(--ct-muted);
  font-size: 11px;
}

.comment-list {
  padding: 6px 0;
}

.comment-item {
  display: flex;
  gap: 11px;
  padding: 18px 0;
  border-bottom: 1px solid var(--ct-line);
}

.comment-item:last-child {
  border-bottom: 0;
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.comment-author {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.comment-author strong {
  font-size: 11.5px;
  font-weight: 750;
}

.comment-time {
  color: var(--ct-muted);
  font-size: 9px;
}

.anon-mini {
  padding: 1px 5px;
  border-radius: 99px;
  background: #eee8dd;
  color: var(--ct-muted);
  font-size: 7.5px;
}

.comment-delete {
  padding: 0;
  border: 0;
  background: transparent;
  color: transparent;
  font-size: 9px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.comment-item:hover .comment-delete {
  color: var(--ct-muted);
}

.comment-delete:hover {
  color: var(--ct-danger) !important;
}

.comment-main > p {
  margin: 5px 0 0;
  color: var(--ct-ink-soft);
  font-size: 12.5px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.no-comments {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 43px 0 35px;
  color: var(--ct-muted);
}

.no-comments .el-icon {
  font-size: 29px;
  color: #b8a88e;
}

.no-comments p {
  margin: 0;
  font-size: 10.5px;
}

.article-aside {
  position: sticky;
  top: calc(var(--ct-nav-height) + 20px);
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.merchant-aside {
  overflow: hidden;
}

.merchant-aside-image {
  position: relative;
  height: 128px;
  background: var(--ct-bg-deep);
}

.merchant-aside-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-aside-image::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(transparent 40%, rgba(26, 19, 11, 0.45));
}

.aside-category {
  position: absolute;
  left: 13px;
  bottom: 11px;
  z-index: 1;
  padding: 4px 9px;
  border-radius: 999px;
  background: rgba(255, 252, 245, 0.9);
  color: var(--ct-ink);
  font-size: 9px;
  font-weight: 700;
}

.merchant-aside-body {
  padding: 17px 18px 18px;
}

.aside-kicker {
  color: var(--ct-muted);
  font-size: 7.5px;
  font-weight: 800;
  letter-spacing: 0.16em;
}

.merchant-aside-body h3 {
  margin: 4px 0 6px;
  font-size: 18px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.merchant-aside-score {
  display: flex;
  align-items: center;
  gap: 7px;
}

.merchant-aside-score strong {
  color: var(--ct-primary-deep);
  font-size: 18px;
  font-weight: 850;
}

.merchant-aside-score > span {
  color: var(--ct-muted);
  font-size: 9px;
}

.merchant-aside-body > p {
  margin: 10px 0 13px;
  color: var(--ct-muted);
  font-size: 10px;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.merchant-aside-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 8px;
  border: 1px solid var(--ct-line);
  border-radius: 9px;
  color: var(--ct-ink-soft);
  font-size: 10px;
  font-weight: 650;
  transition: all 0.2s ease;
}

.merchant-aside-link:hover {
  border-color: var(--ct-primary);
  color: var(--ct-primary-deep);
  background: var(--ct-primary-soft);
}

.no-merchant {
  padding: 22px 20px;
  text-align: center;
}

.no-merchant-icon {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  margin: 0 auto 10px;
  border-radius: 13px;
  background: var(--ct-gold-soft);
  color: #a37831;
  font-size: 18px;
}

.no-merchant h3 {
  margin: 0 0 5px;
  font-size: 13px;
}

.no-merchant p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 9.5px;
  line-height: 1.7;
}

.author-aside {
  padding: 19px;
}

.author-aside-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 10px 0;
}

.author-aside-head > div {
  display: flex;
  flex-direction: column;
}

.author-aside-head strong {
  font-size: 12px;
}

.author-aside-head span {
  color: var(--ct-muted);
  font-size: 9px;
}

.author-aside > p {
  margin: 0 0 13px;
  color: var(--ct-muted);
  font-family: var(--ct-font-serif);
  font-size: 10.5px;
  font-style: italic;
}

.author-aside-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 11px;
  border-top: 1px solid var(--ct-line);
}

.author-aside-meta span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: var(--ct-muted);
  font-size: 8.5px;
}

.related-aside {
  padding: 18px;
}

.related-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 8px;
}

.related-head h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 800;
}

.related-head span {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.related-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 0;
  border-top: 1px solid var(--ct-line);
}

.related-cover {
  flex: 0 0 auto;
  width: 37px;
  height: 37px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
}

.related-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.related-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.related-info strong {
  overflow: hidden;
  color: var(--ct-ink-soft);
  font-size: 10px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.related-info small {
  color: var(--ct-muted);
  font-size: 8px;
}

.related-item > .el-icon {
  color: var(--ct-muted);
  font-size: 10px;
}

.aside-tip {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  padding: 13px 14px;
  border-radius: 12px;
  background: var(--ct-gold-soft);
  color: #916a2e;
}

.aside-tip .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
  font-size: 11px;
}

.aside-tip p {
  margin: 0;
  font-size: 9px;
  line-height: 1.7;
}

@media (max-width: 1000px) {
  .detail-layout {
    grid-template-columns: minmax(0, 1fr) 270px;
    gap: 22px;
  }

  .article-head {
    padding: 28px 28px 22px;
  }

  .post-gallery {
    padding: 0 28px;
  }

  .article-body {
    padding: 24px 28px;
  }

  .article-actions {
    padding: 15px 28px 18px;
  }
}

@media (max-width: 880px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .article-aside {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }

  .aside-tip,
  .related-aside {
    grid-column: 1 / -1;
  }
}

@media (max-width: 620px) {
  .article-head {
    padding: 23px 20px 19px;
  }

  .article-title {
    font-size: 29px;
  }

  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }

  .meta-right {
    width: 100%;
    justify-content: space-between;
  }

  .post-gallery {
    padding: 0 20px;
  }

  .post-gallery.count-2,
  .post-gallery.count-3 {
    grid-template-columns: 1fr;
  }

  .post-gallery.count-3 :deep(.el-image:first-child) {
    grid-row: auto;
  }

  .post-gallery.count-2 :deep(.el-image),
  .post-gallery.count-3 :deep(.el-image) {
    aspect-ratio: 16 / 10;
  }

  .article-body {
    padding: 21px 20px 24px;
  }

  .article-body p {
    font-size: 14px;
    line-height: 1.95;
  }

  .article-actions {
    flex-direction: column;
    align-items: flex-start;
    padding: 14px 20px 17px;
  }

  .comments-card {
    padding: 21px 19px 15px;
  }

  .login-comment {
    flex-wrap: wrap;
  }

  .login-comment .ct-btn {
    margin-left: 50px;
  }

  .comment-editor {
    gap: 8px;
  }

  .comment-editor > :deep(.user-avatar) {
    width: 31px !important;
    height: 31px !important;
  }

  .article-aside {
    grid-template-columns: 1fr;
  }

  .aside-tip,
  .related-aside {
    grid-column: auto;
  }
}
</style>
