<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 公告和最新动态数据
const announcements = ref([
  { id: 1, title: '系统更新通知：SakuraOJ v1.0正式上线', date: '2024-10-15' },
  { id: 2, title: '第一届SakuraOJ编程大赛即将开始', date: '2024-10-20' },
  { id: 3, title: '新增题目分类功能上线公告', date: '2024-10-25' }
])

// 热门题目数据
const hotProblems = ref([
  { id: 101, title: '两数之和', difficulty: 'easy', tags: ['数组', '哈希表'], acceptance: '75%' },
  { id: 102, title: '有效的括号', difficulty: 'easy', tags: ['栈', '字符串'], acceptance: '68%' },
  {
    id: 103,
    title: '合并两个有序链表',
    difficulty: 'easy',
    tags: ['链表', '递归'],
    acceptance: '72%'
  },
  {
    id: 104,
    title: '最长回文子串',
    difficulty: 'medium',
    tags: ['字符串', '动态规划'],
    acceptance: '46%'
  },
  {
    id: 105,
    title: '寻找两个正序数组的中位数',
    difficulty: 'hard',
    tags: ['数组', '二分查找', '分治'],
    acceptance: '35%'
  }
])

// 排行榜数据
const leaderboard = ref([
  { rank: 1, username: 'master_coder', solvedCount: 342, rating: 2156 },
  { rank: 2, username: 'algorithm_guru', solvedCount: 328, rating: 2089 },
  { rank: 3, username: 'code_ninja', solvedCount: 315, rating: 1998 },
  { rank: 4, username: 'byte_wizard', solvedCount: 301, rating: 1945 },
  { rank: 5, username: 'sakura_dev', solvedCount: 289, rating: 1923 }
])

// 提交日历数据
const submissionCalendarData = ref(generateSubmissionData())

// 生成模拟的提交数据
function generateSubmissionData() {
  const data = []
  const today = new Date()
  
  // 计算当前日期是一周中的第几天 (0-6, 0代表周日)
  const dayOfWeek = today.getDay()
  
  // 计算剩余位置数量（当前日期在本周的位置决定了右下角还剩几个位置）
  // 例如：如果今天是周二(2)，那么本周还剩周三到周六的位置，即4个位置
  const remainingPositions = 6 - dayOfWeek
  
  // 计算119个方块减去剩余位置，得到应该回溯的天数
  // 最多显示119个方块，但如果本周末尚未到来，则会少几个位置
  const daysToGoBack = 118 - remainingPositions - 1 // -1是因为要包含今天
  
  // 计算起始日期
  const startDate = new Date(today)
  startDate.setDate(today.getDate() - daysToGoBack)
  
  // 将开始日期调整到周日，确保左侧对齐
  const startDayOfWeek = startDate.getDay()
  if (startDayOfWeek !== 0) {
    startDate.setDate(startDate.getDate() - startDayOfWeek)
  }
  
  // 从起始日期开始生成数据，直到今天
  for (let d = new Date(startDate); d <= today; d.setDate(d.getDate() + 1)) {
    // 生成0-10之间的随机数，表示当天提交次数
    const count = Math.floor(Math.random() * 11)
    data.push({
      date: new Date(d).toISOString().split('T')[0], // 格式：YYYY-MM-DD
      count: count
    })
  }
  
  // 如果今天不是周六，则需要填充未来的空日期直到本周结束
  // 这样才能保证布局统一为17列，虽然未来的日期不会有数据
  if (dayOfWeek !== 6) {
    const futureDays = 6 - dayOfWeek
    const futureDate = new Date(today)
    
    for (let i = 1; i <= futureDays; i++) {
      futureDate.setDate(today.getDate() + i)
      data.push({
        date: futureDate.toISOString().split('T')[0],
        count: 0
      })
    }
  }
  
  return data
}

// 获取日历提交颜色
const getSubmissionColor = (count: number) => {
  if (count === 0) return '#ebedf0'
  if (count < 3) return 'var(--color-primary-light-2)'
  if (count < 6) return 'var(--color-primary-light-3)'
  if (count < 9) return 'var(--color-primary-light-4)'
  return 'rgb(var(--primary-6))'
}

// 计算每周的日期数组
const weeks = computed(() => {
  const result = []
  const data = [...submissionCalendarData.value]

  // 已经确保数据是从周日开始的，直接按每7个一组分割
  for (let i = 0; i < data.length; i += 7) {
    const weekData = data.slice(i, i + 7)
    // 不需要补充空白，因为已经从周日开始了
    result.push(weekData)
  }

  return result
})

// 获取月份数组（只显示包含在日历中的月份）
const calendarMonths = computed(() => {
  if (submissionCalendarData.value.length === 0) return []

  const months = []
  const startDate = new Date(submissionCalendarData.value[0].date)
  const endDate = new Date(
    submissionCalendarData.value[submissionCalendarData.value.length - 1].date
  )

  let currentDate = new Date(startDate)
  currentDate.setDate(1) // 从每月1号开始

  while (currentDate <= endDate) {
    months.push(`${currentDate.getMonth() + 1}月`)
    currentDate.setMonth(currentDate.getMonth() + 1)
  }

  return months
})

