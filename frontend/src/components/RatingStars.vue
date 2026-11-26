<template>
  <span class="rating-stars" :class="{ compact }" :title="`${Number(rating || 0).toFixed(1)} 星`">
    <span
      v-for="index in 5"
      :key="index"
      class="star"
      :style="{ width: `${size}px`, height: `${size}px` }"
    >
      <svg class="star-bg" viewBox="0 0 24 24" aria-hidden="true">
        <path d="m12 2.8 2.75 5.67 6.25.9-4.53 4.4 1.07 6.22L12 17.06 6.46 20l1.07-6.22L3 9.37l6.25-.9L12 2.8Z" />
      </svg>
      <span class="star-fill" :style="{ width: `${fillRatio(index)}%` }">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="m12 2.8 2.75 5.67 6.25.9-4.53 4.4 1.07 6.22L12 17.06 6.46 20l1.07-6.22L3 9.37l6.25-.9L12 2.8Z" />
        </svg>
      </span>
    </span>
    <strong v-if="showValue" class="rating-number">{{ displayValue }}</strong>
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  rating: { type: [Number, String], default: 0 },
  showValue: { type: Boolean, default: true },
  size: { type: Number, default: 14 },
  compact: Boolean
})

const displayValue = computed(() => {
  const value = Number(props.rating || 0)
  return value > 0 ? value.toFixed(1) : '暂无'
})

function fillRatio(index) {
  const value = Number(props.rating || 0)
  return Math.min(100, Math.max(0, (value - (index - 1)) * 100))
}
</script>

<style scoped>
.rating-stars {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  line-height: 1;
  vertical-align: middle;
}

.star {
  position: relative;
  display: inline-block;
  flex: 0 0 auto;
}

.star svg {
  width: 100%;
  height: 100%;
  display: block;
}

.star-bg {
  fill: #e3d9c8;
}

.star-fill {
  position: absolute;
  inset: 0 auto 0 0;
  overflow: hidden;
  display: block;
}

.star-fill svg {
  fill: #e5a63c;
  filter: drop-shadow(0 1px 1px rgba(196, 128, 26, 0.15));
}

.rating-number {
  margin-left: 6px;
  color: var(--ct-ink);
  font-size: 13px;
  font-weight: 800;
  letter-spacing: 0;
}

.compact .rating-number {
  font-size: 12px;
}
</style>
