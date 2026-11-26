<template>
  <div class="merchant-detail-page page-main">
    <div class="container">
      <button class="back-link" type="button" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>返回
      </button>

      <div v-if="loading" class="hero-skeleton shimmer" />

      <template v-else-if="merchant">
        <section class="merchant-hero">
          <div class="hero-bg" :class="{ 'cover-fallback': !merchant.image }">
            <img v-if="merchant.image" :src="merchant.image" :alt="merchant.name" />
          </div>
          <div class="hero-overlay" />
          <div class="hero-content">
            <div class="hero-main">
              <span class="hero-category">{{ merchant.category || '校园好味' }}</span>
              <h1>{{ merchant.name }}</h1>
              <p>{{ merchant.description || '一家值得被认真记录的校园周边小店。' }}</p>
              <div class="hero-meta">
                <span><el-icon><Dish /></el-icon>{{ merchant.postCount || 0 }} 篇食评</span>
                <span><el-icon><Clock /></el-icon>收录于 {{ formatDate(merchant.createdAt) }}</span>
                <span><el-icon><Location /></el-icon>中国矿业大学周边</span>
              </div>
            </div>
            <div class="hero-score">
              <span class="score-caption">综合评分</span>
              <strong>{{ Number(merchant.avgRating || 0).toFixed(1) }}</strong>
              <RatingStars :rating="merchant.avgRating" :size="13" :show-value="false" />
              <span class="score-desc">{{ ratingLabel(merchant.avgRating) }}</span>
            </div>
          </div>
        </section>

        <div class="detail-layout">
          <div class="posts-column">
            <div class="section-head">
              <div>
                <h2 class="section-title">同学们怎么说</h2>
                <p class="section-sub">共 {{ postTotal }} 篇关联食评，按发布时间排序。</p>
              </div>
              <button class="ct-btn is-sm" type="button" @click="goWrite">
                <el-icon><EditPen /></el-icon>写评价
              </button>
            </div>

            <div v-if="postsLoading" class="post-grid">
              <div v-for="index in 4" :key="index" class="post-skeleton">
                <div class="skeleton-cover shimmer" />
                <div class="skeleton-body">
                  <div class="skeleton-line shimmer w80 tall" />
                  <div class="skeleton-line shimmer w90" />
                  <div class="skeleton-line shimmer w50" />
                </div>
              </div>
            </div>

            <template v-else>
              <div v-if="posts.length" class="post-grid">
                <PostCard v-for="post in posts" :key="post.pid" :post="post" />
              </div>
              <EmptyState
                v-else
                icon="ChatLineSquare"
                title="还没有人写过这家店"
                description="你的一次真实记录，可能就是下一位同学的避雷指南。"
              >
                <button class="ct-btn is-sm" type="button" @click="goWrite">成为第一个评价的人</button>
              </EmptyState>
            </template>

            <div v-if="posts.length < postTotal" class="load-more">
              <button class="ct-btn is-ghost" type="button" :disabled="postsLoadingMore" @click="loadMore">
                <el-icon v-if="postsLoadingMore" class="is-loading"><Loading /></el-icon>
                {{ postsLoadingMore ? '加载中' : '加载更多' }}
              </button>
            </div>
          </div>

          <aside class="detail-aside">
            <div class="score-card surface-card">
              <span class="aside-kicker">SCORE CARD</span>
              <div class="big-score">
                <strong>{{ Number(merchant.avgRating || 0).toFixed(1) }}</strong>
                <span>/ 5.0</span>
              </div>
              <RatingStars :rating="merchant.avgRating" :size="17" :show-value="false" />
              <p>由 {{ merchant.postCount || 0 }} 篇真实食评的星级取平均值。</p>
              <div class="score-bars">
                <div v-for="star in 5" :key="star" class="bar-row">
                  <span>{{ 6 - star }} 星</span>
                  <div class="bar-track"><div class="bar-fill" :style="{ width: barWidth(star) }" /></div>
                  <span class="bar-count">{{ barCount(star) }}</span>
                </div>
              </div>
              <button class="ct-btn score-btn" type="button" @click="goWrite">
                <el-icon><EditPen /></el-icon>分享我的体验
              </button>
            </div>

            <div class="aside-note">
              <div class="note-icon"><el-icon><InfoFilled /></el-icon></div>
              <h4>关于评分</h4>
              <p>综合评分来自该商家下所有未删除帖子的星级平均值，随新评价实时变化。</p>
            </div>

            <router-link to="/merchants" class="aside-link">
              <el-icon><Compass /></el-icon>
              继续逛商家图鉴
              <el-icon class="right"><Right /></el-icon>
            </router-link>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import PostCard from '@/components/PostCard.vue'
