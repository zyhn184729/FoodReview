<template>
  <div class="auth-page">
    <section class="auth-visual">
      <div class="visual-image" :style="{ backgroundImage: `url(${image})` }" />
      <div class="visual-overlay" />
      <div class="visual-top">
        <router-link to="/" aria-label="返回首页">
          <BrandLogo light />
        </router-link>
        <router-link to="/" class="back-home">返回首页 <el-icon><Right /></el-icon></router-link>
      </div>

      <div class="visual-content">
        <p class="visual-kicker">{{ kicker }}</p>
        <h2>{{ heading }}</h2>
        <p class="visual-desc">{{ description }}</p>

        <div class="quote-card">
          <el-icon class="quote-icon"><ChatDotSquare /></el-icon>
          <p>“{{ quote }}”</p>
          <span>—— {{ quoteAuthor }}</span>
        </div>

        <div class="visual-tags">
          <span><i class="dot" />真实 UGC</span>
          <span><i class="dot" />无交易闭环</span>
          <span><i class="dot" />矿大同学专属</span>
        </div>
      </div>

      <div class="visual-bottom">
        <span>CUMT FOOD REVIEW</span>
        <span>EST. 2026 · XUZHOU</span>
      </div>
    </section>

    <section class="auth-panel">
      <div class="panel-top">
        <router-link to="/" class="mobile-brand" aria-label="返回首页">
          <BrandLogo compact />
        </router-link>
        <router-link to="/" class="panel-back"><el-icon><ArrowLeft /></el-icon>回到首页</router-link>
      </div>
      <div class="panel-inner">
        <div class="panel-heading">
          <span class="panel-eyebrow">{{ panelKicker }}</span>
          <h1>{{ panelTitle }}</h1>
          <p>{{ panelDescription }}</p>
        </div>
        <slot />
      </div>
      <footer class="panel-footer">
        <span>© 2026 矿大外卖你知我知</span>
      </footer>
    </section>
  </div>
</template>

<script setup>
import BrandLogo from './BrandLogo.vue'

defineProps({
  image: { type: String, default: '/images/posts/bbq-skewers.jpg' },
  kicker: { type: String, default: 'A COMMUNITY OF REAL TASTE' },
  heading: { type: String, default: '把每一顿外卖，吃成值得分享的故事。' },
  description: { type: String, default: '不接单、不配送、不刷分。只有矿大人真实吃出来的评价。' },
  quote: { type: String, default: '好的食评不是广告，是让下一位同学少走一点弯路。' },
  quoteAuthor: { type: String, default: '社区公约' },
  panelKicker: { type: String, default: 'WELCOME BACK' },
  panelTitle: { type: String, default: '欢迎回来' },
  panelDescription: { type: String, default: '登录后继续记录你的校园味觉地图。' }
})
</script>

<style scoped>
.auth-page {
  display: grid;
  grid-template-columns: minmax(0, 1.06fr) minmax(460px, 0.94fr);
  min-height: 100vh;
  background: var(--ct-bg);
}

.auth-visual {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 100vh;
  padding: 38px 43px 27px;
  color: #fff9ee;
}

.visual-image,
.visual-overlay {
  position: absolute;
  inset: 0;
}

.visual-image {
  background-size: cover;
  background-position: center;
  transform: scale(1.02);
}

.visual-overlay {
  background:
    linear-gradient(180deg, rgba(27, 20, 13, 0.52) 0%, rgba(27, 20, 13, 0.28) 35%, rgba(27, 20, 13, 0.84) 100%),
    linear-gradient(90deg, rgba(26, 20, 13, 0.62), transparent 62%);
}

.visual-top,
.visual-content,
.visual-bottom {
  position: relative;
  z-index: 1;
}

.visual-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-home {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 7px 13px;
  border: 1px solid rgba(255, 249, 237, 0.22);
  border-radius: 999px;
  color: rgba(255, 249, 237, 0.75);
  font-size: 10.5px;
  transition: all 0.2s ease;
  backdrop-filter: blur(7px);
}

