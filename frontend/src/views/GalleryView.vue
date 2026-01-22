<script setup lang="ts">
import {computed, onBeforeUnmount, onMounted, ref, watch} from 'vue'
import TopBar from '@/components/TopBar.vue'
import FontCard from '@/components/FontCard.vue'
import FontRowCard from '@/components/FontRowCard.vue'
import {fetchFonts, type FontItem} from '@/api/fonts'
import {debounce} from '@/utils/debounce'
import {loadFavorites, toggleFavorite} from '@/utils/favorites'
import {RecycleScroller} from 'vue-virtual-scroller'

const q = ref('')
const onlyFav = ref(false)
const layout = ref<'grid' | 'row'>('grid')
const isRow = computed(() => layout.value === 'row')
const previewInput = ref('')
const previewInputRef = ref<HTMLInputElement | null>(null)
const previewText = ref('')
const showPresets = ref(false)

const previewPresets = [
  '字体预览',
  '中文效果预览',
  'AaBbCc 123456',
  '行楷墨韵，字字生辉',
]

const page = ref(0)
const size = ref(60)

const total = ref(0)
const items = ref<FontItem[]>([])
const loading = ref(false)
const loadingMore = ref(false)
const exhausted = ref(false)
const error = ref<string | null>(null)

const favorites = ref(loadFavorites())

const columns = ref(3)
const gridItemSize = 286
const rowItemSize = 186
const itemClass = computed(() => (layout.value === 'row' ? 'row-item' : 'grid-item'))

const filteredItems = computed(() => {
  if (!onlyFav.value) return items.value
  return items.value.filter(it => favorites.value.has(it.id))
})

function updateColumns() {
  if (layout.value === 'row') {
    columns.value = 1
    return
  }
  columns.value = 5
}

async function loadNext() {
  if (loading.value || loadingMore.value || exhausted.value) return

  const isFirst = page.value === 0 && items.value.length === 0
  if (isFirst) loading.value = true
  else loadingMore.value = true

  error.value = null
  try {
    const data = await fetchFonts({
      page: page.value,
      size: size.value,
      q: q.value.trim() || undefined,
    })
    total.value = data.total
    items.value = page.value === 0 ? data.items : items.value.concat(data.items)
    page.value += 1
    if (data.items.length === 0 || items.value.length >= data.total) exhausted.value = true
  } catch (e: any) {
    error.value = e?.message || 'Load failed'
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function resetAndLoad() {
  page.value = 0
  total.value = 0
  items.value = []
  exhausted.value = false
  window.scrollTo({top: 0})
  loadNext()
}

const onSearch = debounce(() => {
  resetAndLoad()
}, 300)

function onQueryChange(v: string) {
  q.value = v
  onSearch()
}

function onOnlyFavChange(v: boolean) {
  onlyFav.value = v
}

function onScrollerUpdate(_start: number, _end: number, _vStart: number, vEnd: number) {
  if (exhausted.value || loadingMore.value) return
  const threshold = columns.value * 6
  if (vEnd >= filteredItems.value.length - threshold) loadNext()
}

function onToggleFav(id: string) {
  favorites.value = toggleFavorite(favorites.value, id)
}

function fileStem(fileName: string) {
  return fileName.replace(/\.[^.]+$/, '')
}

function applyPreview() {
  previewText.value = previewInput.value.trim()
  layout.value = 'row'
}

function onPresetFocus() {
  showPresets.value = true
}

function onPresetBlur() {
  showPresets.value = false
}

function pickPreset(text: string) {
  previewInput.value = text
  applyPreview()
  showPresets.value = false
  previewInputRef.value?.blur()
}

onMounted(() => {
  updateColumns()
  window.addEventListener('resize', updateColumns)
  loadNext()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateColumns)
})

watch(layout, () => updateColumns())
</script>

<template>
  <div class="page">
    <TopBar
        :q="q"
        :onlyFav="onlyFav"
        @update:q="onQueryChange"
        @update:onlyFav="onOnlyFavChange"
    />

    <div class="content" :class="{ wide: layout === 'row', grid: layout === 'grid' }">
      <div v-if="error" class="err">{{ error }}</div>
      <div v-if="loading" class="hint">Loading...</div>
      <div class="count-row">
        <div class="count">共 {{ total }} 款字体</div>
        <div class="count-actions">
          <div class="layout-toggle">
            <button
              type="button"
              class="layout-btn"
              :class="{ active: layout === 'grid' }"
              @click="layout = 'grid'"
              aria-label="Grid layout"
            >
              <svg class="layout-icon" viewBox="0 0 24 24" aria-hidden="true">
                <rect x="4" y="4" width="7" height="7" rx="1" />
                <rect x="13" y="4" width="7" height="7" rx="1" />
                <rect x="4" y="13" width="7" height="7" rx="1" />
                <rect x="13" y="13" width="7" height="7" rx="1" />
              </svg>
            </button>
            <button
              type="button"
              class="layout-btn"
              :class="{ active: layout === 'row' }"
              @click="layout = 'row'"
              aria-label="Row layout"
            >
              <svg class="layout-icon" viewBox="0 0 24 24" aria-hidden="true">
                <circle cx="5.5" cy="6" r="1.5" />
                <rect x="9" y="5" width="11" height="2" rx="1" />
                <circle cx="5.5" cy="12" r="1.5" />
                <rect x="9" y="11" width="11" height="2" rx="1" />
                <circle cx="5.5" cy="18" r="1.5" />
                <rect x="9" y="17" width="11" height="2" rx="1" />
              </svg>
            </button>
          </div>
          <input
            class="preview-input"
            v-model="previewInput"
            ref="previewInputRef"
            placeholder="输入文字查看字体效果"
            @keydown.enter="applyPreview"
            @focus="onPresetFocus"
            @blur="onPresetBlur"
          />
          <div v-if="showPresets" class="preset-list">
            <button
              v-for="text in previewPresets"
              :key="text"
              type="button"
              class="preset-item"
              @mousedown.prevent="pickPreset(text)"
            >
              {{ text }}
            </button>
          </div>
          <button class="preview-btn" type="button" @click="applyPreview">
            预览
          </button>
        </div>
      </div>

      <RecycleScroller
        v-if="!isRow"
        class="scroller"
        :items="filteredItems"
        :item-size="gridItemSize"
        :grid-items="columns"
        key-field="id"
        page-mode
        :emit-update="true"
        :item-class="itemClass"
        @update="onScrollerUpdate"
      >
        <template #default="{ item }">
          <FontCard
              :font="item"
              :primaryText="item.family"
              :secondaryText="fileStem(item.fileName)"
              :isFav="favorites.has(item.id)"
              @toggle-fav="onToggleFav"
          />
        </template>

        <template #after>
          <div class="list-footer">
            <div v-if="loadingMore" class="hint">Loading more...</div>
          </div>
        </template>
      </RecycleScroller>

      <RecycleScroller
        v-else
        class="scroller"
        :items="filteredItems"
        :item-size="rowItemSize"
        key-field="id"
        page-mode
        :emit-update="true"
        :item-class="itemClass"
        :list-class="'row-list'"
        @update="onScrollerUpdate"
      >
        <template #default="{ item }">
          <FontRowCard
              :font="item"
              :primaryText="item.family"
              :secondaryText="fileStem(item.fileName)"
              :previewText="previewText"
              :isFav="favorites.has(item.id)"
              @toggle-fav="onToggleFav"
          />
        </template>

        <template #after>
          <div class="list-footer">
            <div v-if="loadingMore" class="hint">Loading more...</div>
          </div>
        </template>
      </RecycleScroller>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  color: var(--text)
}

