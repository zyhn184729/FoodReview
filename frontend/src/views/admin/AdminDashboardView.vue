<template>
  <div class="dashboard-page">
    <div class="admin-page-head">
      <div>
        <p class="admin-eyebrow">OVERVIEW · 社区脉搏</p>
        <h1>数据看板</h1>
        <p class="admin-sub">今天也要把社区照看好。这里是平台此刻正在发生的事。</p>
      </div>
      <div class="head-actions">
        <span class="date-chip"><el-icon><Calendar /></el-icon>{{ todayLabel }}</span>
        <button class="admin-action-btn" type="button" :disabled="loading" @click="loadStats">
          <el-icon :class="{ 'is-loading': loading }"><Refresh /></el-icon>刷新数据
        </button>
      </div>
    </div>

    <div v-loading="loading" class="dashboard-content">
      <template v-if="stats">
        <div class="stats-grid">
          <div class="stat-card stat-users">
            <div class="stat-top">
              <span class="stat-icon"><el-icon><User /></el-icon></span>
              <span class="stat-tag">社区成员</span>
            </div>
            <div class="stat-value">{{ number(stats.userCount) }}</div>
            <div class="stat-bottom">
              <span>位注册同学</span>
              <span class="stat-deco">UID 10000+</span>
            </div>
          </div>
          <div class="stat-card stat-merchants">
            <div class="stat-top">
              <span class="stat-icon"><el-icon><Shop /></el-icon></span>
              <span class="stat-tag">商家收录</span>
            </div>
            <div class="stat-value">{{ number(stats.merchantCount) }}</div>
            <div class="stat-bottom">
              <span>家校园周边商家</span>
              <span class="stat-deco">实时评分</span>
            </div>
          </div>
          <div class="stat-card stat-posts">
            <div class="stat-top">
              <span class="stat-icon"><el-icon><Document /></el-icon></span>
              <span class="stat-tag">真实食评</span>
            </div>
            <div class="stat-value">{{ number(stats.postCount) }}</div>
            <div class="stat-bottom">
              <span>篇有效内容</span>
              <span class="stat-trend up"><el-icon><Top /></el-icon>今日 +{{ stats.todayPostCount }}</span>
            </div>
          </div>
          <div class="stat-card stat-comments">
            <div class="stat-top">
              <span class="stat-icon"><el-icon><ChatDotRound /></el-icon></span>
              <span class="stat-tag">同学讨论</span>
            </div>
            <div class="stat-value">{{ number(stats.commentCount) }}</div>
            <div class="stat-bottom">
              <span>条友善评论</span>
              <span class="stat-deco">UGC 社区</span>
            </div>
          </div>
        </div>

        <div class="dashboard-charts">
          <div class="panel trend-panel">
            <div class="panel-head">
              <div>
                <h2>近 7 日食评趋势</h2>
                <p>每天新发布的真实食评数量</p>
              </div>
              <span class="panel-pill"><i class="dot" />NEW POSTS</span>
            </div>
            <div ref="trendChartRef" class="chart chart-line" />
          </div>

          <div class="panel rating-panel">
            <div class="panel-head">
              <div>
                <h2>星级分布</h2>
                <p>全站帖子的评分构成</p>
              </div>
            </div>
            <div class="rating-chart-wrap">
              <div ref="ratingChartRef" class="chart chart-pie" />
              <div class="pie-center">
                <strong>{{ number(stats.postCount) }}</strong>
                <span>篇食评</span>
              </div>
            </div>
            <div class="rating-legend">
              <span v-for="(item, index) in ratingItems" :key="item.rating">
                <i :style="{ background: ratingColors[index] }" />{{ item.rating }} 星
                <b>{{ item.count }}</b>
              </span>
            </div>
          </div>
        </div>

        <div class="dashboard-bottom">
          <div class="panel merchants-panel">
            <div class="panel-head">
              <div>
                <h2>商家口碑榜</h2>
                <p>按综合评分与食评数量排序</p>
              </div>
              <router-link to="/admin/merchants" class="panel-link">管理商家 <el-icon><Right /></el-icon></router-link>
            </div>
            <div class="merchant-rank-list">
              <router-link
                v-for="(merchant, index) in stats.topMerchants"
                :key="merchant.sid"
                :to="`/admin/merchants`"
                class="merchant-rank-row"
              >
                <span class="rank-no" :class="{ top: index < 3 }">{{ String(index + 1).padStart(2, '0') }}</span>
                <span class="rank-thumb">
                  <img v-if="merchant.image" :src="merchant.image" :alt="merchant.name" />
                </span>
                <span class="rank-main">
                  <strong>{{ merchant.name }}</strong>
                  <span class="rank-bar"><i :style="{ width: `${(merchant.avgRating / 5) * 100}%` }" /></span>
                </span>
                <span class="rank-count">{{ merchant.postCount }} 篇</span>
                <span class="rank-rating"><el-icon><StarFilled /></el-icon>{{ merchant.avgRating.toFixed(1) }}</span>
              </router-link>
              <div v-if="!stats.topMerchants?.length" class="panel-empty">暂无商家数据</div>
            </div>
          </div>

          <div class="panel recent-panel">
            <div class="panel-head">
              <div>
                <h2>最新发布</h2>
                <p>刚刚出现在社区里的内容</p>
              </div>
              <router-link to="/admin/posts" class="panel-link">全部帖子 <el-icon><Right /></el-icon></router-link>
            </div>
            <div class="recent-list">
              <router-link
                v-for="post in stats.recentPosts"
                :key="post.pid"
                :to="`/posts/${post.pid}`"
                target="_blank"
                class="recent-item"
              >
                <span class="recent-cover">
                  <img v-if="post.images?.[0]" :src="post.images[0]" :alt="post.title" />
                  <span v-else class="recent-cover-fallback"><el-icon><Dish /></el-icon></span>
                </span>
                <span class="recent-info">
                  <strong>{{ post.title }}</strong>
                  <span>{{ post.authorName }} · {{ post.merchantName || '未关联商家' }}</span>
                </span>
                <span class="recent-rating"><el-icon><StarFilled /></el-icon>{{ post.rating }}</span>
              </router-link>
              <div v-if="!stats.recentPosts?.length" class="panel-empty">暂无帖子</div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { adminApi } from '@/api'

