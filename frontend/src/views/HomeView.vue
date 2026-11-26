<template>
  <div class="home-page page-main">
    <section class="hero container">
      <div class="hero-copy fade-up">
        <p class="eyebrow">CUMT Food Review · 矿大食评社区</p>
        <h1 class="display-title">
          把每一顿外卖，<br />
          <span class="hero-accent">吃成值得分享的故事。</span>
        </h1>
        <p class="hero-desc">
          不接单、不配送、不刷分。只有矿大人一口一口吃出来的真实评价，
          帮你避开雷区，也把好味道留给下一位同学。
        </p>
        <div class="hero-actions">
          <button class="ct-btn hero-primary" type="button" @click="startWrite">
            <el-icon><EditPen /></el-icon>
            写一条真实评价
          </button>
          <router-link to="/merchants" class="ct-btn is-ghost">
            逛逛商家
            <el-icon><Right /></el-icon>
          </router-link>
        </div>
        <div class="hero-proof">
          <div class="proof-avatars">
            <UserAvatar
              v-for="(person, index) in proofPeople"
              :key="person.name"
              :name="person.name"
              :src="person.avatar"
              :size="30"
              :style="{ marginLeft: index === 0 ? 0 : '-9px', zIndex: 10 - index }"
            />
          </div>
          <div class="proof-text">
            <strong>{{ siteTotal }} 篇真实食评</strong>
            <span>来自 {{ merchantTotal }}+ 家校园周边商家</span>
          </div>
        </div>
      </div>

      <div class="hero-visual fade-up delay-2">
        <div class="visual-blob" />
        <div class="hero-photo main-photo">
          <img src="/images/posts/spicy-chicken.jpg" alt="川味小厨辣子鸡" />
          <div class="photo-label">
            <span class="label-kicker">TODAY'S PICK</span>
            <strong>川味小厨 · 辣子鸡</strong>
            <span><el-icon><Location /></el-icon>南门 · 川湘菜</span>
          </div>
        </div>
        <div class="hero-photo small-photo">
          <img src="/images/posts/burger-stack.jpg" alt="麦香汉堡" />
        </div>
        <div class="floating-score">
          <div class="score-stars">
            <RatingStars :rating="4.9" :size="11" :show-value="false" />
            <strong>4.9</strong>
          </div>
          <p>本周社区高分味道</p>
          <span>128 位同学想去吃</span>
        </div>
        <div class="hero-stamp">
          <span>好好吃饭</span>
          <strong>矿大</strong>
          <span>认真生活</span>
        </div>
        <div class="mini-note">
          <el-icon><ChatDotRound /></el-icon>
          <span>「食堂之外，也要认真对待每一餐。」</span>
        </div>
      </div>
    </section>

    <section class="container home-content">
      <div class="insight-strip hot-merchants fade-up delay-2">
        <div class="strip-head">
          <span class="sidebar-kicker">COMMUNITY RANKING</span>
          <div class="strip-title-row">
            <h3>本周人气商家</h3>
            <router-link to="/merchants" class="view-all">全部 <el-icon><Right /></el-icon></router-link>
          </div>
          <p class="strip-sub">按社区评分与食评数综合排序</p>
        </div>

        <div v-loading="merchantLoading" class="ranking-strip">
          <router-link
            v-for="(merchant, index) in hotMerchants"
            :key="merchant.sid"
            :to="{ name: 'merchant-detail', params: { sid: merchant.sid } }"
            class="ranking-item"
          >
            <span class="rank-index" :class="{ top: index < 3 }">{{ String(index + 1).padStart(2, '0') }}</span>
            <div class="rank-cover">
              <img v-if="merchant.image" :src="merchant.image" :alt="merchant.name" />
            </div>
            <div class="rank-info">
              <strong>{{ merchant.name }}</strong>
              <span>{{ merchant.postCount || 0 }} 篇 · {{ merchant.category }}</span>
            </div>
            <span class="rank-score">{{ Number(merchant.avgRating || 0).toFixed(1) }}</span>
          </router-link>
          <div v-if="!merchantLoading && !hotMerchants.length" class="ranking-empty">暂无商家数据</div>
        </div>
      </div>

      <div class="feed-section fade-up delay-1">
        <div class="section-head feed-head">
          <div>
            <div class="title-row">
              <h2 class="section-title">推荐食评</h2>
              <div class="feed-tabs" role="tablist" aria-label="食评分类">
                <button
                  class="feed-tab"
                  :class="{ active: feedMode === 'latest' }"
                  type="button"
                  role="tab"
                  :aria-selected="feedMode === 'latest'"
                  @click="switchFeed('latest')"
                >
                  最新发布
                </button>
                <button
                  class="feed-tab featured-tab"
                  :class="{ active: feedMode === 'featured' }"
                  type="button"
                  role="tab"
                  :aria-selected="feedMode === 'featured'"
                  @click="switchFeed('featured')"
                >
                  <el-icon><StarFilled /></el-icon>站长精选
                </button>
              </div>
            </div>
            <p class="section-sub">{{ isFeatured ? '站长从社区里挑出的精华食评，值得慢慢看。' : '来自同学们刚刚吃完、还热乎的真实记录。' }}</p>
          </div>
          <button v-if="newPosts > 0" class="new-posts-btn" type="button" @click="refreshFeed">
            <el-icon><Refresh /></el-icon>{{ newPosts }} 条新食评
          </button>
        </div>

        <div v-if="loading" class="post-grid">
          <div v-for="index in 6" :key="index" class="post-skeleton">
            <div class="skeleton-cover shimmer" />
            <div class="skeleton-body">
              <div class="skeleton-line shimmer w40" />
              <div class="skeleton-line shimmer w90 tall" />
              <div class="skeleton-line shimmer w70" />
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
            :icon="isFeatured ? 'Star' : 'Dish'"
            :title="isFeatured ? '还没有站长精选' : '还没有食评'"
            :description="isFeatured ? '站长正在翻找下一篇值得慢慢看的好内容。' : '成为第一个记录味道的人吧。'"
          >
            <button v-if="!isFeatured" class="ct-btn is-sm" type="button" @click="startWrite">写第一条评价</button>
            <button v-else class="ct-btn is-sm is-ghost" type="button" @click="switchFeed('latest')">看看最新食评</button>
          </EmptyState>
        </template>

        <div v-if="posts.length < total" class="load-more">
          <button class="ct-btn is-ghost" type="button" :disabled="loadingMore" @click="loadMore">
            <el-icon v-if="loadingMore" class="is-loading"><Loading /></el-icon>
            {{ loadingMore ? '正在加载' : '加载更多食评' }}
          </button>
        </div>
      </div>

      <div class="insight-strip community-strip fade-up delay-3">
        <div class="community-intro">
          <div class="community-icon"><el-icon><CoffeeCup /></el-icon></div>
          <div>
            <span class="sidebar-kicker">A LITTLE RULE</span>
            <h3>好味道，也需要好表达</h3>
          </div>
        </div>
        <ul class="community-rules">
          <li><span>01</span>只写自己真实吃过的餐</li>
          <li><span>02</span>对事不对人，友善交流</li>
          <li><span>03</span>图可以普通，评价要真诚</li>
        </ul>
        <div class="community-foot">
          <span class="live-dot" /><span>纯 UGC 社区 · 无下单与支付</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import PostCard from '@/components/PostCard.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import RatingStars from '@/components/RatingStars.vue'
