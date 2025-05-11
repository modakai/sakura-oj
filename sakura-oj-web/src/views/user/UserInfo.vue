<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';

const languageData = [
  { label: 'Java', value: 200 },
  { label: 'Python', value: 200 },
  { label: 'C', value: 200 }
]

const selectedYear = ref(0); // 0 for "Past year", otherwise specific year

const currentYear = new Date().getFullYear();
const yearOptions = computed(() => {
  const options = [{ label: '过去一年', value: 0 }];
  for (let i = 1; i <= 3; i++) {
    const year = currentYear - i;
    options.push({ label: String(year), value: year });
  }
  return options;
});

// Raw data from server/generation, a flat list of days with counts FOR THE EFFECTIVE PERIOD
const submissionCalendarData = ref<{ date: string; count: number }[]>([]);

// --- Helper Functions ---
function getDaysInMonth(year: number, month: number): number {
    return new Date(year, month + 1, 0).getDate(); // month is 0-indexed
}

function generateSubmissionData(yearValue: number): { date: string; count: number }[] {
  const data: { date: string; count: number }[] = [];
  const today = new Date(); today.setHours(0, 0, 0, 0);

  let loopStartDate: Date;
  let loopEndDateForComparison: Date; // Exclusive end: loop while current < this date

  if (yearValue === 0) { // "Past year"
    loopStartDate = new Date(today);
    loopStartDate.setFullYear(today.getFullYear() - 1); // Exactly one year ago today
    
    loopEndDateForComparison = new Date(today);
    loopEndDateForComparison.setDate(today.getDate() + 1); // Tomorrow 00:00:00
  } else { // Specific year
    loopStartDate = new Date(yearValue, 0, 1); // Jan 1st of selected year
    loopEndDateForComparison = new Date(yearValue + 1, 0, 1); // Jan 1st of NEXT year
  }

  let currentLoopDate = new Date(loopStartDate);
  while (currentLoopDate < loopEndDateForComparison) {
    const count = Math.floor(Math.random() * 11);
    data.push({
      date: currentLoopDate.toISOString().split('T')[0],
      count: count,
    });
    currentLoopDate.setDate(currentLoopDate.getDate() + 1);
  }
  return data;
}

const getSubmissionColor = (count: number) => {
  if (count === 0) return '#ebedf0';
  if (count < 3) return 'var(--color-primary-light-2)';
  if (count < 6) return 'var(--color-primary-light-3)';
  if (count < 9) return 'var(--color-primary-light-4)';
  return 'rgb(var(--primary-6))';
};

const isFutureDate = (dateString: string) => {
  if (dateString.startsWith('placeholder-')) return false;
  const date = new Date(dateString); date.setHours(0,0,0,0);
  const today = new Date(); today.setHours(0,0,0,0);
  return date > today;
};

interface DayInMonthBlock {
  date: string; 
  displayCount: number;
  isFuture: boolean;
  isPlaceholderInBlock: boolean; 
}

const getTooltipContent = (day: DayInMonthBlock) => {
  if (day.isPlaceholderInBlock) return null; 
  if (day.isFuture) return '未来日期';
  return `${day.date}: ${day.displayCount} 次提交`;
};

const getActiveDays = computed(() => {
  return submissionCalendarData.value.filter(day => day.count > 0).length;
});

