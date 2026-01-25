<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DataAnalysis, Link, View, Mouse, Odometer, Monitor } from '@element-plus/icons-vue'
import linkApi from '@/api/modules/link'
import * as echarts from 'echarts'

const router = useRouter()
const loading = ref(false)
const totalLinks = ref(0)
const lineChartRef = ref(null)
const pieChartRef = ref(null)
const barChartRef = ref(null)

const fetchStats = async () => {
  try {
    const res = await linkApi.getShortLinkPage({ pageNum: 1, pageSize: 1 })
    totalLinks.value = res?.total || 0
  } catch (error) {
    console.error(error)
    ElMessage.error('获取统计数据失败')
  }
}

const initCharts = () => {
  // 1. Line Chart - Click Trend
  if (lineChartRef.value) {
    const lineChart = echarts.init(lineChartRef.value)
    lineChart.setOption({
      title: { text: '近7天访问趋势', left: 'left', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: 'PV',
          type: 'line',
          smooth: true,
          data: [120, 132, 101, 134, 90, 230, 210],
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
          data: [220, 182, 191, 234, 290, 330, 310],
          itemStyle: { color: '#67c23a' }
        }
      ]
    })
    window.addEventListener('resize', () => lineChart.resize())
  }

  // 2. Pie Chart - Access Source
  if (pieChartRef.value) {
    const pieChart = echarts.init(pieChartRef.value)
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
          data: [
            { value: 300, name: '0-6点' },
            { value: 735, name: '6-12点' },
            { value: 580, name: '12-18点' },
            { value: 484, name: '18-24点' }
          ]
        }
      ]
    })
    window.addEventListener('resize', () => pieChart.resize())
  }

  // 3. Bar Chart - Device Distribution
  if (barChartRef.value) {
    const barChart = echarts.init(barChartRef.value)
    barChart.setOption({
      title: { text: '访问设备分布', left: 'left', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: ['iOS', 'Android', 'Windows', 'MacOS', 'Linux'],
        axisTick: { alignWithLabel: true }
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: 'Direct',
          type: 'bar',
          barWidth: '60%',
          data: [320, 332, 301, 334, 390],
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
  fetchStats()
  initCharts()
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
            <div class="stat-value">2,845</div>
          </div>
        </div>
        <div class="stat-card glass">
          <div class="stat-icon-wrapper purple">
            <el-icon><View /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">累计PV</div>
            <div class="stat-value">182.5K</div>
          </div>
        </div>
        <div class="stat-card glass">
          <div class="stat-icon-wrapper orange">
            <el-icon><Odometer /></el-icon>
          </div>
          <div class="stat-details">
            <div class="stat-label">平均耗时</div>
            <div class="stat-value">124ms</div>
          </div>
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
          <div ref="barChartRef" class="chart-container"></div>
        </div>
        <div class="chart-card glass list-card">
          <div class="card-header">Top 5 热门短链</div>
          <div class="top-list">
            <div v-for="i in 5" :key="i" class="list-item">
              <span v-if="i <= 3" class="fire-icon">🔥</span>
              <span class="rank" :class="'rank-' + i">{{ i }}</span>
              <a href="#" class="link-url" target="_blank">https://n.cn/xY7z{{ i }}</a>
              <span class="link-views">{{ 1000 - i * 50 }} 访问</span>
            </div>
          </div>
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
  grid-template-columns: repeat(4, 1fr);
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
