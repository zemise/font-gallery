<script setup lang="ts">
import {computed, onBeforeUnmount, onMounted, ref, watch} from 'vue'
import type {FontItem} from '@/api/fonts'
import {ensureFontLoaded} from '@/utils/fontLoader'
import {limit} from '@/utils/concurrency'

const props = defineProps<{
  font: FontItem
  primaryText?: string
  secondaryText?: string
  previewText?: string
  isFav: boolean
}>()

const emit = defineEmits<{
  (e: 'toggle-fav', id: string): void
}>()

const el = ref<HTMLElement | null>(null)
let io: IntersectionObserver | null = null
const ready = ref(false)

const previewFamily = computed(() => `preview-${props.font.id}`)
const mainText = computed(() => props.primaryText ?? props.font.family)
const subText = computed(() => props.secondaryText ?? '')
const previewLine = computed(() => (props.previewText || '').trim())
const mainSize = ref(24)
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
  const rawW = (width / safeLen) * 1.2
  const rawH = height * 0.45
  mainSize.value = clamp(14, Math.round(Math.min(rawW, rawH)), 32)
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
  <div ref="el" class="row-card">
    <button class="fav" :class="{ on: isFav }" @click="emit('toggle-fav', font.id)">
      {{ isFav ? '★' : '☆' }}
    </button>

    <div
      ref="previewRef"
      class="mini-card"
      :style="{ fontFamily: ready ? previewFamily : 'system-ui' }"
    >
      <div class="mini-main" :style="{ fontSize: mainSize + 'px' }">
        {{ mainText }}
      </div>
      <div v-if="subText" class="mini-sub" :style="{ fontSize: subSize + 'px' }">
        {{ subText }}
      </div>
      <div class="mini-digits" :style="{ fontSize: digitsSize + 'px' }">
        1234567890
      </div>
    </div>

    <div class="center">
      <div class="name" :style="{ fontFamily: ready ? previewFamily : 'system-ui' }">
        {{ mainText }}
      </div>
      <div
        v-if="previewLine"
        class="row-preview"
        :style="{ fontFamily: ready ? previewFamily : 'system-ui' }"
      >
        {{ previewLine }}
      </div>
    </div>

    <a class="download" :href="font.url" :download="font.fileName">
      立即下载
    </a>
  </div>
</template>

<style scoped>
.row-card {
  display: grid;
  grid-template-columns: 200px 1fr auto;
  gap: 22px;
  align-items: center;
  padding: 12px 16px;
  background: #ffffff;
  border: 1px solid var(--border);
  border-radius: 16px;
  position: relative;
  width: 100%;
  box-sizing: border-box;
  height: 180px
}

.mini-card {
  height: 140px;
  border-radius: 14px;
  background: #4A4A4A;
  color: #ffffff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px
}

.mini-main,
.mini-sub,
.mini-digits {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
  text-align: center
}

.name {
  font-size: clamp(18px, 2.2vw, 28px);
  font-weight: 600;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-align: center
}

.center {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center
}

.row-preview {
  margin-top: 6px;
  font-size: clamp(18px, 2.2vw, 28px);
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-align: left
}

.download {
  border: 1px solid #6ED796;
  background: #6ED796;
  color: #ffffff;
  border-radius: 999px;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  justify-self: end
}

.download:hover {
  background: #7FE2A2;
  border-color: #7FE2A2
}

.fav {
  position: absolute;
  top: 10px;
  left: 10px;
  border: 1px solid #5a5a5a;
  background: #4A4A4A;
  border-radius: 999px;
  width: 28px;
  height: 28px;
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

@media (max-width: 900px) {
  .row-card {
    grid-template-columns: 160px 1fr auto;
    gap: 12px
  }

  .mini-card {
    height: 120px
  }
}
</style>