const loading = ref(true)
const stats = ref(null)
const trendChartRef = ref(null)
const ratingChartRef = ref(null)
let trendChart = null
let ratingChart = null

const ratingColors = ['#dbb06b', '#d69054', '#cc7242', '#b95734', '#8d3f2b']
const ratingItems = computed(() => stats.value?.ratingDistribution || [])

const todayLabel = computed(() => {
  const date = new Date()
  return `${date.getMonth() + 1} 月 ${date.getDate()} 日 · 周${'日一二三四五六'[date.getDay()]}`
})

function number(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

async function loadStats() {
  loading.value = true
  try {
    stats.value = await adminApi.stats()
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function renderCharts() {
  if (!stats.value) return

  if (trendChartRef.value) {
    trendChart?.dispose()
    trendChart = echarts.init(trendChartRef.value)
    const trend = stats.value.postTrend || []
    trendChart.setOption({
      animationDuration: 900,
      grid: { left: 8, right: 16, top: 28, bottom: 8, containLabel: true },
      tooltip: {
        trigger: 'axis',
        backgroundColor: '#27221b',
        borderWidth: 0,
        padding: [9, 12],
        textStyle: { color: '#fff9ef', fontSize: 11 },
        axisPointer: { type: 'line', lineStyle: { color: 'rgba(226,91,53,.3)' } }
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: trend.map((item) => item.date),
        axisLine: { lineStyle: { color: 'rgba(58,45,27,.12)' } },
        axisTick: { show: false },
        axisLabel: { color: '#8a8072', fontSize: 9, margin: 12 }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: 'rgba(58,45,27,.07)', type: 'dashed' } },
        axisLabel: { color: '#8a8072', fontSize: 9 }
      },
      series: [{
        type: 'line',
        data: trend.map((item) => item.count),
        smooth: 0.4,
        symbol: 'circle',
        symbolSize: 7,
        showSymbol: true,
        lineStyle: { width: 2.5, color: '#d96a3f' },
        itemStyle: { color: '#d96a3f', borderColor: '#fffaf2', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(226,91,53,.24)' },
            { offset: 1, color: 'rgba(226,91,53,.015)' }
          ])
        }
      }]
    })
  }

  if (ratingChartRef.value) {
    ratingChart?.dispose()
    ratingChart = echarts.init(ratingChartRef.value)
    const distribution = stats.value.ratingDistribution || []
    ratingChart.setOption({
      animationDuration: 900,
      tooltip: {
        trigger: 'item',
        backgroundColor: '#27221b',
        borderWidth: 0,
        textStyle: { color: '#fff9ef', fontSize: 11 },
        formatter: '{b}: {c} 篇 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: ['62%', '82%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderColor: '#fffdf9',
          borderWidth: 3,
          borderRadius: 5
        },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 4 },
        data: distribution.map((item, index) => ({
          value: item.count,
          name: `${item.rating} 星`,
          itemStyle: { color: ratingColors[index] }
        }))
      }]
    })
  }
}

