<script setup lang="ts">
const props = defineProps<{
  q: string
  onlyFav: boolean
}>()

const emit = defineEmits<{
  (e: 'update:q', v: string): void
  (e: 'update:onlyFav', v: boolean): void
}>()
</script>

<template>
  <div class="topbar">
    <div class="title">
      <div class="name">Font Gallery</div>
      <div class="sub">Preview, filter fonts</div>
    </div>

    <div class="controls">
      <input
          class="input"
          :value="q"
          placeholder="搜索字体"
          @input="emit('update:q', ($event.target as HTMLInputElement).value)"
      />

      <label class="check">
        <input type="checkbox" :checked="onlyFav"
               @change="emit('update:onlyFav', ($event.target as HTMLInputElement).checked)"/>
        仅显示收藏
      </label>
    </div>
  </div>
</template>

<style scoped>
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 14px 16px;
  border-bottom: 1px solid var(--border);
  background: linear-gradient(180deg, #ffffff 0%, #f8f6f1 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px
}

.title {
  display: flex;
  flex-direction: column;
  gap: 4px
}

.name {
  font-size: 18px;
  font-weight: 650;
  letter-spacing: 0.2px
}

.sub {
  color: var(--muted);
  font-size: 13px
}

.controls {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  justify-content: flex-end
}

.label {
  font-size: 12px;
  color: var(--muted)
}

.input {
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 9px 11px;
  outline: none;
  background: var(--panel);
  flex: 1;
  min-width: 220px
}


.num {
  min-width: 24px;
  text-align: right;
  color: var(--muted)
}

.range {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  align-items: center
}

.check {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--muted)
}

@media (max-width: 900px) {
  .topbar {
    flex-wrap: wrap;
    align-items: flex-start
  }

  .input {
    min-width: 180px
  }
}
</style>
