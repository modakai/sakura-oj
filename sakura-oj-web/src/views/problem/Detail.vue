<template>
  <div class="problem-detail-layout">
    <a-spin :loading="loading" tip="加载中..." style="width: 100%; height: 100%;">
      <a-split
        v-if="problem"
        class="problem-split"
        :style="{ height: splitHeight }"
        min="300px"
        max="0.75"
        v-model:size="splitSize"
      >

        <template #first>
          <div class="left-pane">
            <a-tabs default-active-key="problem" type="line" class="problem-tabs">
              <a-tab-pane key="problem">
                <template #title><icon-file /> 题目描述</template>
                <div class="tab-content">
                  <div class="problem-header">
                    <h1>{{ problem.id }}. {{ problem.title }}</h1>
                    <div class="problem-meta">
                      <a-tag :color="difficultyColor">{{ difficultyText }}</a-tag>
                      <span class="stats">通过率: {{ acceptedRate }}</span>
                      <!-- 可以添加点赞/收藏等 -->
                    </div>
                    <div class="problem-tags">
                      <a-tag
                        v-for="tag in problem.tagsList"
                        :key="tag.id"
                        color="blue"
                        size="small"
                      >
                        {{ tag.name }}
                      </a-tag>
                    </div>
                  </div>
                  
                  <a-divider margin="0" />

                  <div class="problem-description">
                    <MarkdownViewer :value="problem.content" />
                  </div>

                  <div class="case-container" v-if="problem.judgeCaseList && problem.judgeCaseList.length > 0">
                    <h3>示例</h3>
                    <div v-for="(caseItem, index) in problem.judgeCaseList" :key="index" class="case-item">
                      <h4>示例 {{ index + 1 }}</h4>
                      <div class="case-content">
                        <div class="case-input">
                          <strong>输入:</strong>
                          <pre>{{ caseItem.input }}</pre>
                        </div>
                        <div class="case-output">
                          <strong>输出:</strong>
                          <pre>{{ caseItem.output }}</pre>
                        </div>
                      </div>
                      <!-- 可以添加复制按钮 -->
                    </div>
                  </div>
                  
                  <!-- 可以添加提示部分 -->
                </div>
              </a-tab-pane>

              <a-tab-pane key="solutions">
                 <template #title><icon-book /> 题解</template>
                <div class="tab-content solutions-container">
                  <p>该功能正在开发中...</p>
                </div>
              </a-tab-pane>
              
              <a-tab-pane key="submissions">
                <template #title><icon-history /> 提交记录</template>
                 <div class="tab-content submissions-container">
                  <p>该功能正在开发中...</p>
                </div>
              </a-tab-pane>
            </a-tabs>
          </div>
        </template>

        <template #second>
          <div class="right-pane">
            <CodeEditor
              ref="codeEditorRef"
              v-model="editorCode"
              :language="selectedLanguage"
              :height="editorHeight"
              :options="{ minimap: { enabled: false } }" 
              @language-change="handleLanguageChange"
            />
            <div class="editor-footer">
              <a-button @click="runCode" disabled>
                <template #icon><icon-play-arrow /></template>运行
              </a-button>
              <a-button type="primary" @click="submitCode" :loading="submitting" :disabled="submitting">
                 <template #icon><icon-check /></template>提交
              </a-button>
            </div>
            <!-- 运行/提交结果显示区域 -->
            <div class="result-area">
              <a-spin :loading="judging">
                <!-- <template #icon><icon-loading /></template> -->
                <template #element>
                  <p v-if="judgingMessage">{{ judgingMessage }}</p>
                  <p v-else>{{ judging ? '正在判题中...' : '提交代码后，结果将显示在此处...' }}</p>
                </template>
              </a-spin>
            </div>
          </div>
        </template>
      </a-split>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { useEditorStore } from '@/stores/editor.ts'
import { getProblemVoByIdApi } from '@/api/problem/problem'
import CodeEditor from '@/components/CodeEditor.vue'
import MarkdownViewer from '@/components/MarkdownViewer.vue'
// import type { ProblemVO } from '@/api/problem/typing' // Remove or comment out this line
import { 
  IconFile,
  IconBook,
  IconHistory,
  IconPlayArrow,
  IconCheck,
  IconLoading
} from '@arco-design/web-vue/es/icon'
import { problemSubmitApi } from '@/api/problem/submit'
import { Message } from '@arco-design/web-vue'


