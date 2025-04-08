<template>
  <div class="problem-detail-container">
    <n-card v-if="problem">
      <template #header>
        <div class="problem-header">
          <h1>{{ problem.title }}</h1>
          <div class="problem-tags">
            <n-tag
              v-for="tag in problem.tags"
              :key="tag"
              type="info"
              size="small"
              style="margin-right: 6px"
            >
              {{ tag }}
            </n-tag>
          </div>
          <div class="problem-meta">
            <n-tag :type="difficultyType">{{ difficultyText }}</n-tag>
            <span class="stats">通过率: {{ acceptedRate }}</span>
          </div>
        </div>
      </template>

      <n-tabs type="line" animated>
        <n-tab-pane name="problem" tab="题目描述">
          <!-- 题目描述 -->
          <div v-html="problem.content"></div>

          <!-- 例子 -->
          <div class="case-container" v-if="problem.judgeCaseList && problem.judgeCaseList.length > 0">
            <h3>示例</h3>
            <div v-for="(caseItem, index) in problem.judgeCaseList" :key="index" class="case-item">
              <h4>示例 {{ index + 1 }}</h4>
              <div class="case-content">
                <div>
                  <strong>输入:</strong>
                  <pre>{{ caseItem.input }}</pre>
                </div>
                <div>
                  <strong>输出:</strong>
                  <pre>{{ caseItem.output }}</pre>
                </div>
              </div>
            </div>
          </div>
        </n-tab-pane>

        <n-tab-pane name="submit" tab="提交代码">
          <div class="code-editor-container">
            <h3>代码编辑器</h3>
            <!-- 这里可以集成代码编辑器组件 -->
            <div class="actions">
              <n-select
                v-model:value="language"
                :options="languageOptions"
                style="width: 150px"
              />
              <n-button type="primary" @click="handleSubmit">提交</n-button>
            </div>
            <div class="editor-placeholder">
              代码编辑器区域 (集成实际编辑器组件)
            </div>
          </div>
        </n-tab-pane>

        <n-tab-pane name="solutions" tab="题解">
          <div class="solutions-container">
            <p>该功能正在开发中...</p>
          </div>
        </n-tab-pane>
      </n-tabs>
    </n-card>
    
    <n-spin v-else size="large" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { 
  NCard, 
  NTag, 
  NTabs, 
  NTabPane, 
  NSelect, 
  NButton,
  NSpin
} from 'naive-ui'
import type { SelectOption } from 'naive-ui'
import { problemApi } from '@/api/problem'

// 路由
const route = useRoute()
const problemId = computed(() => Number(route.params.id))

// 题目数据
const problem = ref<API.Problem.ProblemVO | null>(null)
const loading = ref(true)

// 代码相关
const language = ref('java')
const languageOptions: SelectOption[] = [
  { label: 'Java', value: 'java' },
  { label: 'C++', value: 'cpp' },
  { label: 'Python', value: 'python' },
  { label: 'JavaScript', value: 'javascript' }
]

// 计算属性
const difficultyType = computed(() => {
  if (!problem.value) return 'default'
  const map: Record<string, string> = {
    'EASY': 'success',
    'MEDIUM': 'warning',
    'HARD': 'error'
  }
  return map[problem.value.difficulty] || 'default'
})

const difficultyText = computed(() => {
  if (!problem.value) return ''
  const map: Record<string, string> = {
    'EASY': '简单',
    'MEDIUM': '中等',
    'HARD': '困难'
  }
  return map[problem.value.difficulty] || problem.value.difficulty
})

const acceptedRate = computed(() => {
  if (!problem.value) return '0%'
  const { submitNum, acceptedNum } = problem.value
  return submitNum > 0 
    ? `${((acceptedNum / submitNum) * 100).toFixed(1)}%` 
    : '0%'
})

// 获取题目详情
const fetchProblemDetail = async () => {
  loading.value = true
  try {
    const res = await problemApi.getProblemVoByIdApi(problemId.value)
    if (res.data) {
      problem.value = res.data
    }
  } catch (error) {
    console.error('获取题目详情失败:', error)
  } finally {
    loading.value = false
  }
}

// 提交代码
const handleSubmit = () => {
  // 实现代码提交逻辑
  console.log('提交代码', language.value)
}

// 初始化
onMounted(() => {
  fetchProblemDetail()
})
</script>

<style scoped>
.problem-detail-container {
  padding: 20px;
}

.problem-header {
  margin-bottom: 16px;
}

.problem-header h1 {
  margin-bottom: 12px;
}

.problem-tags {
  margin-bottom: 12px;
}

.problem-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stats {
  color: #666;
}

.case-container {
  margin-top: 24px;
}

.case-item {
  margin-bottom: 16px;
  padding: 12px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.case-content {
  font-family: monospace;
}

pre {
  background-color: #f3f3f3;
  padding: 8px;
  border-radius: 4px;
  overflow-x: auto;
}

.code-editor-container {
  margin-top: 16px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.editor-placeholder {
  height: 400px;
  background-color: #f3f3f3;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-style: italic;
  color: #666;
}

.solutions-container {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style> 