import EmptyState from '@/components/EmptyState.vue'
import { postApi, merchantApi } from '@/api'
import { useRealtime } from '@/composables/useRealtime'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const posts = ref([])
const total = ref(0)
const siteTotal = ref(0)
const feedMode = ref('latest')
const isFeatured = computed(() => feedMode.value === 'featured')
const page = ref(1)
const pageSize = 6
const loading = ref(true)
const loadingMore = ref(false)
const newPosts = ref(0)
const hotMerchants = ref([])
const merchantLoading = ref(true)
const merchantTotal = ref(0)
let feedRequestSeq = 0

const proofPeople = [
  { name: '小雨' },
  { name: '看山' },
  { name: '汤圆' },
  { name: '阿杰' }
]

const { online } = useRealtime((message) => {
  if (message.type === 'NEW_POST' && message.data && feedMode.value === 'latest') {
    const incoming = message.data
    if (!posts.value.some((item) => item.pid === incoming.pid)) {
      if (page.value === 1) {
        posts.value.unshift(incoming)
        total.value += 1
      } else {
        newPosts.value += 1
      }
      siteTotal.value += 1
      ElNotification({
        title: '社区刚出炉一条新食评',
        message: incoming.title,
        type: 'success',
        duration: 3200,
        onClick: () => router.push(`/posts/${incoming.pid}`)
      })
    }
  }
})

