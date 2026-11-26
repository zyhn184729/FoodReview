<template>
  <div class="merchant-list-page page-main">
    <section class="list-hero container">
      <div class="hero-copy fade-up">
        <p class="eyebrow">Campus Food Map · 商家图鉴</p>
        <h1 class="display-title">
          把校园周边的味道，<br />
          <span class="serif accent">整理成一张图鉴。</span>
        </h1>
        <p class="hero-desc">
          从南门小炒到宿舍楼下的奶茶，每一家店都由真实的食评积累出口碑。
          不知道吃什么的时候，就从这里挑一家吧。
        </p>
      </div>
      <div class="hero-stat fade-up delay-2">
        <span class="stat-number">{{ total }}</span>
        <span class="stat-label">家好店正在被记录</span>
        <div class="stat-line" />
        <p>评分来自同学们发布的帖子<br />按帖子星级实时计算</p>
      </div>
    </section>

    <section class="container">
      <div class="toolbar surface-card fade-up delay-1">
        <div class="search-box">
          <el-input
            v-model="keyword"
            size="large"
            placeholder="搜商家名称、分类…"
            clearable
            @keyup.enter="search"
            @clear="search"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <button class="search-btn" type="button" @click="search">搜索</button>
        </div>

        <div class="sort-group">
          <span class="sort-label">排序</span>
          <button
            v-for="option in sortOptions"
            :key="option.value"
            type="button"
            class="sort-chip"
            :class="{ active: sort === option.value }"
            @click="changeSort(option.value)"
          >
            {{ option.label }}
          </button>
        </div>
      </div>

      <div v-if="loading" class="merchant-grid">
        <div v-for="index in 6" :key="index" class="merchant-skeleton">
          <div class="skeleton-cover shimmer" />
          <div class="skeleton-body">
            <div class="skeleton-line shimmer w60 tall" />
            <div class="skeleton-line shimmer w90" />
            <div class="skeleton-line shimmer w40" />
          </div>
        </div>
      </div>

      <template v-else>
        <div v-if="merchants.length" class="merchant-grid">
          <MerchantCard v-for="merchant in merchants" :key="merchant.sid" :merchant="merchant" />
        </div>
        <EmptyState
          v-else
          icon="Shop"
          title="没有找到相关商家"
          description="换一个关键词，或者去推荐流看看同学们最近在吃什么。"
        >
          <button class="ct-btn is-sm" type="button" @click="resetSearch">查看全部商家</button>
        </EmptyState>
      </template>

      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        background
        layout="prev, pager, next"
        @current-change="load"
      />

      <div class="merchant-cta">
        <div class="cta-mark"><el-icon><LocationFilled /></el-icon></div>
        <div>
          <h3>发现了一家宝藏小店？</h3>
          <p>把味道写下来，让更多同学少踩一次雷。</p>
        </div>
        <button class="ct-btn is-ghost is-sm" type="button" @click="goWrite">
          去写评价 <el-icon><Right /></el-icon>
        </button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import MerchantCard from '@/components/MerchantCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { merchantApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const mobileQuery = window.matchMedia('(max-width: 640px)')
const merchants = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(mobileQuery.matches ? 8 : 9)
const keyword = ref('')
const appliedKeyword = ref('')
const sort = ref('sid')
const loading = ref(true)

const sortOptions = [
  { label: '默认顺序', value: 'sid' },
  { label: '评分最高', value: 'rating' },
  { label: '名称首字母', value: 'name' }
]

