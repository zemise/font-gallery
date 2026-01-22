<script setup lang="ts">
import {ref, onMounted, onBeforeUnmount, computed, watch} from 'vue'
import type {FontItem} from '@/api/fonts'
import {ensureFontLoaded} from '@/utils/fontLoader'
import {limit} from '@/utils/concurrency'

const props = defineProps<{
  font: FontItem
  primaryText?: string
  secondaryText?: string
  isFav: boolean
}>()

const emit = defineEmits<{
  (e: 'toggle-fav', id: string): void
}>()

const el = ref<HTMLElement | null>(null)
let io: IntersectionObserver | null = null
const ready = ref(false)

// 避免系统同名 family 冲突，使用稳定别名
const previewFamily = computed(() => `preview-${props.font.id}`)
const mainText = computed(() => props.primaryText ?? props.font.family)
const subText = computed(() => props.secondaryText ?? '')
const mainSize = ref(28)
const subSize = computed(() => Math.max(12, Math.round(mainSize.value * 0.55)))
const digitsSize = computed(() => Math.max(12, Math.round(mainSize.value * 0.5)))

const previewRef = ref<HTMLElement | null>(null)
let ro: ResizeObserver | null = null

function clamp(min: number, val: number, max: number) {
  return Math.min(max, Math.max(min, val))
}

function updateSizes() {
  if (!previewRef.value) return
  const width = previewRef.value.clientWidth
  const height = previewRef.value.clientHeight
  const text = mainText.value || ''
  const safeLen = Math.max(4, text.length)
  const rawW = (width / safeLen) * 1.35
  const rawH = height * 0.45
  mainSize.value = clamp(16, Math.round(Math.min(rawW, rawH)), 46)
}

onMounted(() => {
  io = new IntersectionObserver(async (entries) => {
    if (!entries[0]?.isIntersecting) return
    try {
      await limit(() => ensureFontLoaded(props.font.id, previewFamily.value, props.font.url))
      ready.value = true
    } finally {
      io?.disconnect()
    }
  }, {rootMargin: '240px'})

  if (el.value) io.observe(el.value)
})

onMounted(() => {
  if (previewRef.value) {
    ro = new ResizeObserver(() => updateSizes())
    ro.observe(previewRef.value)
  }
  updateSizes()
})

onBeforeUnmount(() => {
  io?.disconnect()
  ro?.disconnect()
})

watch(mainText, () => updateSizes())
</script>

<template>
  <div ref="el" class="card">
    <a
      class="download"
      :href="font.url"
      :download="font.fileName"
      title="Download"
    >
      立即下载
    </a>

    <button class="fav" :class="{ on: isFav }" @click="emit('toggle-fav', font.id)">
      {{ isFav ? '★' : '☆' }}
    </button>

    <div
        ref="previewRef"
        class="preview"
        :style="{
        fontFamily: ready ? previewFamily : 'system-ui',
      }"
    >
      <div class="preview-main" :style="{ fontSize: mainSize + 'px' }">
        {{ mainText }}
      </div>
      <div v-if="subText" class="preview-sub" :style="{ fontSize: subSize + 'px' }">
        {{ subText }}
      </div>
      <div class="preview-digits" :style="{ fontSize: digitsSize + 'px' }">
        1234567890
      </div>
    </div>

    <div class="sub">
      <span class="chip">{{ font.format.toUpperCase() }}</span>
      <span class="chip">{{ Math.round(font.sizeBytes / 1024) }} KB</span>
    </div>
  </div>
</template>

<style scoped>
.card {
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  background: #4A4A4A;
  height: 280px;
  box-sizing: border-box;
  position: relative
}

.card:hover {
  background: #2C2C2C
}

.card:hover .preview,
.card:hover .preview-sub,
.card:hover .preview-digits,
.card:hover .sub,
.card:hover .chip {
  color: #949394;
  border-color: #3a3a3a
}

.card:hover .preview {
  color: #949394
}

.card:hover .download {
  background: #3FAE6E;
  color: #ffffff;
  border-color: #3FAE6E
}

.card:hover .chip {
  background: #2C2C2C
}

.fav {
  position: absolute;
  top: 8px;
  left: 8px;
  border: 1px solid #5a5a5a;
  background: #4A4A4A;
  border-radius: 999px;
  width: 30px;
  height: 30px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  cursor: pointer
}

.fav.on {
  border-color: #6ED796;
  background: #6ED796;
  color: #ffffff
}

.download {
  position: absolute;
  top: 8px;
  right: 8px;
  border: 1px solid #6ED796;
  background: #6ED796;
  border-radius: 999px;
  padding: 6px 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.15s ease
}

.download:hover {
  background: #79E6A3;
  border-color: #79E6A3
}

.card:hover .download {
  opacity: 1;
  pointer-events: auto
}

.preview {
  line-height: 1.15;
  color: #ffffff;
  min-height: 120px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  gap: 6px;
  padding: 32px 4px 6px;
  flex: 1
}

.preview-main {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%
}

.preview-sub {
  color: #ffffff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%
}

.preview-digits {
  color: #ffffff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%
}

.sub {
  display: flex;
  gap: 8px;
  color: #ffffff;
  font-size: 12px;
  justify-content: center;
  align-items: center;
  margin-top: auto
}

.chip {
  border: 1px solid #5a5a5a;
  background: #4A4A4A;
  border-radius: 999px;
  padding: 4px 10px;
  font-size: 12px;
  color: #ffffff
}
</style>
