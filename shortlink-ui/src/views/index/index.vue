<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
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
const topIps = ref([])
const lineChartRef = ref(null)
const deviceChartRef = ref(null)
const timeChartRef = ref(null)
const lineChartInstance = ref(null)
const deviceChartInstance = ref(null)
const timeChartInstance = ref(null)

const defaultFavicon = new URL('@/assets/default_favicon.svg', import.meta.url).href

let destroyed = false

const axisNumberFormatter = new Intl.NumberFormat('zh-CN')
const measureTextWidth = (text, font) => {
    const canvas = measureTextWidth.canvas || (measureTextWidth.canvas = document.createElement('canvas'))
    const ctx = canvas.getContext('2d')
    if (!ctx) return text.length * 8
    ctx.font = font || '12px sans-serif'
    return ctx.measureText(text).width
}

const computeTimeChartGridLeft = (values) => {
    const el = timeChartRef.value
    if (!el) return 56
    const maxValue = Math.max(0, ...(values || []).map((v) => (typeof v === 'number' ? v : Number(v) || 0)))
    const maxLabel = axisNumberFormatter.format(maxValue)
    const maxLabelWidth = measureTextWidth(maxLabel, '12px sans-serif')
    const idealLeft = Math.ceil(maxLabelWidth + 22)
    const minLeft = 56
    const maxLeft = Math.floor(el.clientWidth * 0.45)
    const left = Math.max(minLeft, idealLeft)
    return maxLeft > 0 ? Math.min(left, maxLeft) : left
}

const handleLineResize = () => {
    if (lineChartInstance.value) {
        lineChartInstance.value.resize()
    }
}

const handleDeviceResize = () => {
    if (deviceChartInstance.value) {
        deviceChartInstance.value.resize()
    }
}

const handleTimeResize = () => {
    if (timeChartInstance.value) {
        timeChartInstance.value.resize()
        const option = timeChartInstance.value.getOption()
        const seriesData = option?.series?.[0]?.data || []
        const gridLeft = computeTimeChartGridLeft(seriesData)
        timeChartInstance.value.setOption({ grid: { left: gridLeft } })
    }
}

const removeResizeListeners = () => {
    window.removeEventListener('resize', handleLineResize)
    window.removeEventListener('resize', handleDeviceResize)
    window.removeEventListener('resize', handleTimeResize)
}

const disposeCharts = () => {
    if (lineChartInstance.value) {
        lineChartInstance.value.dispose()
        lineChartInstance.value = null
    }
    if (deviceChartInstance.value) {
        deviceChartInstance.value.dispose()
        deviceChartInstance.value = null
    }
    if (timeChartInstance.value) {
        timeChartInstance.value.dispose()
        timeChartInstance.value = null
    }
}

const initEchartsWithPassiveWheel = (el) => {
    if (!el) return null

    const originalAddEventListener = el.addEventListener
    el.addEventListener = function (type, listener, options) {
        if (type === 'mousewheel' || type === 'wheel') {
            const normalizedOptions =
                options && typeof options === 'object'
                    ? { ...options, passive: true }
                    : { capture: !!options, passive: true }
            return originalAddEventListener.call(this, type, listener, normalizedOptions)
        }
        return originalAddEventListener.call(this, type, listener, options)
    }

    try {
        return echarts.init(el)
    } finally {
        el.addEventListener = originalAddEventListener
    }
}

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

    if (deviceChartInstance.value) {
        deviceChartInstance.value.setOption({
            series: [
                {
                    data: (stats.deviceDistribution || []).map((d) => ({
                        value: d.value || 0,
                        name: d.name
                    }))
                }
            ]
        })
    }

    if (timeChartInstance.value) {
        const xAxisData = (stats.timeSlotDistribution || []).map((d) => d.name)
        const seriesData = (stats.timeSlotDistribution || []).map((d) => d.value || 0)
        const gridLeft = computeTimeChartGridLeft(seriesData)
        timeChartInstance.value.setOption({
            grid: { left: gridLeft },
            xAxis: { data: xAxisData },
            yAxis: {
                axisLabel: {
                    color: '#606266',
                    formatter: (value) => axisNumberFormatter.format(value)
                }
            },
            series: [{ data: seriesData }]
        })
    }
}