async function load() {
  loading.value = true
  try {
    const data = await merchantApi.list({
      page: page.value,
      size: pageSize.value,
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

function resetSearch() {
  keyword.value = ''
  appliedKeyword.value = ''
  sort.value = 'sid'
  page.value = 1
  load()
}

function changeSort(value) {
  if (sort.value === value) return
  sort.value = value
  page.value = 1
  load()
}

function goWrite() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('登录后才能发布评价')
    router.push({ name: 'login', query: { redirect: '/write' } })
    return
  }
  router.push('/write')
}

function handleViewportChange(event) {
  const nextSize = event.matches ? 8 : 9
  if (pageSize.value === nextSize) return
  pageSize.value = nextSize
  page.value = 1
  load()
}

onMounted(() => {
  mobileQuery.addEventListener('change', handleViewportChange)
  load()
})

onBeforeUnmount(() => {
  mobileQuery.removeEventListener('change', handleViewportChange)
})
</script>

<style scoped>
.merchant-list-page {
  overflow: hidden;
}

.list-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 50px;
  align-items: end;
  padding-top: 22px;
  padding-bottom: 42px;
}

.hero-copy .display-title {
  margin-top: 17px;
  font-size: clamp(40px, 4.8vw, 58px);
}

.hero-desc {
  max-width: 600px;
  margin: 20px 0 0;
  color: var(--ct-ink-soft);
  font-size: 14px;
  line-height: 1.9;
}

.accent {
  color: var(--ct-primary-deep);
  font-weight: 700;
  letter-spacing: -0.04em;
}

.hero-stat {
  position: relative;
  padding: 23px 24px;
  border-left: 1px solid var(--ct-line-strong);
}

.stat-number {
  display: block;
  color: var(--ct-primary-deep);
  font-family: var(--ct-font-serif);
  font-size: 54px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.05em;
}

.stat-label {
  display: block;
  margin-top: 7px;
  color: var(--ct-ink-soft);
  font-size: 12px;
  font-weight: 650;
}

.stat-line {
  width: 32px;
  height: 1px;
  margin: 15px 0 12px;
  background: var(--ct-line-strong);
}

.hero-stat p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 10.5px;
  line-height: 1.8;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  padding: 14px 16px;
  margin-bottom: 27px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 1;
  max-width: 480px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 999px;
  padding-left: 15px;
}

.search-btn {
  flex: 0 0 auto;
  height: 40px;
  padding: 0 17px;
  border: 0;
  border-radius: 999px;
  background: var(--ct-ink);
  color: #fff9ef;
  font-size: 12px;
  font-weight: 650;
  cursor: pointer;
  transition: background 0.2s ease;
}

.search-btn:hover {
  background: var(--ct-primary);
}

.sort-group {
  display: flex;
  align-items: center;
  gap: 5px;
}

.sort-label {
  margin-right: 5px;
  color: var(--ct-muted);
  font-size: 11px;
}

.sort-chip {
  padding: 7px 12px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  color: var(--ct-muted);
  font-size: 11.5px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sort-chip:hover {
  color: var(--ct-ink);
  background: var(--ct-bg);
}

.sort-chip.active {
  border-color: var(--ct-line);
  background: var(--ct-surface);
  color: var(--ct-primary-deep);
  box-shadow: var(--ct-shadow-xs);
}

.merchant-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

.merchant-skeleton {
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.75);
}

.skeleton-cover {
  aspect-ratio: 16 / 10;
}

.skeleton-body {
  padding: 19px;
}

.skeleton-line {
  height: 10px;
  margin-bottom: 11px;
  border-radius: 99px;
  background: #eee6da;
}

.skeleton-line.tall { height: 17px; }
.skeleton-line.w90 { width: 90%; }
.skeleton-line.w60 { width: 60%; }
.skeleton-line.w40 { width: 40%; }

.shimmer {
  position: relative;
  overflow: hidden;
}

.shimmer::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.55), transparent);
  transform: translateX(-100%);
  animation: shimmer 1.6s infinite;
}

@keyframes shimmer {
  100% { transform: translateX(100%); }
}

.merchant-cta {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 46px;
  padding: 22px 26px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.55);
}

.cta-mark {
  display: grid;
  place-items: center;
  width: 45px;
  height: 45px;
  border-radius: 14px;
  background: var(--ct-gold-soft);
  color: #a5772e;
  font-size: 20px;
}

.merchant-cta h3 {
  margin: 0 0 3px;
  font-size: 16px;
  font-weight: 800;
}

.merchant-cta p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 11.5px;
}

.merchant-cta .ct-btn {
  margin-left: auto;
}

@media (max-width: 1000px) {
  .list-hero {
    grid-template-columns: minmax(0, 1fr) 220px;
    gap: 30px;
  }

  .merchant-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .search-box {
    max-width: none;
  }

  .sort-group {
    overflow-x: auto;
    padding-bottom: 1px;
  }
}

@media (max-width: 640px) {
  .list-hero {
    display: block;
    padding-top: 10px;
    padding-bottom: 28px;
  }

  .hero-copy .display-title {
    font-size: 36px;
  }

  .hero-desc {
    font-size: 13px;
  }

  .hero-stat {
    display: none;
  }

  .merchant-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 11px;
  }

  .toolbar {
    padding: 12px;
    border-radius: 17px;
  }

  .sort-label {
    display: none;
  }

  .merchant-cta {
    flex-wrap: wrap;
    margin-top: 30px;
    padding: 18px;
  }

  .merchant-cta .ct-btn {
    margin-left: 0;
    width: 100%;
  }
}
</style>
