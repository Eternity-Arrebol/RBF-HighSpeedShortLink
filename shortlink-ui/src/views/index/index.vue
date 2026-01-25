<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Link, View, Mouse, Odometer, RefreshRight } from '@element-plus/icons-vue'
import linkApi from '@/api/modules/link'
import * as echarts from 'echarts'

const loading = ref(false)
const refreshLoading = ref(false)
const totalLinks = ref(0)
const todayPv = ref(0)
const totalPv = ref(0)
const avgCost = ref('-')
const topLinks = ref([])
const lineChartRef = ref(null)
const pieChartRef = ref(null)
const barChartRef = ref(null)
const lineChartInstance = ref(null)
const pieChartInstance = ref(null)
const barChartInstance = ref(null)

const defaultFavicon = new URL('@/assets/default_favicon.svg', import.meta.url).href

const updateCharts = (stats) => {
  if (!stats) return

  if (lineChartInstance.value) {
    const xAxisData = (stats.last7Days || []).map((d) => d.day)
    const pvData = (stats.last7Days || []).map((d) => d.pv || 0)
    const uvData = (stats.last7Days || []).map((d) => d.uv || 0)
    lineChartInstance.value.setOption({
      xAxis: { data: xAxisData },
      series: [{ data: pvData }, { data: uvData }]
    })
  }

  if (pieChartInstance.value) {
    pieChartInstance.value.setOption({
      series: [
        {
          data: (stats.timeSlotDistribution || []).map((d) => ({
            value: d.value || 0,
            name: d.name
          }))
        }
      ]
    })
  }

  if (barChartInstance.value) {
    const xAxisData = (stats.deviceDistribution || []).map((d) => d.name)
    const seriesData = (stats.deviceDistribution || []).map((d) => d.value || 0)
    barChartInstance.value.setOption({
      xAxis: { data: xAxisData },
      series: [{ data: seriesData }]
    })
  }
}