const monthlyGroupedCalendarData = computed(() => {
  const monthBlocks: { monthName: string; year: number; weeks: DayInMonthBlock[][] }[] = [];
  const dateDataMap = new Map(submissionCalendarData.value.map(d => [d.date, d.count]));

  let iterMonthStartDate: Date, iterMonthEndDateBoundary: Date;
  const today = new Date(); today.setHours(0,0,0,0);

  // Define the overall period for month iteration
  if (selectedYear.value === 0) { // "Past year"
    iterMonthStartDate = new Date(today);
    iterMonthStartDate.setFullYear(today.getFullYear() - 1);
    iterMonthStartDate.setDate(1); // Start iterating from 1st of the month one year ago

    iterMonthEndDateBoundary = new Date(today);
    iterMonthEndDateBoundary.setDate(1); // Start with 1st of current month
    iterMonthEndDateBoundary.setMonth(today.getMonth() + 1); // Go to 1st of next month (exclusive end for month loop)

  } else { // Specific year
    iterMonthStartDate = new Date(selectedYear.value, 0, 1); // Jan 1st of selected year
    iterMonthEndDateBoundary = new Date(selectedYear.value + 1, 0, 1); // Jan 1st of NEXT year
  }
  
  for (let dLoopMonth = new Date(iterMonthStartDate); dLoopMonth < iterMonthEndDateBoundary; dLoopMonth.setMonth(dLoopMonth.getMonth() + 1)) {
    const currentYearVal = dLoopMonth.getFullYear();
    const currentMonthIdx = dLoopMonth.getMonth(); 
    const monthName = (currentMonthIdx + 1) + '月';

    const firstDayOfMonthDateObj = new Date(currentYearVal, currentMonthIdx, 1);
    const dayOfWeekForFirst = firstDayOfMonthDateObj.getDay(); 
    const numDaysInThisMonth = getDaysInMonth(currentYearVal, currentMonthIdx);

    const allCellsForMonth: DayInMonthBlock[] = [];
    const totalWeeksForMonth = Math.ceil((dayOfWeekForFirst + numDaysInThisMonth) / 7);
    const totalCellsToRender = totalWeeksForMonth * 7;

    for (let cellIdx = 0; cellIdx < totalCellsToRender; cellIdx++) {
      const dayOfMonth = cellIdx - dayOfWeekForFirst + 1;
      if (cellIdx < dayOfWeekForFirst || dayOfMonth > numDaysInThisMonth) {
        allCellsForMonth.push({
          date: `placeholder-${currentYearVal}-${currentMonthIdx}-cell${cellIdx}`,
          displayCount: 0,
          isFuture: false,
          isPlaceholderInBlock: true,
        });
      } else {
        const dateStr = `${currentYearVal}-${String(currentMonthIdx + 1).padStart(2, '0')}-${String(dayOfMonth).padStart(2, '0')}`;
        const count = dateDataMap.get(dateStr) || 0;
        
        let isEffectiveDay = true;
        const actualDate = new Date(dateStr); // Date of the current cell

        if (selectedYear.value === 0) { // "Past Year" strict period check
            let strictPeriodStart = new Date(today);
            strictPeriodStart.setFullYear(today.getFullYear() - 1); // One year ago today 00:00
            
            let strictPeriodEndExclusive = new Date(today);
            strictPeriodEndExclusive.setDate(today.getDate() + 1); // Tomorrow 00:00

            if (actualDate < strictPeriodStart || actualDate >= strictPeriodEndExclusive) {
                isEffectiveDay = false;
            }
        } 
        // For specific year, all days of that year are inherently effective if generated by dateStr

        allCellsForMonth.push({
          date: dateStr,
          displayCount: isEffectiveDay ? count : 0,
          isFuture: isEffectiveDay ? isFutureDate(dateStr) : false,
          isPlaceholderInBlock: !isEffectiveDay, 
        });
      }
    }

    const weeksForBlock: DayInMonthBlock[][] = [];
    for (let i = 0; i < allCellsForMonth.length; i += 7) {
      weeksForBlock.push(allCellsForMonth.slice(i, i + 7));
    }
    
    // Filter out months that are entirely placeholders AND not strictly part of the core 12/13 month display for "past year"
    if (selectedYear.value === 0) {
        const hasAnyNonPlaceholderDay = weeksForBlock.flat().some(day => !day.isPlaceholderInBlock);
        if (!hasAnyNonPlaceholderDay) {
            // This additional check can be refined if empty months are desired for past year continuity.
            // For now, if a month block (after strict period check) ends up as all placeholders, skip it.
            continue;
        }
    }

    monthBlocks.push({ monthName, year: currentYearVal, weeks: weeksForBlock });
  }
  return monthBlocks;
});


const updateCalendarData = () => {
  submissionCalendarData.value = generateSubmissionData(selectedYear.value);
};

onMounted(() => {
  updateCalendarData();
});

watch(selectedYear, () => {
  updateCalendarData();
});

</script>

