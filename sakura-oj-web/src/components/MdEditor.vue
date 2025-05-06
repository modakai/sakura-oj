<template>
  <BytemdEditor :value="value" :plugins="plugins" @change="onChange" :locale="zhHans" />
</template>

<script setup lang="ts">
import gfm from '@bytemd/plugin-gfm'
import highlight from '@bytemd/plugin-highlight'
import math from '@bytemd/plugin-math'
import type { Editor, Viewer } from '@bytemd/vue-next'
import { Editor as BytemdEditor } from '@bytemd/vue-next'
import { withDefaults, defineProps } from 'vue'
import zhHans from 'bytemd/lib/locales/zh_Hans.json';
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
  onChange: (v: string) => void
}
withDefaults(defineProps<Props>(), {
  value: '',
  onChange: () => {}
})

</script>

