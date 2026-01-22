<script setup lang="ts">
const props = defineProps<{
  total: number
  page: number
  size: number
}>()

const emit = defineEmits<{
  (e: 'update:page', v: number): void
}>()

const pageCount = Math.max(1, Math.ceil(props.total / props.size))

function prev() {
  emit('update:page', Math.max(0, props.page - 1))
}
function next() {
  emit('update:page', Math.min(pageCount - 1, props.page + 1))
}
</script>

<template>
  <div class="pager">
    <button class="btn" :disabled="page <= 0" @click="prev">Prev</button>
    <div class="info">
      Page <b>{{ page + 1 }}</b> / {{ pageCount }} · Total {{ total }}
    </div>
    <button class="btn" :disabled="page >= pageCount - 1" @click="next">Next</button>
  </div>
</template>

<style scoped>
.pager{display:flex;align-items:center;justify-content:center;gap:12px;padding:14px}
.btn{border:1px solid #ddd;background:#fff;border-radius:10px;padding:8px 12px;cursor:pointer}
.btn:disabled{opacity:.5;cursor:not-allowed}
.info{color:#555}
</style>