<template>
  <div class="user-info-page">
    <a-layout>
      <a-layout-header class="header">
        <div style="display: flex">
          <a-avatar :size="64" shape="square">Arco</a-avatar>
          <div class="account">
            <a-typography-text> Arco Design </a-typography-text>
            <a-typography-text type="secondary"> Secondary </a-typography-text>
          </div>
        </div>
      </a-layout-header>
      <a-layout>
        <a-layout-sider class="sider">
          <a-button class="edit-info" status="danger">编辑个人资料</a-button>
          <a-divider />
          <div class="profile">
            <a-typography-title :heading="6"> 个人简介 </a-typography-title>
            <a-typography-paragraph type="secondary" :ellipsis="{ rows: 2 }">
              jhfakjhkga
            </a-typography-paragraph>
          </div>
          <a-divider />
          <a-descriptions size="small" title="语言" :column="1" :align="{ value: 'right' }">
            <a-descriptions-item v-for="item of languageData" :label="item.label">
              <p style="margin: 0%">
                通过数：<a-tag>{{ item.value }}</a-tag>
              </p>
            </a-descriptions-item>
          </a-descriptions>
        </a-layout-sider>
        <a-layout-content>
          <a-row :gutter="20" :style="{ marginBottom: '20px' }">
            <a-col :span="12">
              <div :bordered="false" class="submit-pass-count">
                <div class="chars">图表统计区</div>
                <div class="pass-count">
                  <div class="info">
                    <p style="color: #1cbaba">简单</p>
                    <p>200/1230</p>
                  </div>
                  <div class="info">
                    <p style="color: #ffb700">中等</p>
                    <p>200/1230</p>
                  </div>
                  <div class="info">
                    <p style="color: #f63737">困难</p>
                    <p>200/1230</p>
                  </div>
                </div>
              </div>
            </a-col>
            <a-col :span="12">
              <a-card title="Arco Card" :bordered="false" :style="{ width: '100%' }">
                <template #extra>
                  <a-link>More</a-link>
                </template>
                Card content
              </a-card>
            </a-col>
          </a-row>
          <a-row :gutter="20" :style="{ marginBottom: '20px' }">
            <a-col :span="24">
              <a-card class="hot-day" :bordered="false" :style="{ width: '100%' }">
                <template #title>
                  <a-typography-text type="secondary" style="font-size: 14px">
                    过去一年共提交 
                    <span style="color: #000; font-size: 18px">{{ getActiveDays }}</span>次 
                  </a-typography-text>
                </template>
                <template #extra>
                  <div class="hot-day-info">
                    <p style="margin-right: 15px">
                      累计提交天数:<span style="color: #262626; padding: 0 5px">{{ getActiveDays }}</span>
                      连续提交:<span style="color: #262626; padding-left: 5px">2</span> 
                    </p>
                    <a-select
                      v-model="selectedYear"
                      :style="{ width: '100px' }"
                      :trigger-props="{ autoFitPopupMinWidth: true }"
                    >
                      <a-option v-for="option in yearOptions" :key="option.value" :value="option.value">{{ option.label }}</a-option>
                    </a-select>
                  </div>
                </template>
                
                <div class="calendar-scroll-container">
                  <div class="calendar-months-outer-flex-container">
                    <div 
                      v-for="(monthBlock, mbIndex) in monthlyGroupedCalendarData" 
                      :key="`mb-${monthBlock.year}-${monthBlock.monthName}`" 
                      class="month-block"
                    >
                      <div class="month-grid-squares">
                        <div
                          v-for="(week, weekIndex) in monthBlock.weeks"
                          :key="`week-${mbIndex}-${weekIndex}`" 
                          class="calendar-week"
                        >
                          <a-tooltip
                            v-for="(day, dayIndex) in week"
                            :key="day.date" 
                            :content="getTooltipContent(day)"
                            mini
                            position="top"
                            :disabled="day.isPlaceholderInBlock" 
                          >
                            <div
                              class="calendar-day"
                              :class="{
                                'calendar-day-future': day.isFuture,
                                'placeholder-day-in-block': day.isPlaceholderInBlock
                              }"
                              :style="{ backgroundColor: getSubmissionColor(day.displayCount) }"
                            ></div>
                          </a-tooltip>
                        </div>
                      </div>
                      <div class="month-label-for-block">{{ monthBlock.monthName }}</div>
                    </div>
                  </div>
                </div>

                <div class="calendar-legend">
                  <span class="legend-label">少</span>
                  <div class="legend-boxes">
                    <div class="legend-box" style="background-color: #ebedf0"></div>
                    <div class="legend-box" style="background-color: var(--color-primary-light-2)"></div>
                    <div class="legend-box" style="background-color: var(--color-primary-light-3)"></div>
                    <div class="legend-box" style="background-color: var(--color-primary-light-4)"></div>
                    <div class="legend-box" style="background-color: rgb(var(--primary-6))"></div>
                  </div>
                  <span class="legend-label">多</span>
                </div>
              </a-card>
            </a-col>
          </a-row>
          <a-row :gutter="20">
            <a-col :span="24">
              <a-card>
                <a-tabs>
                  <a-tab-pane key="1">
                    <template #title> <icon-calendar /> 最近通过 </template>
                    <a-list>
                      <a-list-item v-for="idx in 4" :key="idx">
                        <a-list-item-meta title="116. 填充每个节点的下一个右侧节点指针">
                        </a-list-item-meta>
                        <template #extra>
                          <a-typography-text
                            type="secondary"
                            style="font-size: 12px; color: #3c3c4399"
                            >8 个小时前</a-typography-text
                          >
                        </template>
                      </a-list-item>
                    </a-list>
                  </a-tab-pane>
                  <a-tab-pane key="2">
                    <template #title> <icon-clock-circle /> 题解 </template>
                    <a-list>
                      <a-list-item v-for="idx in 4" :key="idx">
                        <a-list-item-meta title="116. 填充每个节点的下一个右侧节点指针">
                        </a-list-item-meta>
                        <template #actions>
                          <a-space style="font-size: 12px; color: #3c3c4399">
                            <span><icon-heart />83</span>
                            <span><icon-star />{{ idx }}</span>
                            <span><icon-message />Reply</span>
                          </a-space>
                        </template>
                      </a-list-item>
                    </a-list>
                  </a-tab-pane>
                </a-tabs>
              </a-card>
            </a-col>
          </a-row>
        </a-layout-content>
      </a-layout>
    </a-layout>
  </div>
