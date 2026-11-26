<template>
  <div class="brand" :class="{ light, compact }">
    <span class="brand-mark">
      <svg viewBox="0 0 64 64" aria-hidden="true">
        <defs>
          <linearGradient :id="gradientId" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#f58455" />
            <stop offset="1" stop-color="#d94b26" />
          </linearGradient>
        </defs>
        <rect x="0" y="0" width="64" height="64" rx="19" :fill="`url(#${gradientId})`" />
        <path d="M15 31h34c0 11-7.7 18-17 18s-17-7-17-18Z" fill="#fff8ec" />
        <path d="M12 26.5h40" stroke="#fff8ec" stroke-width="4.6" stroke-linecap="round" />
        <path d="M24 19c-2-3 2-5 0-8M32 19c-2-3 2-5 0-8M40 19c-2-3 2-5 0-8"
              stroke="#ffe0bb" stroke-width="3" stroke-linecap="round" />
        <path d="m32 35 1.7 3.3 3.7.5-2.7 2.7.7 3.7-3.4-1.8-3.4 1.8.7-3.7-2.7-2.7 3.7-.5L32 35Z"
              fill="#efb24d" />
      </svg>
    </span>
    <span class="brand-copy">
      <strong>矿大外卖你知我知</strong>
      <small>CUMT FOOD REVIEW</small>
    </span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  light: Boolean,
  compact: Boolean
})

const gradientId = computed(() => `brand-gradient-${Math.random().toString(36).slice(2, 8)}`)
</script>

<style scoped>
.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.brand-mark {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 43px;
  height: 43px;
  filter: drop-shadow(0 8px 13px rgba(190, 64, 31, 0.18));
  transition: transform 0.35s cubic-bezier(0.2, 0.8, 0.3, 1);
}

.brand:hover .brand-mark {
  transform: rotate(-5deg) scale(1.04);
}

.brand-mark svg {
  width: 100%;
  height: 100%;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.12;
  min-width: 0;
}

.brand-copy strong {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: -0.045em;
  white-space: nowrap;
  color: var(--ct-ink);
}

.brand-copy small {
  margin-top: 5px;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.19em;
  color: var(--ct-muted);
  white-space: nowrap;
}

.brand.light .brand-copy strong {
  color: #fffaf3;
}

.brand.light .brand-copy small {
  color: rgba(255, 250, 243, 0.55);
}

.brand.compact .brand-copy small {
  display: none;
}

@media (max-width: 760px) {
  .brand {
    gap: 9px;
  }

  .brand-mark {
    width: 37px;
    height: 37px;
  }

  .brand-copy strong {
    font-size: 15.5px;
  }

  .brand-copy small {
    font-size: 7px;
  }
}
</style>