function feedParams() {
  return {
    page: page.value,
    size: pageSize,
    sort: 'newest',
    ...(isFeatured.value ? { featured: true } : {})
  }
}

async function loadFeed(reset = false) {
  if (reset) {
    loading.value = true
    page.value = 1
  }
  const requestId = ++feedRequestSeq
  try {
    const data = await postApi.list(feedParams())
    if (requestId !== feedRequestSeq) return
    posts.value = reset ? data.list : [...posts.value, ...data.list]
    total.value = data.total
    if (!isFeatured.value) siteTotal.value = data.total
    newPosts.value = 0
  } finally {
    if (requestId === feedRequestSeq) loading.value = false
  }
}

async function loadMore() {
  if (loadingMore.value) return
  loadingMore.value = true
  page.value += 1
  const requestId = ++feedRequestSeq
  try {
    const data = await postApi.list(feedParams())
    if (requestId !== feedRequestSeq) return
    posts.value = [...posts.value, ...data.list]
    total.value = data.total
  } catch {
    page.value -= 1
  } finally {
    loadingMore.value = false
  }
}

async function refreshFeed() {
  await loadFeed(true)
}

function switchFeed(mode) {
  if (feedMode.value === mode) return
  feedMode.value = mode
  posts.value = []
  total.value = 0
  newPosts.value = 0
  loadFeed(true)
}

async function loadMerchants() {
  merchantLoading.value = true
  try {
    const data = await merchantApi.list({ page: 1, size: 5, sort: 'rating' })
    hotMerchants.value = data.list
    const all = await merchantApi.list({ page: 1, size: 1, sort: 'sid' })
    merchantTotal.value = all.total
  } finally {
    merchantLoading.value = false
  }
}

function startWrite() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/write' } })
    return
  }
  router.push('/write')
}

onMounted(() => {
  loadFeed(true)
  loadMerchants()
})
</script>

<style scoped>
.home-page {
  overflow: hidden;
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.06fr) minmax(380px, 0.94fr);
  align-items: center;
  gap: 46px;
  padding-top: 28px;
  padding-bottom: 64px;
}

.hero-copy {
  padding-top: 10px;
}

.hero-copy .display-title {
  margin-top: 18px;
  font-size: clamp(40px, 4.35vw, 58px);
  line-height: 1.14;
}

.hero-accent {
  position: relative;
  display: inline-block;
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-weight: 700;
  letter-spacing: -0.055em;
}

.hero-accent::after {
  content: "";
  position: absolute;
  left: 0;
  right: 2%;
  bottom: 4px;
  height: 9px;
  border-radius: 50%;
  background: rgba(226, 91, 53, 0.14);
  z-index: -1;
  transform: rotate(-1deg);
}

.hero-desc {
  max-width: 520px;
  margin: 22px 0 28px;
  color: var(--ct-ink-soft);
  font-size: 15px;
  line-height: 1.9;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 13px;
  flex-wrap: wrap;
}

.hero-primary {
  min-height: 50px;
  padding: 0 25px;
}

.hero-proof {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-top: 35px;
}

.proof-avatars {
  display: flex;
  align-items: center;
}

.proof-avatars :deep(.user-avatar) {
  border: 2px solid var(--ct-bg);
}

.proof-text {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.proof-text strong {
  color: var(--ct-ink);
  font-size: 12.5px;
  font-weight: 750;
}

.proof-text span {
  color: var(--ct-muted);
  font-size: 10.5px;
}

.online-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
  padding: 6px 11px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.55);
  color: var(--ct-muted);
  font-size: 10.5px;
  font-weight: 600;
}

.online-badge .dot {
  color: #58a07b;
  background: #58a07b;
  animation: pulse-dot 2s infinite;
}

.hero-visual {
  position: relative;
  min-height: 505px;
}

