<template>
  <div class="code-editor-wrapper">
    <div class="code-editor-header" v-if="showHeader">
      <div class="code-editor-language">
        <a-select v-model="currentLanguage" :style="{ width: '120px' }">
          <a-option v-for="lang in languages" :key="lang.value" :value="lang.value">
            {{ lang.label }}
          </a-option>
        </a-select>
      </div>
      
      <div class="code-editor-actions">
        <a-space>
          <a-select v-model="currentTheme" :style="{ width: '120px' }">
            <a-option v-for="theme in themes" :key="theme.value" :value="theme.value">
              {{ theme.label }}
            </a-option>
          </a-select>
          <a-tooltip content="格式化代码">
            <a-button type="text" size="small" @click="formatCode">
              <icon-format-horizontal />
            </a-button>
          </a-tooltip>
          <a-tooltip :content="readOnly ? '只读模式' : '编辑模式'">
            <a-button type="text" size="small" @click="toggleReadOnly">
              <icon-eye v-if="readOnly" />
              <icon-edit v-else />
            </a-button>
          </a-tooltip>
          <a-tooltip content="复制代码">
            <a-button type="text" size="small" @click="copyCode">
              <icon-copy />
            </a-button>
          </a-tooltip>
        </a-space>
      </div>
    </div>
    
    <div class="code-editor-content" :style="{ height: `${height}px` }">
      <MonacoEditor
        v-model="code"
        :language="currentLanguage"
        :theme="monacoTheme"
        :readOnly="readOnly"
        :options="editorOptions"
        @editorDidMount="handleEditorMounted"
        @change="handleChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import MonacoEditor from './MonacoEditor.vue'
import type * as Monaco from 'monaco-editor'
import { Message } from '@arco-design/web-vue'

interface LanguageOption {
  label: string
  value: string
}

interface ThemeOption {
  label: string
  value: 'vs' | 'vs-dark' | 'hc-black' | 'hc-light'
}

// 预定义的语言选项
const languages: LanguageOption[] = [
  { label: 'JavaScript', value: 'javascript' },
  { label: 'TypeScript', value: 'typescript' },
  { label: 'Python', value: 'python' },
  { label: 'Java', value: 'java' },
  { label: 'C++', value: 'cpp' },
  { label: 'C#', value: 'csharp' },
  { label: 'Go', value: 'go' },
  { label: 'Rust', value: 'rust' },
  { label: 'Ruby', value: 'ruby' },
  { label: 'PHP', value: 'php' },
  { label: 'SQL', value: 'sql' },
  { label: 'Shell', value: 'shell' },
  { label: 'Markdown', value: 'markdown' }
]

// 预定义的主题选项
const themes: ThemeOption[] = [
  { label: '浅色', value: 'vs' },
  { label: '深色', value: 'vs-dark' }
]

interface Props {
  modelValue: string // v-model值
  language?: string // 初始语言
  theme?: 'vs' | 'vs-dark' | 'hc-black' | 'hc-light' // 初始主题
  height?: number // 编辑器高度
  readOnly?: boolean // 是否只读
  showHeader?: boolean // 是否显示头部工具栏
  options?: Partial<Monaco.editor.IStandaloneEditorConstructionOptions> // 编辑器选项
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  language: 'javascript',
  theme: 'vs-dark',
  height: 400,
  readOnly: false,
  showHeader: true,
  options: () => ({})
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'change', value: string): void
  (e: 'language-change', language: string): void
}>()

// 内部状态
const code = ref(props.modelValue)
const currentLanguage = ref(props.language)
const currentTheme = ref<'vs' | 'vs-dark' | 'hc-black' | 'hc-light'>(props.theme)
const readOnly = ref(props.readOnly)
const editorInstance = ref<Monaco.editor.IStandaloneCodeEditor | null>(null)

// 编辑器主题计算属性
const monacoTheme = computed(() => {
  return currentTheme.value as 'vs' | 'vs-dark' | 'hc-black' | 'hc-light'
})

// 编辑器选项
const editorOptions = computed(() => ({
  fontSize: 14,
  minimap: { enabled: true },
  lineNumbers: 'on' as 'on' | 'off' | 'relative' | ((lineNumber: number) => string),
  scrollBeyondLastLine: false,
  wordWrap: 'on' as 'on' | 'off' | 'wordWrapColumn' | 'bounded',
  automaticLayout: true,
  ...props.options
}))

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  if (newValue !== code.value) {
    code.value = newValue
  }
})

watch(() => props.language, (newValue) => {
  currentLanguage.value = newValue
})

watch(() => props.theme, (newValue) => {
  currentTheme.value = newValue
})

watch(() => props.readOnly, (newValue) => {
  readOnly.value = newValue
})

// 监听内部状态变化
watch(code, (newValue) => {
  emit('update:modelValue', newValue)
})

watch(currentLanguage, (newValue) => {
  emit('language-change', newValue)
})

// 处理编辑器挂载
const handleEditorMounted = (editor: Monaco.editor.IStandaloneCodeEditor) => {
  editorInstance.value = editor
}

// 处理内容变化
const handleChange = (value: string) => {
  emit('change', value)
}

// 格式化代码
const formatCode = () => {
  if (editorInstance.value) {
    editorInstance.value.getAction('editor.action.formatDocument')?.run()
    Message.success('代码格式化完成')
  }
}

// 切换只读模式
const toggleReadOnly = () => {
  readOnly.value = !readOnly.value
  if (editorInstance.value) {
    editorInstance.value.updateOptions({ readOnly: readOnly.value })
  }
}

// 复制代码
const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(code.value)
    Message.success('代码已复制到剪贴板')
  } catch (error) {
    Message.error('复制失败，请手动复制')
    console.error('复制失败:', error)
  }
}

// 暴露公共方法
defineExpose({
  formatCode,
  getEditor: () => editorInstance.value,
  getValue: () => code.value,
  setValue: (value: string) => {
    code.value = value
  }
})
</script>

<style scoped>
.code-editor-wrapper {
  border: 1px solid var(--color-border, #e5e6eb);
  border-radius: 4px;
  overflow: hidden;
  background-color: var(--color-bg-2, #fff);
}

.code-editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid var(--color-border, #e5e6eb);
  background-color: var(--color-bg-2, #fff);
}

.code-editor-content {
  width: 100%;
}
</style> 