.back-home:hover {
  border-color: rgba(255, 249, 237, 0.5);
  color: #fff;
}

.visual-content {
  max-width: 560px;
  padding: 40px 0 20px;
}

.visual-kicker {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  color: #f0c087;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 0.18em;
}

.visual-kicker::before {
  content: "";
  width: 20px;
  height: 1px;
  background: currentColor;
}

.visual-content h2 {
  margin: 19px 0 15px;
  max-width: 490px;
  font-family: var(--ct-font-serif);
  font-size: clamp(38px, 4.4vw, 57px);
  font-weight: 700;
  line-height: 1.26;
  letter-spacing: -0.045em;
  text-shadow: 0 4px 20px rgba(0, 0, 0, 0.18);
}

.visual-desc {
  max-width: 430px;
  margin: 0;
  color: rgba(255, 249, 238, 0.68);
  font-size: 12.5px;
  line-height: 1.9;
}

.quote-card {
  max-width: 410px;
  margin-top: 38px;
  padding: 20px 21px 17px;
  border: 1px solid rgba(255, 249, 238, 0.18);
  border-radius: 16px;
  background: rgba(255, 249, 238, 0.09);
  backdrop-filter: blur(14px);
}

.quote-icon {
  color: #e8b66f;
  font-size: 17px;
}

.quote-card p {
  margin: 8px 0 8px;
  color: rgba(255, 249, 238, 0.9);
  font-family: var(--ct-font-serif);
  font-size: 14.5px;
  font-style: italic;
  line-height: 1.7;
}

.quote-card span {
  color: rgba(255, 249, 238, 0.45);
  font-size: 9.5px;
}

.visual-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 25px;
}

.visual-tags span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 249, 238, 0.58);
  font-size: 9.5px;
}

.visual-tags .dot {
  width: 4px;
  height: 4px;
  background: #e5ad60;
}

.visual-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 18px;
  border-top: 1px solid rgba(255, 249, 238, 0.12);
  color: rgba(255, 249, 238, 0.35);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.auth-panel {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  padding: 34px 40px 24px;
  background:
    radial-gradient(600px 400px at 100% 0%, rgba(235, 200, 150, 0.22), transparent 60%),
    var(--ct-bg);
}

.panel-top {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  min-height: 38px;
}

.mobile-brand {
  display: none;
}

.panel-back {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ct-muted);
  font-size: 10.5px;
  transition: color 0.2s ease;
}

.panel-back:hover {
  color: var(--ct-primary);
}

.panel-inner {
  width: min(410px, 100%);
  margin: auto;
  padding: 34px 0;
}

.panel-heading {
  margin-bottom: 28px;
}

.panel-eyebrow {
  color: var(--ct-primary-deep);
  font-size: 8.5px;
  font-weight: 800;
  letter-spacing: 0.18em;
}

.panel-heading h1 {
  margin: 8px 0 7px;
  font-size: 35px;
  font-weight: 850;
  line-height: 1.2;
  letter-spacing: -0.045em;
}

.panel-heading p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 12.5px;
  line-height: 1.7;
}

.panel-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--ct-muted);
  font-size: 9px;
}

.panel-footer a {
  transition: color 0.2s ease;
}

.panel-footer a:hover {
  color: var(--ct-primary);
}

@media (max-width: 950px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .auth-visual {
    display: none;
  }

  .auth-panel {
    padding: 22px 24px 20px;
    min-height: 100vh;
  }

  .panel-top {
    justify-content: space-between;
  }

  .mobile-brand {
    display: inline-flex;
  }

  .panel-inner {
    padding: 45px 0 38px;
  }
}

@media (max-width: 520px) {
  .auth-panel {
    padding: 18px 20px 16px;
  }

  .panel-inner {
    width: 100%;
    padding: 40px 0 30px;
  }

  .panel-heading h1 {
    font-size: 31px;
  }

  .panel-footer {
    flex-direction: column;
    gap: 5px;
    align-items: flex-start;
  }
}
</style>