import RatingStars from '@/components/RatingStars.vue'
import EmptyState from '@/components/EmptyState.vue'
import { merchantApi } from '@/api'
import { formatDate, ratingLabel } from '@/utils/format'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const merchant = ref(null)
const posts = ref([])
const loading = ref(true)
const postsLoading = ref(true)
const postsLoadingMore = ref(false)
const postTotal = ref(0)
const page = ref(1)
const pageSize = 6

const sid = computed(() => Number(route.params.sid))

async function loadMerchant() {
  loading.value = true
  try {
    merchant.value = await merchantApi.detail(sid.value)
    if (!merchant.value) {
      router.replace('/merchants')
    }
  } catch {
    router.replace('/merchants')
  } finally {
    loading.value = false
  }
}

async function loadPosts(reset = true) {
  if (reset) {
    postsLoading.value = true
    page.value = 1
  }
  try {
    const data = await merchantApi.posts(sid.value, { page: page.value, size: pageSize })
    posts.value = reset ? data.list : [...posts.value, ...data.list]
    postTotal.value = data.total
  } finally {
    postsLoading.value = false
  }
}

async function loadMore() {
  if (postsLoadingMore.value) return
  postsLoadingMore.value = true
  page.value += 1
  try {
    const data = await merchantApi.posts(sid.value, { page: page.value, size: pageSize })
    posts.value = [...posts.value, ...data.list]
    postTotal.value = data.total
  } catch {
    page.value -= 1
  } finally {
    postsLoadingMore.value = false
  }
}

function barCount(displayStar) {
  const rating = 6 - displayStar
  return posts.value.filter((post) => Number(post.rating) === rating).length
}

function barWidth(displayStar) {
  if (!posts.value.length) return '0%'
  const count = barCount(displayStar)
  return `${Math.max(4, (count / posts.value.length) * 100)}%`
}

function goWrite() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('登录后才能发布评价')
    router.push({ name: 'login', query: { redirect: `/write?sid=${sid.value}` } })
    return
  }
  router.push({ path: '/write', query: { sid: sid.value } })
}

onMounted(() => {
  loadMerchant()
  loadPosts()
})

watch(sid, () => {
  if (!Number.isFinite(sid.value)) return
  loadMerchant()
  loadPosts()
})
</script>

<style scoped>
.merchant-detail-page {
  overflow: hidden;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 16px;
  padding: 6px 0;
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-size: 12px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--ct-primary);
}

.hero-skeleton {
  height: 370px;
  border-radius: 28px;
  background: #e9dfd1;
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

.merchant-hero {
  position: relative;
  min-height: 375px;
  overflow: hidden;
  border-radius: 28px;
  box-shadow: var(--ct-shadow-md);
}

.hero-bg {
  position: absolute;
  inset: 0;
  background: #d5c7b4;
}

.hero-bg img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1.02);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(24, 18, 11, 0.76) 0%, rgba(24, 18, 11, 0.33) 55%, rgba(24, 18, 11, 0.2) 100%),
    linear-gradient(0deg, rgba(24, 18, 11, 0.58), transparent 50%);
}

.hero-content {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
  min-height: 375px;
  padding: 44px 44px 36px;
  color: #fff9ef;
}

.hero-main {
  max-width: 660px;
}

.hero-category {
  display: inline-flex;
  padding: 5px 11px;
  border: 1px solid rgba(255, 249, 239, 0.24);
  border-radius: 999px;
  background: rgba(255, 249, 239, 0.12);
  color: #f4d2aa;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  backdrop-filter: blur(5px);
}

.hero-main h1 {
  margin: 14px 0 9px;
  font-size: clamp(36px, 4.5vw, 56px);
  font-weight: 850;
  line-height: 1.12;
  letter-spacing: -0.045em;
}

.hero-main p {
  max-width: 560px;
  margin: 0 0 20px;
  color: rgba(255, 249, 239, 0.76);
  font-size: 13.5px;
  line-height: 1.8;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.hero-meta span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: rgba(255, 249, 239, 0.66);
  font-size: 10.5px;
}

.hero-score {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 168px;
  padding: 20px 18px 18px;
  border: 1px solid rgba(255, 249, 239, 0.22);
  border-radius: 20px;
  background: rgba(255, 252, 246, 0.13);
  backdrop-filter: blur(16px);
}