const fetchStats = async () => {
    try {
        loading.value = true
        const res = await linkApi.getDashboardStats()
        if (destroyed) return
        totalLinks.value = res?.totalLinks || 0
        todayPv.value = res?.todayPv || 0
        totalPv.value = res?.totalPv || 0
        topLinks.value = res?.topLinks || []
        topIps.value = res?.topIps || []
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
        if (destroyed) return
        totalLinks.value = res?.totalLinks || 0
        todayPv.value = res?.todayPv || 0
        totalPv.value = res?.totalPv || 0
        topLinks.value = res?.topLinks || []
        topIps.value = res?.topIps || []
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
    removeResizeListeners()
    disposeCharts()

    if (lineChartRef.value) {
        const lineChart = initEchartsWithPassiveWheel(lineChartRef.value)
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
        window.addEventListener('resize', handleLineResize)
    }

    // 2. Pie Chart - Device Distribution (Was Access Source)
    if (deviceChartRef.value) {
        const deviceChart = initEchartsWithPassiveWheel(deviceChartRef.value)
        deviceChartInstance.value = deviceChart
        deviceChart.setOption({
            title: { text: '访问设备分布', left: 'center', textStyle: { fontSize: 14 } },
            tooltip: { trigger: 'item' },
            legend: { bottom: '0%', left: 'center' },
            series: [
                {
                    name: 'Device',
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
        window.addEventListener('resize', handleDeviceResize)
    }

    // 3. Bar Chart - Time Slot Distribution (Was Device)
    if (timeChartRef.value) {
        const timeChart = initEchartsWithPassiveWheel(timeChartRef.value)
        timeChartInstance.value = timeChart
        timeChart.setOption({
            title: { text: '访问时间段分布', left: 'left', textStyle: { fontSize: 14 } },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'line',
                    lineStyle: { color: 'rgba(64, 158, 255, 0.55)', width: 2 }
                },
                backgroundColor: 'rgba(255, 255, 255, 0.98)',
                borderColor: 'rgba(64, 158, 255, 0.25)',
                borderWidth: 1,
                textStyle: { color: '#303133' }
            },
            grid: { left: 56, right: 24, bottom: 24, containLabel: true },
            xAxis: {
                type: 'category',
                data: [],
                axisTick: { alignWithLabel: true },
                axisLabel: { color: '#606266' }
            },
            yAxis: {
                type: 'value',
                axisLabel: { color: '#606266', formatter: (value) => axisNumberFormatter.format(value) },
                splitLine: { lineStyle: { color: 'rgba(0, 0, 0, 0.06)' } }
            },
            series: [
                {
                    name: 'Visits',
                    type: 'bar',
                    barWidth: 24,
                    barCategoryGap: '55%',
                    data: [],
                    itemStyle: {
                        borderRadius: [6, 6, 0, 0],
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: '#83bff6' },
                            { offset: 0.5, color: '#188df0' },
                            { offset: 1, color: '#188df0' }
                        ])
                    },
                    label: {
                        show: true,
                        position: 'top',
                        color: '#303133',
                        fontSize: 12,
                        formatter: '{c}'
                    }
                }
            ]
        })
        window.addEventListener('resize', handleTimeResize)
    }
}

onMounted(() => {
    destroyed = false
    nextTick(() => {
        initCharts()
        fetchStats()
    })
})

onBeforeUnmount(() => {
    destroyed = true
    removeResizeListeners()
    disposeCharts()
})
</script>