.content {
  max-width: 1450px;
  margin: 0 auto;
  padding: 12px 16px 28px
}

.content.grid {
  max-width: 1600px
}

.content.wide {
  max-width: none;
  width: 100%;
  padding-left: 16px;
  padding-right: 16px
}

.scroller {
  min-height: 60vh;
  width: 100%
}

:deep(.grid-item) {
  box-sizing: border-box;
  padding: 3px 4px
}

:deep(.row-item) {
  box-sizing: border-box;
  padding: 3px 0;
  width: 100%
}

:deep(.vue-recycle-scroller__item-view) {
  width: 100%
}

:deep(.row-list) {
  width: 100%
}

.err {
  padding: 10px;
  border: 1px solid #efd0cc;
  background: #fff7f5;
  border-radius: 12px;
  color: #8a1f1f;
  margin-bottom: 12px
}

.count {
  color: var(--muted);
  font-size: 14px
}

.count-row {
  margin: 8px 0 6px;
  display: flex;
  align-items: center;
  justify-content: space-between
}

.count-actions {
  display: inline-flex;
  align-items: center;
  gap: 6px
}

.count-actions {
  position: relative
}

.layout-toggle {
  display: inline-flex;
  gap: 6px
}

.layout-btn {
  border: 0;
  background: transparent;
  color: var(--muted);
  padding: 0;
  cursor: pointer
}

.layout-icon {
  width: 22px;
  height: 22px;
  fill: currentColor;
  display: block;
  stroke: currentColor;
  stroke-width: 1.2
}

.layout-btn.active {
  color: #60AC74
}

.preview-input {
  border: 1px solid var(--border);
  border-radius: 999px;
  padding: 6px 12px;
  outline: none;
  background: #ffffff;
  min-width: 220px
}

.preview-btn {
  border: 1px solid #6ED796;
  background: #6ED796;
  color: #ffffff;
  border-radius: 999px;
  padding: 6px 14px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer
}

.preview-btn:hover {
  background: #7FE2A2;
  border-color: #7FE2A2
}

.preset-list {
  position: absolute;
  right: 62px;
  top: calc(100% + 6px);
  background: #ffffff;
  border: 1px solid var(--border);
  border-radius: 10px;
  padding: 6px;
  display: grid;
  gap: 6px;
  min-width: 240px;
  z-index: 5
}

.preset-item {
  border: 0;
  background: #f6f6f6;
  color: var(--text);
  border-radius: 8px;
  padding: 6px 8px;
  text-align: left;
  cursor: pointer
}

.preset-item:hover {
  background: #ececec
}

.hint {
  color: var(--muted);
  margin: 10px 0
}

.list-footer {
  padding: 6px 0 12px
}

@media (max-width: 900px) {
  .grid-item {
    padding: 6px 0
  }
}
</style>
