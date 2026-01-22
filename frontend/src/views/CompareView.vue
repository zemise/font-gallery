<script setup lang="ts">
import {computed, ref, onMounted} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {fetchFonts, type FontItem} from '@/api/fonts'
import {ensureFontLoaded} from '@/utils/fontLoader'
import {limit} from '@/utils/concurrency'

const route = useRoute()
const router = useRouter()

const sampleText = ref('AaBbCc 012345 中文预览 The quick brown fox jumps over the lazy dog.')
const fontSize = ref(30)

const ids = computed(() => {
  const raw = String(route.query.ids || '')
  return raw.split(',').map(s => s.trim()).filter(Boolean)
})

const fonts = ref<FontItem[]>([])
const loading = ref(false)

async function loadFontsByIds() {
  loading.value = true
  try {
    // 简化：为了拿到 FontItem 信息，这里直接拉一页并过滤（MVP）
    // 更严谨：后端加一个 POST /api/fonts/byIds 返回指定集合
    const page0 = await fetchFonts({page: 0, size: 2000})
    const map = new Map(page0.items.map(it => [it.id, it]))
    fonts.value = ids.value.map(id => map.get(id)).filter(Boolean) as FontItem[]

    // 预加载这些字体（并发受限）
    await Promise.all(fonts.value.map(f => limit(() => ensureFontLoaded(f.id, `preview-${f.id}`, f.url))))
  } finally {
    loading.value = false
  }
}

function back() {
  router.push('/')
}

onMounted(loadFontsByIds)
</script>

<template>
  <div class="wrap">
    <div class="bar">
      <button class="btn" @click="back">← Back</button>

      <input class="input" v-model="sampleText" placeholder="Sample text..."/>
      <label class="label">
        Size
        <input type="range" min="12" max="72" v-model="fontSize"/>
        <span class="num">{{ fontSize }}</span>
      </label>
    </div>

    <div class="content">
      <div v-if="loading" class="hint">Loading fonts...</div>

      <div class="cols">
        <div v-for="f in fonts" :key="f.id" class="col">
          <div class="name">{{ f.family }}</div>
          <div class="file">{{ f.fileName }}</div>
          <div class="preview" :style="{ fontFamily: `preview-${f.id}`, fontSize: fontSize + 'px' }">
            {{ sampleText }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.wrap {
  min-height: 100vh;
  color: var(--text)
}

.bar {
  position: sticky;
  top: 0;
  z-index: 10;
  background: linear-gradient(180deg, #ffffff 0%, #f8f6f1 100%);
  border-bottom: 1px solid var(--border);
  padding: 12px 16px;
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap
}

.btn {
  border: 1px solid var(--border);
  background: var(--panel);
  border-radius: 10px;
  padding: 8px 12px;
  cursor: pointer;
  color: var(--text)
}

.input {
  flex: 1 1 260px;
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 10px 12px;
  background: var(--panel)
}

.label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--muted);
  font-size: 13px
}

.num {
  min-width: 24px;
  text-align: right;
  color: var(--muted)
}

.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 18px 16px 36px
}

.cols {
  display: grid;
  grid-template-columns:repeat(3, minmax(0, 1fr));
  gap: 14px
}

.col {
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 12px;
  background: var(--panel)
}

.name {
  font-weight: 650
}

.file {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 10px;
  word-break: break-all
}

.preview {
  line-height: 1.35;
  min-height: 3em
}

.hint {
  color: var(--muted)
}

@media (max-width: 1000px) {
  .cols {
    grid-template-columns:1fr
  }
}
</style>
