<template>
  <div class="image-uploader">
    <div class="image-grid" :class="{ single: max === 1 }">
      <div v-for="(url, index) in modelValue" :key="`${url}-${index}`" class="image-tile">
        <el-image
          :src="url"
          fit="cover"
          :preview-src-list="modelValue"
          :initial-index="index"
          preview-teleported
          hide-on-click-modal
        />
        <button type="button" class="remove-btn" title="移除图片" @click="removeAt(index)">
          <el-icon><Close /></el-icon>
        </button>
      </div>

      <button
        v-if="modelValue.length < max"
        type="button"
        class="upload-tile"
        :class="{ loading: uploading > 0 }"
        @click="triggerInput"
      >
        <el-icon v-if="uploading > 0" class="is-loading"><Loading /></el-icon>
        <el-icon v-else><Plus /></el-icon>
        <span>{{ uploading > 0 ? '上传中' : '添加图片' }}</span>
        <small>{{ modelValue.length }}/{{ max }}</small>
      </button>
    </div>
    <p class="upload-tip">
      <el-icon><InfoFilled /></el-icon>
      支持 JPG / PNG / WEBP / GIF，单张不超过 10MB
    </p>
    <input
      ref="inputRef"
      type="file"
      accept="image/jpeg,image/png,image/webp,image/gif"
      :multiple="max > 1"
      hidden
      @change="onChange"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadApi } from '@/api'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  max: { type: Number, default: 9 },
  admin: Boolean
})

const emit = defineEmits(['update:modelValue'])
const inputRef = ref(null)
const uploading = ref(0)

function triggerInput() {
  if (uploading.value > 0) return
  inputRef.value?.click()
}

async function onChange(event) {
  const files = Array.from(event.target.files || [])
  event.target.value = ''
  if (!files.length) return

  const remaining = props.max - props.modelValue.length
  if (remaining <= 0) {
    ElMessage.warning(`最多上传 ${props.max} 张图片`)
    return
  }

  const valid = []
  for (const file of files.slice(0, remaining)) {
    if (!file.type.startsWith('image/')) {
      ElMessage.warning(`${file.name} 不是图片文件`)
      continue
    }
    if (file.size > 10 * 1024 * 1024) {
      ElMessage.warning(`${file.name} 超过 10MB`)
      continue
    }
    valid.push(file)
  }
  if (!valid.length) return

  uploading.value = valid.length
  const uploaded = []
  await Promise.all(valid.map(async (file) => {
    try {
      const data = await uploadApi.upload(file, props.admin)
      uploaded.push(data.url)
    } catch {
      // 错误提示由请求拦截器统一处理
    }
  }))
  uploading.value = 0

  if (uploaded.length) {
    emit('update:modelValue', [...props.modelValue, ...uploaded])
  }
}

function removeAt(index) {
  const next = [...props.modelValue]
  next.splice(index, 1)
  emit('update:modelValue', next)
}
</script>

<style scoped>
.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(112px, 1fr));
  gap: 11px;
}

.image-tile,
.upload-tile {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  border-radius: 13px;
}

.image-tile {
  background: var(--ct-bg-deep);
  border: 1px solid var(--ct-line);
}

.image-tile :deep(.el-image) {
  width: 100%;
  height: 100%;
  display: block;
}

.remove-btn {
  position: absolute;
  top: 6px;
  right: 6px;
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  border: 0;
  border-radius: 50%;
  background: rgba(28, 22, 14, 0.66);
  color: #fff;
  font-size: 11px;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.2s ease, background 0.2s ease;
  backdrop-filter: blur(4px);
}

.image-tile:hover .remove-btn {
  opacity: 1;
}

.remove-btn:hover {
  background: var(--ct-danger);
}

.upload-tile {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5px;
  border: 1.5px dashed var(--ct-line-strong);
  background: rgba(247, 243, 235, 0.55);
  color: var(--ct-muted);
  cursor: pointer;
  transition: all 0.2s ease;
}

.upload-tile:hover {
  border-color: var(--ct-primary);
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
}

.upload-tile .el-icon {
  font-size: 24px;
}

.upload-tile span {
  font-size: 12px;
  font-weight: 650;
}

.upload-tile small {
  font-size: 10px;
  opacity: 0.7;
}

.upload-tile.loading {
  cursor: wait;
  border-style: solid;
}

.upload-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 10px 0 0;
  color: var(--ct-muted);
  font-size: 11.5px;
}

.image-grid.single {
  grid-template-columns: minmax(112px, 160px);
}

@media (max-width: 520px) {
  .image-grid {
    grid-template-columns: repeat(auto-fill, minmax(92px, 1fr));
  }
}
</style>