// -------- 路由和状态 --------
const route = useRoute()
const problemId = computed(() => Number(route.params.id))
const problem = ref<API.ProblemVO | null>(null) // Use API.ProblemVO directly
const loading = ref(true)
const editorCode = ref('') // 编辑器中的代码
const editorStore = useEditorStore()
const selectedLanguage = ref(editorStore.selectedLanguage) // 使用存储的语言
const codeEditorRef = ref<InstanceType<typeof CodeEditor> | null>(null)
const submitting = ref(false) // 是否正在提交代码
const judging = ref(false) // 是否正在判题
const judgingMessage = ref() // 判题提示信息
let submitTimer: number | null = null // 防抖定时器

// -------- 布局相关 --------
const splitSize = ref(0.5) // 分割面板比例
const splitHeight = ref('100%') // 使用100%而非固定高度
const editorHeight = ref(400) // 编辑器初始高度

const calculateHeights = () => {
  nextTick(() => {
    // 动态计算编辑器高度
    const rightPaneElement = document.querySelector('.right-pane')
    if (rightPaneElement) {
      const rightPanePaddingTop = parseFloat(getComputedStyle(rightPaneElement).paddingTop) || 0;
      const rightPanePaddingBottom = parseFloat(getComputedStyle(rightPaneElement).paddingBottom) || 0;
      const editorFooterElement = document.querySelector('.editor-footer')
      const resultAreaElement = document.querySelector('.result-area')
      const editorFooterHeight = editorFooterElement?.clientHeight || 60
      const resultAreaHeight = resultAreaElement?.clientHeight || 100
      const rightPaneHeight = rightPaneElement.clientHeight;
      
      const calculatedHeight = rightPaneHeight - rightPanePaddingTop - rightPanePaddingBottom - editorFooterHeight - resultAreaHeight - 10 // 减去一些边距
      editorHeight.value = Math.max(200, calculatedHeight) // 最小高度200px
    }
  });
}

// -------- 计算属性 --------
const difficultyColor = computed(() => {
  if (!problem.value) return 'blue'
  const map: Record<string, string> = {
    EASY: 'green',
    MEDIUM: 'orange',
    HARD: 'red',
  }
  return map[problem.value.difficulty] || 'blue'
})

const difficultyText = computed(() => {
  if (!problem.value) return ''
  const map: Record<string, string> = {
    EASY: '简单',
    MEDIUM: '中等',
    HARD: '困难',
  }
  return map[problem.value.difficulty] || problem.value.difficulty
})

const acceptedRate = computed(() => {
  if (!problem.value || !problem.value.submitNum) return '0.0%'
  const { submitNum, acceptedNum } = problem.value
  return submitNum > 0
    ? `${((acceptedNum / submitNum) * 100).toFixed(1)}%`
    : '0.0%'
})

// -------- API 调用 --------
const fetchProblemDetail = async () => {
  loading.value = true
  try {
    const res = await getProblemVoByIdApi(problemId.value)
    if (res.code === 0 && res.data) {
      problem.value = res.data
      // TODO: 根据用户上次提交记录或默认设置初始化 editorCode 和 selectedLanguage
      editorCode.value = ``
    } else {
      console.error('获取题目详情失败:', res.message)
      // 可以添加错误提示
    }
  } catch (error: any) {
    console.error('获取题目详情异常:', error)
    Message.error(error.message || '获取题目详情异常')
  } finally {
    loading.value = false
  }
}

// -------- 事件处理 --------
const handleLanguageChange = (language: string) => {
  selectedLanguage.value = language
  // 可以在这里加载不同语言的模板代码
  console.log('Language changed to:', language)
}

// 添加防抖功能
const debounce = (fn: Function, delay: number) => {
  return (...args: any[]) => {
    if (submitTimer) clearTimeout(submitTimer)
    submitTimer = window.setTimeout(() => {
      fn(...args)
    }, delay)
  }
}

// 提交代码实现
const submitCode = debounce(async () => {
  if (submitting.value) return // 防止重复提交
  
  submitting.value = true
  judging.value = true
  judgingMessage.value = '正在提交代码...'
  
  try {
    // 提交代码
    const res = await problemSubmitApi({
      language: selectedLanguage.value, 
      code: editorCode.value, 
      problemId: problemId.value
    } as API.Problem.ProblemSubmitRequest)
    
    judgingMessage.value = '代码已提交，正在判题中...'
    
    // 当前提交记录的id
    const submitId = res.data
    
    // 这里可以添加轮询判题结果的逻辑，或等待后端推送结果
    // TODO: 实现轮询或WebSocket接收判题结果
    
    Message.success('提交成功')
  } catch (error: any) {
    judging.value = false
    Message.error(error.message || "提交失败")
  } finally {
    submitting.value = false
    // 注意：judging状态需要等到真正获取到判题结果后才能设为false
    // 这里暂时模拟2秒后结束判题
    setTimeout(() => {
      judging.value = false
      judgingMessage.value = ''
    }, 2000)
  }
}, 500) // 500ms防抖