// 跳转到题目页面
const goToProblem = (problemId: number) => {
  router.push(`/problem/${problemId}`)
}

// 跳转到题库页面
const goToProblemBank = () => {
  router.push('/problem')
}

// 获取难度对应的样式
const getDifficultyStyle = (difficulty: string) => {
  switch (difficulty) {
    case 'easy':
      return { color: '#00b42a', text: '简单' }
    case 'medium':
      return { color: '#ff7d00', text: '中等' }
    case 'hard':
      return { color: '#f53f3f', text: '困难' }
    default:
      return { color: '#86909c', text: '未知' }
  }
}

// 计算活跃天数
const getActiveDays = () => {
  return submissionCalendarData.value.filter(
    (day: { date: string; count: number }) => day.count > 0
  ).length
}

// 判断是否为未来日期（今天之后的日期）
const isFutureDate = (dateString: string) => {
  const date = new Date(dateString)
  const today = new Date()
  return date > today
}

// 获取悬浮提示内容
const getTooltipContent = (day: {date: string, count: number}) => {
  const date = new Date(day.date)
  const today = new Date()
  
  if (date > today) {
    return '未来日期'
  }
  
  return `${day.date}: ${day.count} 次提交`
}

onMounted(() => {
  // 这里可以加载真实数据
  console.log('Home page mounted')
})
</script>

<template>
  <div class="home-page">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>欢迎来到 Sakura OJ</h1>
        <p>在这里提升你的编程技能，挑战各种难度的算法题目</p>
        <div class="welcome-actions">
          <a-button type="primary" size="large" @click="goToProblemBank"> 开始刷题 </a-button>
          <a-button v-if="!userStore.userInfo" size="large" @click="router.push('/login')">
            立即登录
          </a-button>
        </div>
      </div>
      <div class="welcome-image">
        <img src="@/assets/images/programming.svg" alt="编程挑战" />
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧内容：热门题目和排行榜 -->
      <div class="left-content">
        <!-- 热门题目部分 -->
        <a-card class="section-card" title="热门题目" :bordered="false">
          <template #extra>
            <a-button type="text" @click="goToProblemBank">查看更多</a-button>
          </template>
          <a-list :data="hotProblems">
            <template #item="{ item }">
              <a-list-item class="problem-item" @click="goToProblem(item.id)">
                <div class="problem-info">
                  <div class="problem-title">
                    <span class="problem-id">{{ item.id }}.</span>
                    {{ item.title }}
                  </div>
                  <div class="problem-details">
                    <a-tag :color="getDifficultyStyle(item.difficulty).color">
                      {{ getDifficultyStyle(item.difficulty).text }}
                    </a-tag>
                    <a-tag v-for="tag in item.tags" :key="tag" color="arcoblue" size="small">
                      {{ tag }}
                    </a-tag>
                    <span class="acceptance">通过率: {{ item.acceptance }}</span>
                  </div>
                </div>
              </a-list-item>
            </template>
          </a-list>
        </a-card>

        <!-- 排行榜部分 -->
        <a-card class="section-card" title="排行榜 (Top 5)" :bordered="false">
          <template #extra>
            <a-button type="text">完整榜单</a-button>
          </template>
          <a-table
            :columns="[
              { title: '排名', dataIndex: 'rank', width: 70 },
              { title: '用户名', dataIndex: 'username', ellipsis: true },
              { title: '已解决', dataIndex: 'solvedCount', width: 100 },
              { title: '评分', dataIndex: 'rating', width: 100 }
            ]"
            :data="leaderboard"
            :pagination="false"
          />
        </a-card>
      </div>

      <!-- 右侧内容：系统公告和提交日历 -->
      <div class="right-content">
        <!-- 提交记录日历 -->
        <a-card class="section-card" :bordered="false" v-if="userStore.userInfo">
          <template #title>
            <div class="submission-title">
              <icon-calendar size="22" />
              <span>提交打卡记录</span>
              <span class="submission-stats">
                <span class="submission-total">{{ getActiveDays() }}</span> 天
                <a-tooltip content="连续提交代码的天数">
                  <icon-info-circle size="14" />
                </a-tooltip>
              </span>
            </div>
          </template>
          <div class="calendar-container">
            <div class="calendar-grid">
              <div
                v-for="(week, weekIndex) in weeks"
                :key="`week-${weekIndex}`"
                class="calendar-week"
              >
                <a-tooltip
                  v-for="(day, dayIndex) in week"
                  :key="`day-${weekIndex}-${dayIndex}`"
                  :content="getTooltipContent(day)"
                  mini
                >
                  <div
                    class="calendar-day"
                    :class="{ 'calendar-day-future': isFutureDate(day.date) }"
                    :style="{ backgroundColor: getSubmissionColor(day.count) }"
                  ></div>
                </a-tooltip>
              </div>
            </div>
            <div class="calendar-months">
              <div v-for="(month, index) in calendarMonths" :key="index" class="month-label">
                {{ month }}
              </div>
            </div>
            <div class="calendar-legend">
              <span class="legend-label">0 次</span>
              <div class="legend-boxes">
                <div class="legend-box" style="background-color: #ebedf0"></div>
                <div class="legend-box" style="background-color: var(--color-primary-light-2)"></div>
                <div class="legend-box" style="background-color: var(--color-primary-light-3)"></div>
                <div class="legend-box" style="background-color: var(--color-primary-light-4)"></div>
                <div class="legend-box" style="background-color: rgb(var(--primary-6))"></div>
              </div>
              <span class="legend-label">10 次</span>
            </div>
          </div>
        </a-card>

        <!-- 系统公告部分 -->
        <a-card class="section-card" title="系统公告" :bordered="false">
          <a-list :data="announcements">
            <template #item="{ item }">
              <a-list-item class="announcement-item">
                <div class="announcement-content">
                  <a-typography-paragraph ellipsis>
                    {{ item.title }}
                  </a-typography-paragraph>
                </div>
                <div class="announcement-date">{{ item.date }}</div>
              </a-list-item>
            </template>
          </a-list>
        </a-card>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-page {
  padding: 0 0 24px 0;
}

