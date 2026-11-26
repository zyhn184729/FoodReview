<template>
  <router-link
    :to="{ name: 'merchant-detail', params: { sid: merchant.sid } }"
    class="merchant-card card-hover"
  >
    <div class="merchant-cover" :class="{ 'cover-fallback': !merchant.image || imageFailed }">
      <img
        v-if="merchant.image && !imageFailed"
        :src="merchant.image"
        :alt="merchant.name"
        loading="lazy"
        @error="imageFailed = true"
      />
      <div class="merchant-shade" />
      <span class="category">{{ merchant.category || '校园好味' }}</span>
      <span class="rank" v-if="rank">
        <el-icon><Trophy /></el-icon> TOP {{ rank }}
      </span>
      <div class="rating-float">
        <span class="score">{{ ratingText }}</span>
        <RatingStars :rating="merchant.avgRating" :size="10" :show-value="false" />
      </div>
    </div>

    <div class="merchant-body">
      <div class="merchant-heading">
        <h3>{{ merchant.name }}</h3>
        <span class="arrow"><el-icon><Right /></el-icon></span>
      </div>
      <p>{{ merchant.description || '一家值得被认真记录的校园周边小店。' }}</p>
      <div class="merchant-footer">
        <span class="post-count">{{ merchant.postCount || 0 }} 篇食评</span>
        <span class="sid">SID {{ merchant.sid }}</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import RatingStars from './RatingStars.vue'

const props = defineProps({
  merchant: { type: Object, required: true },
  rank: { type: [Number, String], default: 0 }
})

const imageFailed = ref(false)
const ratingText = computed(() => {
  const value = Number(props.merchant.avgRating || 0)
  return value > 0 ? value.toFixed(1) : '—'
})
watch(() => props.merchant.sid, () => { imageFailed.value = false })
</script>

<style scoped>
.merchant-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.93);
  box-shadow: var(--ct-shadow-xs);
}

.merchant-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: #e7ddce;
}

.merchant-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.65s cubic-bezier(0.2, 0.75, 0.3, 1);
}

.merchant-card:hover .merchant-cover img {
  transform: scale(1.055);
}

.merchant-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(26, 20, 12, 0.22), transparent 45%, rgba(26, 20, 12, 0.44));
}

.category {
  position: absolute;
  top: 13px;
  left: 13px;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(255, 252, 245, 0.9);
  color: var(--ct-ink);
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(6px);
}

.rank {
  position: absolute;
  top: 13px;
  right: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 9px;
  border-radius: 999px;
  background: rgba(37, 55, 46, 0.78);
  color: #fff8eb;
  font-size: 10.5px;
  font-weight: 750;
  backdrop-filter: blur(6px);
}

.rating-float {
  position: absolute;
  right: 14px;
  bottom: 13px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 11px;
  border-radius: 12px;
  background: rgba(255, 252, 245, 0.94);
  box-shadow: 0 7px 20px rgba(25, 18, 10, 0.16);
  backdrop-filter: blur(8px);
}

.rating-float .score {
  color: var(--ct-primary-deep);
  font-size: 17px;
  font-weight: 850;
  letter-spacing: -0.03em;
  line-height: 1;
}

.merchant-body {
  flex: 1;
  padding: 17px 19px 18px;
}

.merchant-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.merchant-heading h3 {
  margin: 0;
  font-size: 19px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.arrow {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--ct-bg-deep);
  color: var(--ct-ink-soft);
  font-size: 12px;
  transition: all 0.25s ease;
}

.merchant-card:hover .arrow {
  background: var(--ct-primary);
  color: #fff;
  transform: translateX(2px);
}

.merchant-body p {
  margin: 8px 0 16px;
  color: var(--ct-muted);
  font-size: 12.5px;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.merchant-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 13px;
  border-top: 1px solid var(--ct-line);
  color: var(--ct-muted);
  font-size: 11px;
}

.post-count {
  color: var(--ct-green);
  font-weight: 700;
}

.sid {
  letter-spacing: 0.08em;
  font-size: 10px;
}

@media (max-width: 680px) {
  .merchant-cover {
    aspect-ratio: 1 / 1;
  }

  .category {
    top: 8px;
    left: 8px;
    padding: 3px 7px;
    font-size: 8.5px;
  }

  .rating-float {
    right: 8px;
    bottom: 8px;
    gap: 3px;
    padding: 4px 7px;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(25, 18, 10, 0.14);
  }

  .rating-float .score {
    font-size: 13px;
  }

  .rating-float :deep(.rating-stars) {
    display: none;
  }

  .merchant-body {
    padding: 11px 10px 10px;
  }

  .merchant-heading h3 {
    overflow: hidden;
    font-size: 14px;
    white-space: nowrap;
    text-overflow: ellipsis;
  }

  .arrow {
    width: 21px;
    height: 21px;
    font-size: 9px;
  }

  .merchant-body p {
    margin: 5px 0 9px;
    font-size: 10px;
    line-height: 1.55;
  }

  .merchant-footer {
    padding-top: 8px;
    font-size: 8.5px;
  }

  .post-count {
    font-size: 8.5px;
  }

  .sid {
    font-size: 7px;
  }
}
</style>