const fetchStats = async () => {
  try {
    loading.value = true
    const res = await linkApi.getDashboardStats()
    totalLinks.value = res?.totalLinks || 0
    todayPv.value = res?.todayPv || 0
    totalPv.value = res?.totalPv || 0
    topLinks.value = res?.topLinks || []
    updateCharts(res)
  } catch (error) {
    console.error(error)
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

const refreshStats = async () => {
  try {
    refreshLoading.value = true
    const res = await linkApi.getDashboardStats({ refresh: true })
    totalLinks.value = res?.totalLinks || 0
    todayPv.value = res?.todayPv || 0
    totalPv.value = res?.totalPv || 0
    topLinks.value = res?.topLinks || []
    updateCharts(res)
    ElMessage.success('已刷新')
  } catch (error) {
    console.error(error)
    ElMessage.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

const initCharts = () => {
  // 1. Line Chart - Click Trend
  if (lineChartRef.value) {
    const lineChart = echarts.init(lineChartRef.value)
    lineChartInstance.value = lineChart
    lineChart.setOption({
      title: { text: '近7天访问趋势', left: 'left', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      legend: { data: ['PV', 'UV'], right: 0, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: []
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: 'PV',
          type: 'line',
          smooth: true,
          data: [],
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          },
          itemStyle: { color: '#409eff' }
        },
        {
          name: 'UV',
          type: 'line',
          smooth: true,
          data: [],
          itemStyle: { color: '#67c23a' }
        }
      ]
    })
    window.addEventListener('resize', () => lineChart.resize())
  }

  // 2. Pie Chart - Access Source
  if (pieChartRef.value) {
    const pieChart = echarts.init(pieChartRef.value)
    pieChartInstance.value = pieChart
    pieChart.setOption({
      title: { text: '访问时间段分布', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%', left: 'center' },
      series: [
        {
          name: 'Access Time',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
          data: []
        }
      ]
    })
    window.addEventListener('resize', () => pieChart.resize())
  }

  // 3. Bar Chart - Device Distribution
  if (barChartRef.value) {
    const barChart = echarts.init(barChartRef.value)
    barChartInstance.value = barChart
    barChart.setOption({
      title: { text: '访问设备分布', left: 'left', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: [],
        axisTick: { alignWithLabel: true }
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: 'Direct',
          type: 'bar',
          barWidth: '60%',
          data: [],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          }
        }
      ]
    })
    window.addEventListener('resize', () => barChart.resize())
  }
}

onMounted(() => {
  initCharts()
  fetchStats()
})
</script>

<template>
  <div class="dashboard">
    <div class="dashboard-content">
      <!-- Header Stats -->
      <div class="stats-row">
        <div class="stat-card total-links glass">
          <div class="stat-icon-wrapper blue">
            <el-icon><Link /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">累计短链</div>
            <div class="stat-value">{{ totalLinks }}</div>
          </div>
        </div>
        <div class="stat-card glass">
          <div class="stat-icon-wrapper green">
            <el-icon><Mouse /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">今日点击</div>
            <div class="stat-value">{{ todayPv }}</div>
          </div>
        </div>
        <div class="stat-card glass">
          <div class="stat-icon-wrapper purple">
            <el-icon><View /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">累计PV</div>
            <div class="stat-value">{{ totalPv }}</div>
          </div>
        </div>
        <div class="stat-card glass">
          <div class="stat-icon-wrapper orange">
            <el-icon><Odometer /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">平均耗时</div>
            <div class="stat-value">{{ avgCost }}</div>
          </div>
        </div>
        <div class="stat-card glass refresh-card">
          <el-button :loading="refreshLoading" type="primary" @click="refreshStats">
            <el-icon><RefreshRight /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <!-- Charts Row 1 -->
      <div class="charts-row">
        <div class="chart-card glass main-chart">
          <div ref="lineChartRef" class="chart-container"></div>
        </div>
        <div class="chart-card glass sub-chart">
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
      </div>

      <!-- Charts Row 2 -->
      <div class="charts-row">
        <div class="chart-card glass sub-chart">
          <div class="card-header">Top 5 热门短链</div>
          <div class="top-list">
            <div v-for="(item, idx) in topLinks" :key="item.fullShortUrl" class="list-item">
              <span v-if="idx + 1 <= 3" class="fire-icon">🔥</span>
              <span class="rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
              <img :src="item.favicon || defaultFavicon" class="favicon" alt="" />
              <a :href="item.fullShortUrl" class="link-url" target="_blank">{{ item.fullShortUrl }}</a>
              <span class="link-views">PV {{ item.pv || 0 }} / UV {{ item.uv || 0 }}</span>
            </div>
          </div>
        </div>
        <div class="chart-card glass sub-chart">
          <div ref="barChartRef" class="chart-container"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.dashboard {
  height: 100%;
  padding: 0;
  overflow-y: auto;
  background: transparent;
}

.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.project-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 10px;
  margin-bottom: 10px;
}

.project-logo {
  width: 40px;
  height: 40px;
}

.project-title {
  font-size: 24px;
  font-weight: 800;
  color: #303133;
  margin: 0;
}

/* Stats Cards */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr) auto;
  gap: 20px;
}

.stat-card {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.9);
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }
}

.refresh-card {
  justify-content: center;
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;

  &.blue {
    background: #ecf5ff;
    color: #409eff;
  }
  &.green {
    background: #f0f9eb;
    color: #67c23a;
  }
  &.purple {
    background: #f4f4f5;
    color: #909399;
  }
  &.orange {
    background: #fdf6ec;
    color: #e6a23c;
  }
}

.stat-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: #303133;
  font-family: 'DIN Alternate', sans-serif;
}

/* Charts */
.charts-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  height: 360px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.chart-container {
  width: 100%;
  height: 100%;
}

.list-card {
  overflow: hidden;
}

.card-header {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #303133;
}

.top-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.list-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  font-size: 14px;
}

.rank {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  background: #e2e8f0;
  color: #64748b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  margin-right: 12px;
  font-size: 12px;

  &.rank-1 {
    background: #fee2e2;
    color: #ef4444;
  }
  &.rank-2 {
    background: #ffedd5;
    color: #f97316;
  }
  &.rank-3 {
    background: #fef9c3;
    color: #eab308;
  }
}

.fire-icon {
  margin-right: 4px;
  font-size: 14px;
}

.favicon {
  width: 16px;
  height: 16px;
  margin-right: 10px;
  border-radius: 4px;
  object-fit: contain;
}

.link-url {
  flex: 1;
  color: #3b82f6;
  font-weight: 600;
}

.link-views {
  color: #64748b;
  font-size: 12px;
}
</style>
