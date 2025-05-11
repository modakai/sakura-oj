<script setup lang="ts">
const languageData = [
  { label: 'Java', value: 200 },
  { label: 'Python', value: 200 },
  { label: 'C', value: 200 }
]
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
                    <span style="color: #000; font-size: 18px">531</span>次</a-typography-text
                  >
                </template>
                <template #extra>
                  <div class="hot-day-info">
                    <p style="margin-right: 15px">
                      累计提交天数:<span style="color: #262626; padding: 0 5px">118</span>
                      连续提交:<span style="color: #262626; padding-left: 5px">2</span>
                    </p>
                    <a-select
                      :style="{ width: '100px' }"
                      :trigger-props="{ autoFitPopupMinWidth: true }"
                    >
                      <a-option value="0">过去一年</a-option>
                      <a-option value="2024">2024</a-option>
                      <a-option value="2023">2023</a-option>
                      <a-option value="2022">2022</a-option>
                    </a-select>
                  </div>
                </template>
                热力图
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
  width: 300px !important;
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
</style>