.visual-blob {
  position: absolute;
  top: 7%;
  left: 10%;
  width: 84%;
  height: 80%;
  border-radius: 44% 56% 58% 42% / 45% 41% 59% 55%;
  background: linear-gradient(145deg, #edc38f 0%, #dda779 48%, #cb8a60 100%);
  transform: rotate(-4deg);
  opacity: 0.55;
  filter: blur(2px);
}

.hero-photo {
  position: absolute;
  overflow: hidden;
  border: 7px solid rgba(255, 252, 245, 0.9);
  box-shadow: 0 28px 60px rgba(62, 44, 24, 0.22);
}

.hero-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main-photo {
  top: 11%;
  left: 8%;
  width: 69%;
  height: 73%;
  border-radius: 100px 100px 26px 26px;
  transform: rotate(-2.5deg);
  z-index: 2;
}

.photo-label {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 52px 22px 20px;
  color: #fff9ee;
  background: linear-gradient(transparent, rgba(30, 21, 12, 0.74));
  line-height: 1.4;
}

.photo-label .label-kicker {
  color: #f4c48b;
  font-size: 8px;
  font-weight: 800;
  letter-spacing: 0.18em;
}

.photo-label strong {
  font-size: 16px;
  font-weight: 800;
}

.photo-label span {
  display: flex;
  align-items: center;
  gap: 4px;
  color: rgba(255, 249, 238, 0.72);
  font-size: 10px;
}

.small-photo {
  top: 4%;
  right: 2%;
  width: 38%;
  height: 35%;
  border-radius: 22px;
  transform: rotate(5deg);
  z-index: 3;
  animation: soft-float 7s ease-in-out infinite;
  --rotate: 5deg;
}

.floating-score {
  position: absolute;
  left: 0;
  bottom: 8%;
  z-index: 4;
  width: 194px;
  padding: 16px 17px;
  border: 1px solid rgba(255, 255, 255, 0.65);
  border-radius: 17px;
  background: rgba(255, 253, 248, 0.89);
  box-shadow: 0 16px 34px rgba(54, 38, 20, 0.16);
  backdrop-filter: blur(14px);
  animation: soft-float 6s ease-in-out infinite;
  --rotate: 0deg;
}

.score-stars {
  display: flex;
  align-items: center;
  gap: 8px;
}

.score-stars strong {
  color: var(--ct-primary-deep);
  font-size: 21px;
  font-weight: 850;
  letter-spacing: -0.04em;
}

.floating-score p {
  margin: 7px 0 2px;
  font-size: 11.5px;
  font-weight: 750;
}

.floating-score > span {
  color: var(--ct-muted);
  font-size: 9.5px;
}

.hero-stamp {
  position: absolute;
  right: 4%;
  bottom: 21%;
  z-index: 4;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 86px;
  height: 86px;
  border: 1px dashed rgba(255, 249, 239, 0.68);
  border-radius: 50%;
  background: var(--ct-green);
  color: #f8f0e1;
  transform: rotate(8deg);
  box-shadow: 0 12px 25px rgba(35, 65, 54, 0.26);
  line-height: 1.3;
}

.hero-stamp span {
  font-size: 8.5px;
  letter-spacing: 0.1em;
  opacity: 0.72;
}

.hero-stamp strong {
  margin: 2px 0;
  font-family: var(--ct-font-serif);
  font-size: 20px;
  letter-spacing: 0.04em;
}

.mini-note {
  position: absolute;
  right: 1%;
  bottom: 2%;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--ct-ink-soft);
  font-family: var(--ct-font-serif);
  font-size: 10.5px;
  font-style: italic;
  transform: rotate(-3deg);
}

.mini-note .el-icon {
  color: var(--ct-primary);
}

.feed-head {
  margin-bottom: 20px;
}

.title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 13px;
}

.feed-tabs {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 3px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.72);
}

.feed-tab {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 11px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: var(--ct-muted);
  font-family: inherit;
  font-size: 10.5px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.feed-tab:hover {
  color: var(--ct-ink);
}

.feed-tab.active {
  background: var(--ct-ink);
  color: #fff9ef;
  box-shadow: 0 3px 10px rgba(33, 27, 18, 0.16);
}

.feed-tab.featured-tab.active {
  background: #8b6427;
  color: #fff7e7;
}

.feed-tab.featured-tab .el-icon {
  color: #c99546;
}

.feed-tab.featured-tab.active .el-icon {
  color: #f3cd83;
}

.new-posts-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 7px 13px;
  border: 1px solid rgba(226, 91, 53, 0.24);
  border-radius: 999px;
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
  font-size: 11.5px;
  font-weight: 700;
  cursor: pointer;
  animation: fade-up 0.3s ease both;
}