.welcome-section {
  display: flex;
  align-items: center;
  padding: 40px 20px;
  background: linear-gradient(135deg, rgba(255, 192, 203, 0.2) 0%, rgba(255, 255, 255, 0.8) 100%);
  border-radius: 8px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.welcome-content {
  flex: 1;
}

.welcome-content h1 {
  font-size: 2.5rem;
  margin-bottom: 16px;
  background: linear-gradient(45deg, #ff69b4, #1e90ff);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  display: inline-block;
}

.welcome-content p {
  font-size: 1.2rem;
  margin-bottom: 24px;
  color: var(--color-text-2);
  max-width: 600px;
}

.welcome-actions {
  display: flex;
  gap: 16px;
}

.welcome-image {
  flex: 1;
  max-width: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.welcome-image img {
  max-width: 100%;
  max-height: 300px;
}

.main-content {
  display: flex;
  gap: 24px;
}

.left-content {
  flex: 4;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.right-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.section-card {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition:
    transform 0.3s ease,
    box-shadow 0.3s ease;
}

.section-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.problem-item {
  cursor: pointer;
  transition: background-color 0.2s;
  padding: 8px 12px;
  border-radius: 4px;
}

.problem-item:hover {
  background-color: var(--color-fill-2);
}

.problem-info {
  width: 100%;
}

.problem-title {
  font-weight: 500;
  margin-bottom: 4px;
}

.problem-id {
  color: var(--color-text-3);
  margin-right: 8px;
}

.problem-details {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.acceptance {
  color: var(--color-text-3);
  font-size: 12px;
}

.announcement-item {
  padding: 12px 0;
}

.announcement-content {
  flex: 1;
}

.announcement-date {
  color: var(--color-text-3);
  font-size: 12px;
}

/* 提交日历样式 */
.submission-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.submission-stats {
  margin-left: auto;
  font-size: 14px;
  color: var(--color-text-2);
  display: flex;
  align-items: center;
  gap: 4px;
}

.submission-total {
  font-weight: bold;
  color: #30a14e;
  font-size: 16px;
}

.calendar-container {
  padding: 16px 0;
  overflow: hidden;
}

.calendar-grid {
  display: flex;
  flex-direction: row;
  justify-content: flex-start;
  overflow: visible;
}

.calendar-week {
  display: flex;
  flex-direction: column;
  margin-right: 3px;
}

.calendar-day {
  width: 14px;
  height: 14px;
  border-radius: 2px;
  margin: 2px 0;
}

.calendar-months {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  padding: 0 20px;
}

.month-label {
  font-size: 12px;
  color: var(--color-text-3);
}

.calendar-legend {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 16px;
  gap: 4px;
}

.legend-label {
  font-size: 12px;
  color: var(--color-text-3);
}

.legend-boxes {
  display: flex;
  gap: 2px;
}

.legend-box {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

/* 响应式调整 */
@media (max-width: 991px) {
  .main-content {
    flex-direction: column;
  }

  .welcome-section {
    flex-direction: column;
    text-align: center;
    padding: 24px 16px;
  }

  .welcome-content h1 {
    font-size: 2rem;
  }

  .welcome-content p {
    font-size: 1rem;
    margin: 0 auto 20px;
  }

  .welcome-actions {
    justify-content: center;
  }

  .welcome-image {
    max-width: 100%;
    margin-top: 24px;
  }

  .calendar-grid {
    overflow-x: auto;
  }

  .calendar-container {
    overflow-x: auto;
  }
}

@media (min-width: 992px) and (max-width: 1199px) {
  .welcome-content h1 {
    font-size: 2.2rem;
  }

  .welcome-image img {
    max-height: 250px;
  }
}

@media (min-width: 1200px) {
  .home-page {
    padding: 0 0 32px 0;
  }

  .welcome-section {
    padding: 48px 32px;
  }
}

.calendar-day-future {
  opacity: 0.3;
  background-color: var(--color-fill-2) !important;
}
</style>