function handleResize() {
  trendChart?.resize()
  ratingChart?.resize()
}

onMounted(() => {
  loadStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  ratingChart?.dispose()
})
</script>

<style scoped>
.admin-page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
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
  font-size: 28px;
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
  gap: 9px;
}

.date-chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.6);
  color: var(--ct-muted);
  font-size: 9px;
}

.admin-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 13px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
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

.dashboard-content {
  min-height: 400px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 15px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  padding: 19px 19px 15px;
  border: 1px solid var(--ct-line);
  border-radius: 16px;
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-xs);
}

.stat-card::after {
  content: "";
  position: absolute;
  top: -30px;
  right: -25px;
  width: 105px;
  height: 105px;
  border-radius: 50%;
  opacity: 0.11;
}

.stat-users::after { background: #4f7f6e; }
.stat-merchants::after { background: #d69c4d; }
.stat-posts::after { background: #cf6241; }
.stat-comments::after { background: #62789d; }

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  font-size: 15px;
}

.stat-users .stat-icon { background: var(--ct-green-soft); color: var(--ct-green); }
.stat-merchants .stat-icon { background: var(--ct-gold-soft); color: #a7782e; }
.stat-posts .stat-icon { background: var(--ct-primary-soft); color: var(--ct-primary-deep); }
.stat-comments .stat-icon { background: #e9edf4; color: #5c7194; }

.stat-tag {
  color: var(--ct-muted);
  font-size: 8.5px;
}

.stat-value {
  margin: 13px 0 10px;
  font-family: var(--ct-font-serif);
  font-size: 36px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.045em;
}

.stat-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  color: var(--ct-muted);
  font-size: 8.5px;
}

.stat-deco {
  color: #b6a990;
  font-size: 7.5px;
  letter-spacing: 0.04em;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 8px;
  font-weight: 650;
}

.stat-trend.up {
  color: var(--ct-green);
}

.dashboard-charts {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(280px, 0.8fr);
  gap: 15px;
  margin-top: 15px;
}

.panel {
  border: 1px solid var(--ct-line);
  border-radius: 16px;
  background: var(--ct-surface);
  box-shadow: var(--ct-shadow-xs);
}

.trend-panel,
.rating-panel,
.merchants-panel,
.recent-panel {
  padding: 20px 20px 15px;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.panel-head h2 {
  margin: 0;
  font-size: 14px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.panel-head p {
  margin: 3px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
}

.panel-pill {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 8px;
  border-radius: 999px;
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
  font-size: 7px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.panel-pill .dot {
  width: 4px;
  height: 4px;
  background: currentColor;
  animation: pulse-dot 2s infinite;
}

.panel-link {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: var(--ct-muted);
  font-size: 8.5px;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.panel-link:hover {
  color: var(--ct-primary);
}

.chart {
  width: 100%;
}

.chart-line {
  height: 245px;
  margin-top: 9px;
}

.rating-chart-wrap {
  position: relative;
  height: 185px;
  margin-top: 8px;
}

.chart-pie {
  height: 100%;
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.pie-center strong {
  font-family: var(--ct-font-serif);
  font-size: 25px;
  font-weight: 700;
  line-height: 1;
}

.pie-center span {
  margin-top: 4px;
  color: var(--ct-muted);
  font-size: 8px;
}

.rating-legend {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 5px;
  padding-top: 5px;
}

.rating-legend span {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: var(--ct-muted);
  font-size: 7.5px;
}

.rating-legend i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
}

.rating-legend b {
  color: var(--ct-ink-soft);
  font-size: 10px;
  font-weight: 750;
}

.dashboard-bottom {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.9fr);
  gap: 15px;
  margin-top: 15px;
}

.merchant-rank-list,
.recent-list {
  margin-top: 10px;
}

.merchant-rank-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 2px;
  border-bottom: 1px solid var(--ct-line);
}

.merchant-rank-row:last-child {
  border-bottom: 0;
}

.rank-no {
  flex: 0 0 auto;
  width: 20px;
  color: #b7a98f;
  font-family: var(--ct-font-serif);
  font-size: 9px;
  font-style: italic;
}

.rank-no.top {
  color: var(--ct-primary);
  font-weight: 800;
}

.rank-thumb {
  flex: 0 0 auto;
  width: 32px;
  height: 32px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
}

.rank-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rank-main {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.rank-main strong {
  overflow: hidden;
  font-size: 10.5px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-bar {
  display: block;
  height: 3px;
  overflow: hidden;
  border-radius: 9px;
  background: var(--ct-bg-deep);
}

.rank-bar i {
  display: block;
  height: 100%;
  border-radius: 9px;
  background: linear-gradient(90deg, #e5b565, #d26a3f);
}

.rank-count {
  flex: 0 0 auto;
  color: var(--ct-muted);
  font-size: 8px;
}

.rank-rating {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  flex: 0 0 auto;
  min-width: 35px;
  justify-content: flex-end;
  color: var(--ct-primary-deep);
  font-size: 11px;
  font-weight: 800;
}

.rank-rating .el-icon {
  color: #dfa33e;
  font-size: 9px;
}

.recent-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 2px;
  border-bottom: 1px solid var(--ct-line);
}

.recent-item:last-child {
  border-bottom: 0;
}

.recent-cover {
  flex: 0 0 auto;
  width: 37px;
  height: 37px;
  overflow: hidden;
  border-radius: 8px;
  background: var(--ct-bg-deep);
}

.recent-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recent-cover-fallback {
  display: grid;
  place-items: center;
  height: 100%;
  color: #b29b79;
  font-size: 14px;
}

.recent-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.recent-info strong {
  overflow: hidden;
  font-size: 10px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.recent-info span {
  overflow: hidden;
  color: var(--ct-muted);
  font-size: 8px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.recent-rating {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  flex: 0 0 auto;
  color: #b17b28;
  font-size: 9px;
  font-weight: 750;
}

.recent-rating .el-icon {
  font-size: 8px;
}

.panel-empty {
  padding: 30px 0;
  color: var(--ct-muted);
  font-size: 9px;
  text-align: center;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dashboard-charts,
  .dashboard-bottom {
    grid-template-columns: 1fr;
  }

  .rating-chart-wrap {
    height: 210px;
  }
}

@media (max-width: 700px) {
  .admin-page-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }

  .head-actions {
    width: 100%;
    justify-content: space-between;
  }

  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }

  .stat-card {
    padding: 15px 14px 12px;
  }

  .stat-value {
    font-size: 30px;
  }

  .stat-deco {
    display: none;
  }

  .trend-panel,
  .rating-panel,
  .merchants-panel,
  .recent-panel {
    padding: 16px 14px 12px;
  }

  .chart-line {
    height: 210px;
  }

  .rating-legend {
    grid-template-columns: repeat(5, 1fr);
  }
}
</style>
