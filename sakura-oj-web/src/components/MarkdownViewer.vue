<template>
  <div class="markdown-viewer-container">
    <BytemdViewer :value="value" :plugins="plugins" />
  </div>
</template>

<script setup lang="ts">
import gfm from '@bytemd/plugin-gfm'
import highlight from '@bytemd/plugin-highlight' 
import math from '@bytemd/plugin-math'
import type { Editor, Viewer } from '@bytemd/vue-next'
import { Viewer as BytemdViewer } from '@bytemd/vue-next'
import { withDefaults, defineProps } from 'vue'
import 'bytemd/dist/index.css'
import 'highlight.js/styles/github.css'
import 'katex/dist/katex.css'
import '@/assets/styles/md_editor.css'

const plugins = [
  gfm(),
  highlight(),
  math(),
  // Add more plugins here
]

interface Props {
  value: string
}

const props = withDefaults(defineProps<Props>(), {
  value: ''
})
</script>

<style scoped>
.markdown-viewer-container {
  width: 100%;
  font-size: 14px;
  line-height: 1.6;
}

.markdown-viewer-container :deep(.bytemd-viewer) {
  border: none;
  padding: 0;
}

.markdown-viewer-container :deep(.markdown-body) {
  padding: 0;
  background-color: transparent;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

.markdown-viewer-container :deep(pre) {
  background-color: var(--color-fill-2);
  border-radius: 4px;
}

.markdown-viewer-container :deep(blockquote) {
  border-left: 4px solid var(--color-border-3);
  padding-left: 16px;
  margin-left: 0;
  color: var(--color-text-3);
}

.markdown-viewer-container :deep(img) {
  max-width: 100%;
  height: auto;
}

.markdown-viewer-container :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 12px 0;
}

.markdown-viewer-container :deep(table th),
.markdown-viewer-container :deep(table td) {
  border: 1px solid var(--color-border);
  padding: 8px;
}

.markdown-viewer-container :deep(table tr:nth-child(even)) {
  background-color: var(--color-fill-1);
}

.markdown-viewer-container :deep(table th) {
  background-color: var(--color-fill-2);
  text-align: left;
}

.markdown-viewer-container :deep(a) {
  color: var(--color-primary);
}

.markdown-viewer-container :deep(code:not([class*="language-"])) {
  background-color: var(--color-fill-2);
  padding: 2px 6px;
  border-radius: 3px;
  font-family: monospace;
  font-size: 0.9em;
}
</style> 