.home-content {
  display: flex;
  flex-direction: column;
  gap: 23px;
  margin-top: 6px;
}

.feed-section {
  display: flex;
  flex-direction: column;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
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

.skeleton-line.tall {
  height: 17px;
}

.skeleton-line.w90 { width: 90%; }
.skeleton-line.w70 { width: 70%; }
.skeleton-line.w50 { width: 50%; }
.skeleton-line.w40 { width: 40%; }

.shimmer {
  position: relative;
  overflow: hidden;
}

.shimmer::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.52), transparent);
  transform: translateX(-100%);
  animation: shimmer 1.6s infinite;
}

@keyframes shimmer {
  100% { transform: translateX(100%); }
}

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.insight-strip {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 14px 18px;
  border: 1px solid var(--ct-line);
  border-radius: 18px;
  background: rgba(255, 253, 249, 0.86);
  box-shadow: var(--ct-shadow-xs);
}

.strip-head {
  flex: 0 0 174px;
  min-width: 0;
}

.strip-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.sidebar-kicker {
  color: var(--ct-muted);
  font-size: 8px;
  font-weight: 800;
  letter-spacing: 0.16em;
}

.strip-head h3 {
  margin: 3px 0 0;
  font-size: 17px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.strip-sub {
  margin: 4px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.5;
}

.view-all {
  display: inline-flex;
  align-items: center;
  gap: 1px;
  color: var(--ct-muted);
  font-size: 9px;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.view-all:hover {
  color: var(--ct-primary);
}

.ranking-strip {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 7px;
  min-height: 62px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
  padding: 7px 8px;
  border: 1px solid var(--ct-line);
  border-radius: 11px;
  background: var(--ct-surface-soft);
  transition: border-color 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.ranking-item:hover {
  border-color: var(--ct-line-strong);
  background: var(--ct-surface);
  transform: translateY(-1px);
}

.rank-index {
  flex: 0 0 auto;
  width: 17px;
  color: var(--ct-muted);
  font-family: var(--ct-font-serif);
  font-size: 9px;
  font-style: italic;
}

.rank-index.top {
  color: var(--ct-primary);
  font-weight: 800;
}

.rank-cover {
  flex: 0 0 auto;
  width: 34px;
  height: 34px;
  overflow: hidden;
  border-radius: 9px;
  background: var(--ct-bg-deep);
}

.rank-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rank-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  line-height: 1.35;
}

.rank-info strong {
  overflow: hidden;
  font-size: 10.5px;
  font-weight: 700;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-info span {
  overflow: hidden;
  color: var(--ct-muted);
  font-size: 8px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-score {
  flex: 0 0 auto;
  color: var(--ct-primary-deep);
  font-size: 14px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.ranking-empty {
  grid-column: 1 / -1;
  align-self: center;
  color: var(--ct-muted);
  font-size: 10px;
  text-align: center;
}

.community-strip {
  position: relative;
  overflow: hidden;
  gap: 18px;
  padding: 14px 18px;
  border: 0;
  background:
    radial-gradient(circle at 100% 0%, rgba(239, 183, 107, 0.18), transparent 45%),
    #2f584c;
  color: #f7f1e5;
}

.community-strip::after {
  content: "";
  position: absolute;
  right: -34px;
  bottom: -74px;
  width: 190px;
  height: 190px;
  border: 1px solid rgba(255, 249, 236, 0.12);
  border-radius: 50%;
}

.community-intro {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  flex: 0 0 230px;
  gap: 10px;
}

.community-icon {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 34px;
  height: 34px;
  border: 1px solid rgba(255, 249, 236, 0.18);
  border-radius: 10px;
  color: #efc181;
  font-size: 16px;
}

.community-strip .sidebar-kicker {
  color: rgba(247, 241, 229, 0.46);
}

.community-strip h3 {
  margin: 3px 0 0;
  color: #fff9ed;
  font-size: 15.5px;
  font-weight: 800;
  letter-spacing: -0.02em;
  white-space: nowrap;
}

.community-rules {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  flex: 1;
  gap: 0;
  margin: 0;
  padding: 0;
  list-style: none;
}

.community-rules li {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 14px;
  border-left: 1px solid rgba(255, 249, 236, 0.12);
  color: rgba(247, 241, 229, 0.8);
  font-size: 9.5px;
  white-space: nowrap;
}

.community-rules li:first-child {
  padding-left: 0;
  border-left: 0;
}

.community-rules li span {
  color: #d9a55e;
  font-family: var(--ct-font-serif);
  font-size: 9px;
  font-style: italic;
}

.community-foot {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  flex: 0 0 auto;
  gap: 7px;
  color: rgba(247, 241, 229, 0.46);
  font-size: 8.5px;
  white-space: nowrap;
}

.live-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #88bf9c;
  animation: pulse-dot 2s infinite;
}

@media (max-width: 1100px) {
  .hero {
    grid-template-columns: minmax(0, 1fr) minmax(330px, 0.82fr);
    gap: 30px;
  }

  .insight-strip {
    flex-wrap: wrap;
    align-items: flex-start;
    gap: 12px 16px;
  }

  .strip-head {
    flex: 1 0 100%;
  }

  .ranking-strip {
    width: 100%;
  }
}

@media (max-width: 920px) {
  .hero {
    grid-template-columns: 1fr;
    padding-bottom: 20px;
  }

  .hero-visual {
    min-height: 440px;
    max-width: 580px;
    width: 100%;
    margin: 0 auto;
  }

  .post-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  .community-strip {
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .community-intro {
    flex: 1 1 auto;
  }

  .community-foot {
    order: 2;
    margin-left: auto;
  }

  .community-rules {
    order: 3;
    flex: 1 0 100%;
  }
}

@media (max-width: 680px) {
  .hero {
    padding-top: 8px;
    padding-bottom: 4px;
  }

  .hero-copy .display-title {
    margin-top: 14px;
    font-size: clamp(28px, 8.3vw, 42px);
  }

  .hero-desc {
    font-size: 13.5px;
    margin: 18px 0 22px;
  }

  .hero-actions {
    gap: 10px;
  }

  .hero-actions .ct-btn {
    flex: 1;
    padding: 0 16px;
  }

  .hero-proof {
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 27px;
  }

  .online-badge {
    margin-left: 0;
  }

  .hero-visual {
    min-height: 365px;
    margin-top: 14px;
  }

  .main-photo {
    width: 72%;
    height: 76%;
    border-width: 5px;
    border-radius: 72px 72px 22px 22px;
  }

  .small-photo {
    width: 37%;
    height: 31%;
    border-width: 5px;
  }

  .floating-score {
    left: 1%;
    bottom: 1%;
    width: 166px;
    padding: 13px 14px;
  }

  .hero-stamp {
    width: 68px;
    height: 68px;
    right: 2%;
    bottom: 17%;
  }

  .hero-stamp strong {
    font-size: 16px;
  }

  .mini-note {
    display: none;
  }

  .home-content {
    gap: 18px;
  }

  .title-row {
    align-items: flex-start;
    gap: 8px;
  }

  .feed-tabs {
    padding: 2px;
  }

  .feed-tab {
    padding: 4px 8px;
    font-size: 9.5px;
  }

  .post-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 11px;
  }

  .insight-strip {
    gap: 10px;
    padding: 13px 12px;
    border-radius: 16px;
  }

  .strip-head h3 {
    font-size: 16px;
  }

  .ranking-strip {
    display: flex;
    gap: 8px;
    overflow-x: auto;
    padding-bottom: 2px;
    scrollbar-width: none;
  }

  .ranking-strip::-webkit-scrollbar {
    display: none;
  }

  .ranking-item {
    flex: 0 0 158px;
  }

  .community-strip {
    padding: 16px 14px;
  }

  .community-strip h3 {
    font-size: 15px;
    white-space: normal;
  }

  .community-intro {
    flex: 1 0 100%;
  }

  .community-rules {
    display: grid;
    flex-basis: 100%;
    grid-template-columns: 1fr;
    gap: 7px;
  }

  .community-rules li,
  .community-rules li:first-child {
    padding: 0;
    border-left: 0;
    font-size: 9.5px;
    white-space: normal;
  }

  .community-foot {
    order: 3;
    margin-left: 0;
  }
}
</style>
