<template>
  <div class="page-container">
    <!-- 概况卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background:#409eff"><el-icon :size="28"><User /></el-icon></div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.total || 0 }}</div>
              <div class="stat-label">总人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background:#e6a23c"><el-icon :size="28"><Clock /></el-icon></div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.unemployed || 0 }}</div>
              <div class="stat-label">待就业</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background:#67c23a"><el-icon :size="28"><SuccessFilled /></el-icon></div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.employed || 0 }}</div>
              <div class="stat-label">已就业</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background:#f56c6c"><el-icon :size="28"><TrendCharts /></el-icon></div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.employmentRate || 0 }}%</div>
              <div class="stat-label">就业率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>就业状态分布</span></template>
          <div ref="statusChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>学历分布</span></template>
          <div ref="educationChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>热门专业TOP10</span></template>
          <div ref="majorChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>月度就业趋势</span></template>
          <div ref="trendChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getStatusStats, getEducationStats, getMajorStats, getTrendStats } from '@/api/business'

const overview = ref({})
const statusChartRef = ref(null)
const educationChartRef = ref(null)
const majorChartRef = ref(null)
const trendChartRef = ref(null)

let statusChart, educationChart, majorChart, trendChart

onMounted(async () => {
  // 获取概况数据
  const overviewRes = await getOverview()
  overview.value = overviewRes.data

  // 初始化图表
  initStatusChart()
  initEducationChart()
  initMajorChart()
  initTrendChart()

  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  statusChart?.dispose()
  educationChart?.dispose()
  majorChart?.dispose()
  trendChart?.dispose()
})

function handleResize() {
  statusChart?.resize()
  educationChart?.resize()
  majorChart?.resize()
  trendChart?.resize()
}

async function initStatusChart() {
  statusChart = echarts.init(statusChartRef.value)
  try {
    const res = await getStatusStats()
    statusChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        label: { show: true, formatter: '{b}: {c}人' },
        data: res.data
      }]
    })
  } catch (e) {
    statusChart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center' }
    })
  }
}

async function initEducationChart() {
  educationChart = echarts.init(educationChartRef.value)
  try {
    const res = await getEducationStats()
    educationChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%' },
      series: [{
        type: 'pie',
        radius: '65%',
        label: { show: true, formatter: '{b}: {d}%' },
        data: res.data
      }]
    })
  } catch (e) {
    educationChart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center' }
    })
  }
}

async function initMajorChart() {
  majorChart = echarts.init(majorChartRef.value)
  try {
    const res = await getMajorStats()
    const data = res.data || []
    majorChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: 30 } },
      yAxis: { type: 'value', name: '人数' },
      series: [{
        type: 'bar',
        data: data.map(d => d.value),
        itemStyle: { color: '#409eff' }
      }]
    })
  } catch (e) {
    majorChart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center' }
    })
  }
}

async function initTrendChart() {
  trendChart = echarts.init(trendChartRef.value)
  try {
    const res = await getTrendStats()
    const data = res.data || { months: [], counts: [] }
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: data.months },
      yAxis: { type: 'value', name: '就业人数' },
      series: [{
        type: 'line',
        data: data.counts,
        smooth: true,
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#67c23a' }
      }]
    })
  } catch (e) {
    trendChart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center' }
    })
  }
}
</script>

<style scoped lang="scss">
.overview-cards {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: 700;
          color: #303133;
        }
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
}
</style>