const runCode = () => {
  // 功能暂未实现，按钮已禁用
  console.log('运行代码功能待实现')
}

// -------- 生命周期钩子 --------
onMounted(() => {
  fetchProblemDetail()
  calculateHeights() // Initial calculation
  window.addEventListener('resize', calculateHeights)
})

onUnmounted(() => {
  window.removeEventListener('resize', calculateHeights)
})
</script>

<style scoped>
.problem-detail-layout {
  height: 100%;  /* 修改为100%而不是固定高度 */
  overflow: hidden;
  background-color: var(--color-bg-1);
}

.problem-split {
  height: 100%;  /* 修改为100%而不是固定高度 */
  border: none; /* 移除默认边框 */
  min-height: 760px;
}

:deep(.arco-split-trigger-vertical) {
  height: auto;
}

.left-pane, .right-pane {
  height: 100%;
  overflow: hidden; /* 父级隐藏溢出 */
  display: flex;
  flex-direction: column;
  background-color: var(--color-bg-1);
}

.left-pane {
  padding: 0;
}

.right-pane {
  padding: 12px 16px;
}

.problem-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--color-border-2); /* 分割线 */
}

.problem-tabs :deep(.arco-tabs-nav) {
    padding: 0 16px;
}

.problem-tabs :deep(.arco-tabs-content) {
  flex-grow: 1; /* 占据剩余空间 */
  overflow: hidden; /* 父级隐藏 */
  padding: 0; /* 移除内边距 */
}

.tab-content {
  padding: 16px 20px;
  height: 100%;
  overflow-y: auto; /* 内部滚动 */
}

.problem-header {
  margin-bottom: 16px;
}

.problem-header h1 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--color-text-1);
}

.problem-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.stats {
  font-size: 13px;
  color: var(--color-text-3);
}

.problem-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.problem-description {
  padding: 12px 0;
  line-height: 1.7;
  color: var(--color-text-1);
  font-size: 14px;
}

/* 确保v-html渲染的内容样式正确 */
.problem-description :deep(p) {
  margin-bottom: 1em;
}

.problem-description :deep(pre) {
  background-color: var(--color-fill-2);
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 1em 0;
  font-family: 'Fira Code', monospace;
  font-size: 13px;
}

.problem-description :deep(code) {
  font-family: 'Fira Code', monospace;
  background-color: var(--color-fill-3);
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-size: 0.9em;
}

.problem-description :deep(strong) {
  font-weight: 600;
}

.case-container {
  margin-top: 20px;
}

.case-container h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: var(--color-text-1);
}

.case-item {
  margin-bottom: 16px;
  background-color: var(--color-fill-1);
  border: 1px solid var(--color-border);
  border-radius: 4px;
  padding: 16px;
}

.case-item h4 {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  color: var(--color-text-1);
}

.case-content {
  font-family: 'Fira Code', monospace;
  font-size: 13px;
}

.case-input strong,
.case-output strong {
  display: block;
  margin-bottom: 4px;
  color: var(--color-text-2);
  font-weight: 500;
}

.case-content pre {
  background-color: var(--color-fill-2);
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 0;
  line-height: 1.5;
}

.editor-footer {
  padding: 10px 0;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  border-top: 1px solid var(--color-border);
  margin-top: 8px;
}

.result-area {
  margin-top: 10px;
  padding: 12px;
  background-color: var(--color-fill-1);
  border-radius: 4px;
  min-height: 80px; /* 预留高度 */
  color: var(--color-text-3);
  font-size: 13px;
  flex-shrink: 0; /* 防止结果区域被压缩 */
  display: flex;
  align-items: center;
  justify-content: center;
}

.solutions-container,
.submissions-container {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-3);
}

:deep(.arco-tabs-nav-type-line .arco-tabs-tab) {
    margin: 0 16px;
    padding: 10px 0;
}

:deep(.arco-tabs-nav-type-line .arco-tabs-tab-title) {
  font-size: 14px;
}

:deep(.arco-tabs-content) {
    padding-top: 0 !important;
}

:deep(.arco-tabs-pane) {
  height: 100%;
  overflow: hidden; /* 防止pane溢出 */
}

/* Webkit 浏览器滚动条样式 */
.tab-content::-webkit-scrollbar {
  width: 6px;
}

.tab-content::-webkit-scrollbar-track {
  background: transparent;
}

.tab-content::-webkit-scrollbar-thumb {
  background-color: var(--color-fill-4);
  border-radius: 3px;
}

.tab-content::-webkit-scrollbar-thumb:hover {
  background-color: var(--color-text-4);
}
</style> 