.score-caption {
  color: rgba(255, 249, 239, 0.65);
  font-size: 9.5px;
  letter-spacing: 0.1em;
}

.hero-score strong {
  margin: 3px 0 5px;
  color: #ffe5b8;
  font-family: var(--ct-font-serif);
  font-size: 50px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.05em;
}

.score-desc {
  margin-top: 8px;
  color: rgba(255, 249, 239, 0.7);
  font-size: 10px;
}

.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 302px;
  gap: 38px;
  align-items: start;
  margin-top: 44px;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.post-skeleton {
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.75);
}

.skeleton-cover {
  aspect-ratio: 16 / 10;
  background: #eee6da;
}

.skeleton-body {
  padding: 18px;
}

.skeleton-line {
  height: 10px;
  margin-bottom: 10px;
  border-radius: 99px;
  background: #eee6da;
}

.skeleton-line.tall { height: 17px; }
.skeleton-line.w90 { width: 90%; }
.skeleton-line.w80 { width: 80%; }
.skeleton-line.w50 { width: 50%; }

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

.detail-aside {
  position: sticky;
  top: calc(var(--ct-nav-height) + 20px);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.score-card {
  padding: 24px 22px;
}

.aside-kicker {
  color: var(--ct-muted);
  font-size: 8px;
  font-weight: 800;
  letter-spacing: 0.16em;
}

.big-score {
  display: flex;
  align-items: baseline;
  gap: 5px;
  margin: 8px 0 5px;
}

.big-score strong {
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 54px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.05em;
}

.big-score span {
  color: var(--ct-muted);
  font-size: 11px;
}

.score-card > p {
  margin: 12px 0 18px;
  color: var(--ct-muted);
  font-size: 10.5px;
  line-height: 1.7;
}

.score-bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 15px 0;
  border-top: 1px solid var(--ct-line);
  border-bottom: 1px solid var(--ct-line);
}

.bar-row {
  display: grid;
  grid-template-columns: 28px 1fr 16px;
  align-items: center;
  gap: 8px;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.bar-track {
  height: 5px;
  overflow: hidden;
  border-radius: 99px;
  background: var(--ct-bg-deep);
}

.bar-fill {
  height: 100%;
  border-radius: 99px;
  background: linear-gradient(90deg, #e8b45b, #e26139);
  transition: width 0.6s ease;
}

.bar-count {
  text-align: right;
}

.score-btn {
  width: 100%;
  margin-top: 18px;
}

.aside-note {
  padding: 20px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.52);
}

.note-icon {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  margin-bottom: 10px;
  border-radius: 10px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
}

.aside-note h4 {
  margin: 0 0 6px;
  font-size: 13px;
  font-weight: 800;
}

.aside-note p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 10.5px;
  line-height: 1.75;
}

.aside-link {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 14px 17px;
  border: 1px solid var(--ct-line);
  border-radius: 14px;
  background: rgba(255, 253, 249, 0.7);
  color: var(--ct-ink-soft);
  font-size: 11.5px;
  font-weight: 650;
  transition: all 0.2s ease;
}

.aside-link:hover {
  border-color: var(--ct-primary);
  color: var(--ct-primary-deep);
}

.aside-link .right {
  margin-left: auto;
}

@media (max-width: 960px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
  }

  .aside-link {
    display: none;
  }
}

@media (max-width: 680px) {
  .merchant-hero,
  .hero-content {
    min-height: 420px;
  }

  .hero-content {
    flex-direction: column;
    align-items: flex-start;
    justify-content: flex-end;
    padding: 26px 22px 24px;
    gap: 18px;
  }

  .hero-main h1 {
    font-size: 36px;
  }

  .hero-main p {
    font-size: 12px;
    margin-bottom: 14px;
  }

  .hero-score {
    flex-direction: row;
    width: auto;
    gap: 8px;
    padding: 11px 15px;
    border-radius: 14px;
  }

  .hero-score strong {
    font-size: 30px;
    margin: 0;
  }

  .score-caption,
  .score-desc {
    display: none;
  }

  .hero-meta {
    gap: 10px;
  }

  .hero-meta span:last-child {
    display: none;
  }

  .detail-layout {
    margin-top: 30px;
  }

  .post-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 11px;
  }

  .detail-aside {
    grid-template-columns: 1fr;
  }

  .section-head {
    align-items: flex-start;
  }

  .section-head .ct-btn {
    flex: 0 0 auto;
  }
}
</style>
