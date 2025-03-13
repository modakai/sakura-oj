<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <a-config-provider id="app" :theme="{
    'primary-6': '#ff6699',
    'primary-5': '#ff6699',
    'primary-4': '#ff8cb8',
    'primary-3': '#ffb8d2',
    'primary-2': '#ffe0eb',
    'primary-1': '#fff0f6',
    'primary-7': '#d6336c',
    'primary-8': '#b01355',
    'primary-9': '#8c0a40',
    'primary-10': '#6b0831'
  }">
    <BasicLayout />
  </a-config-provider>
</template>

<style scoped></style>