<template>
    <div class="dashboard-wrapper">
        <div class="dashboard">
            <div class="dashboard-content">
                <!-- Header Stats -->
                <div class="stats-row">
                    <div class="stat-card total-links glass">
                        <div class="stat-icon-wrapper blue">
                            <el-icon>
                                <Link />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">累计短链</div>
                            <div class="stat-value">{{ totalLinks }}</div>
                        </div>
                    </div>
                    <div class="stat-card glass">
                        <div class="stat-icon-wrapper green">
                            <el-icon>
                                <Mouse />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">今日点击</div>
                            <div class="stat-value">{{ todayPv }}</div>
                        </div>
                    </div>
                    <div class="stat-card glass">
                        <div class="stat-icon-wrapper purple">
                            <el-icon>
                                <View />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">累计PV</div>
                            <div class="stat-value">{{ totalPv }}</div>
                        </div>
                    </div>
                    <div class="stat-card glass">
                        <div class="stat-icon-wrapper orange">
                            <el-icon>
                                <Odometer />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">平均耗时</div>
                            <div class="stat-value">{{ avgCost }}</div>
                        </div>
                    </div>
                </div>

                <!-- Charts Row 1 -->
                <div class="charts-row three-cols">
                    <div class="chart-card glass main-chart">
                        <div ref="lineChartRef" class="chart-container"></div>
                    </div>
                    <div class="chart-card glass list-card">
                        <div class="card-header">Top 10 访客 IP</div>
                        <div class="top-list">
                            <div v-for="(item, idx) in topIps" :key="item.name || idx" class="list-item">
                                <span v-if="idx + 1 <= 3" class="fire-icon">🔥</span>
                                <span class="rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
                                <span class="link-url">{{ item.name }}</span>
                                <span class="link-views">{{ item.value }}</span>
                            </div>
                        </div>
                    </div>
                    <div class="chart-card glass sub-chart">
                        <div ref="deviceChartRef" class="chart-container"></div>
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
                                <a :href="item.fullShortUrl" class="link-url" target="_blank">{{ item.fullShortUrl
                                    }}</a>
                                <span class="link-views">PV {{ item.pv || 0 }} / UV {{ item.uv || 0 }}</span>
                            </div>
                        </div>
                    </div>
                    <div class="chart-card glass sub-chart">
                        <div ref="timeChartRef" class="chart-container"></div>
                    </div>
                </div>
            </div>
        </div>

        <div class="floating-refresh">
            <el-button class="floating-refresh-btn" :loading="refreshLoading" circle type="primary"
                @click="refreshStats">
                <el-icon>
                    <RefreshRight />
                </el-icon>
            </el-button>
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

.charts-row.three-cols {
    grid-template-columns: 2fr 1fr 1fr;
}

.charts-row.three-cols .main-chart {
    grid-column: 1 / -1;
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

@media (min-width: 1200px) {
    .charts-row.three-cols .main-chart {
        grid-column: auto;
    }
}

@media (max-width: 1200px) {
    .stats-row {
        grid-template-columns: repeat(2, 1fr);
    }

    .charts-row {
        grid-template-columns: 1fr;
        height: auto;
    }

    .chart-container {
        min-height: 320px;
    }
}

.floating-refresh {
    position: fixed;
    right: 28px;
    bottom: 28px;
    z-index: 50;
}

.floating-refresh-btn {
    width: 56px;
    height: 56px;
    border-radius: 18px;
    background-color: #111827;
    border: 1px solid rgba(255, 255, 255, 0.12);
    box-shadow:
        0 18px 40px rgba(17, 24, 39, 0.35),
        0 8px 18px rgba(17, 24, 39, 0.22);
    transition:
        transform 0.22s ease,
        box-shadow 0.22s ease,
        background-color 0.22s ease,
        border-color 0.22s ease;
}

.floating-refresh-btn :deep(.el-icon) {
    font-size: 20px;
}

.floating-refresh-btn:not(.is-loading):hover {
    transform: translateY(-4px);
    background-color: #0b1220;
    border-color: rgba(64, 158, 255, 0.35);
    box-shadow:
        0 26px 56px rgba(17, 24, 39, 0.4),
        0 10px 26px rgba(64, 158, 255, 0.16);
}

.floating-refresh-btn:not(.is-loading):active {
    transform: translateY(-1px);
}

.floating-refresh-btn:focus-visible {
    outline: none;
    box-shadow:
        0 26px 56px rgba(17, 24, 39, 0.4),
        0 10px 26px rgba(64, 158, 255, 0.16),
        0 0 0 4px rgba(64, 158, 255, 0.28);
}

@media (max-width: 768px) {
    .floating-refresh {
        right: 16px;
        bottom: 18px;
    }

    .floating-refresh-btn {
        width: 52px;
        height: 52px;
        border-radius: 16px;
    }
}
</style>