</template>
<style scoped>
p {
  margin: 0;
}
.user-info-page {
  max-width: 1200px;
  margin: 0 auto;
  margin-top: 10px;
}
.header {
  height: 96px;
  padding: 8px 0;
  margin-bottom: 24px;
}
.header .account {
  display: flex;
  flex-direction: column;
  justify-content: space-evenly;
  padding-left: 15px;
  padding-top: 8px;
}
.sider {
  width: 250px !important;
  padding: 18px 14px;
  background-color: white;
  margin-right: 25px;
  border-radius: 8px;
}
.edit-info {
  width: 100%;
}

:deep(.sider .arco-descriptions-size-small .arco-descriptions-item-value-block) {
  padding-right: 0 !important;
}

.submit-pass-count {
  width: 100%;
  background-color: #fff;
  height: 180px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
}
.submit-pass-count .chars {
  width: 280px;
  text-align: center;
}
.submit-pass-count .pass-count {
  height: 180px;
  display: flex;
  flex-direction: column;
  justify-content: space-evenly;
}
.submit-pass-count .info {
  width: 90px;
  text-align: center;
  font-size: 12px;
  font-weight: 600;
  background-color: #00000005;
  padding: 4px 0;
}
.submit-pass-count .info p:first-child {
  margin-bottom: 5px;
}
:deep(.hot-day .arco-select-view-single.arco-select-view-size-medium .arco-select-view-value) {
  font-size: 12px !important;
}
.hot-day-info {
  display: flex;
  align-items: center;
  color: #b7b9b9;
  font-size: 12px;
}

/* New Calendar Styles for LeetCode Look */
.calendar-scroll-container {
  overflow-x: auto; 
  padding-top: 16px;
  padding-bottom: 10px; 
}

.calendar-months-outer-flex-container {
  display: flex;
  flex-direction: row;
  gap: 12px; 
  width: 100%;
  justify-content: space-evenly; 
}

.month-block {
  display: flex;
  flex-direction: column;
  align-items: center; 
}

.month-grid-squares {
  display: flex; 
  flex-direction: row;
}

.calendar-week { 
  display: flex;
  flex-direction: column; 
  margin-right: 2.5px; 
}
.calendar-week:last-child {
  margin-right: 0;
}

.calendar-day {
  width: 8.86px;
  height: 8.86px;
  border-radius: 2px;
  margin: 1.5px 0; 
  background-color: #ebedf0; 
  cursor: pointer;
}

.calendar-day-future {
  opacity: 0.5;
}

.placeholder-day-in-block {
  background-color: transparent !important;
  pointer-events: none; 
  cursor: default;
}

.month-label-for-block {
  font-size: 10px;
  color: var(--color-text-3);
  margin-top: 5px;
  text-align: center;
}

.calendar-legend {
  display: flex;
  align-items: center;
  justify-content: flex-end; 
  margin-top: 10px;
  gap: 4px;
  padding-right: 5px;
}

.legend-label {
  font-size: 10px;
  color: var(--color-text-3);
}

.legend-boxes {
  display: flex;
  gap: 2px;
}

.legend-box {
  width: 10px; 
  height: 10px;
  border-radius: 2px;
}
</style>
