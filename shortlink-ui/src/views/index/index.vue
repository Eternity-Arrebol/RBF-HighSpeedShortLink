<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Link, View, Mouse, WindPower, RefreshRight } from '@element-plus/icons-vue'
import linkApi from '@/api/modules/link'
import { useDashboardCharts } from './composables/useDashboardCharts'

const loading = ref(false)
const refreshLoading = ref(false)
const totalLinks = ref(0)
const totalUv = ref(0)
const totalPv = ref(0)
const topLinks = ref([])
const topIps = ref([])
const todayTopIps = ref([])

const defaultFavicon = new URL('@/assets/default_favicon.svg', import.meta.url).href
let destroyed = false

const toYmd = (date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
}
const todayStatsDate = ref(toYmd(new Date()))

const {
    lineChartRef,
    deviceChartRef,
    timeChartRef,
    todayDeviceChartRef,
    todayTimeChartRef,
    initCharts,
    updateCharts,
    updateTodayCharts,
    disposeCharts
} = useDashboardCharts()

const fetchStats = async (params = {}) => {
    try {
        loading.value = true
        const res = await linkApi.getDashboardStats(params)
        if (destroyed) return
        totalLinks.value = res?.totalLinks || 0
        totalUv.value = res?.totalUv || 0
        totalPv.value = res?.totalPv || 0
        topLinks.value = res?.topLinks || []
        topIps.value = res?.topIps || []
        updateCharts(res)
        return res
    } catch (error) {
        console.error(error)
        ElMessage.error('获取统计数据失败')
        throw error
    } finally {
        loading.value = false
    }
}

const fetchTodayCharts = async (params = {}) => {
    try {
        const query = { ...(params || {}) }
        if (todayStatsDate.value) query.date = todayStatsDate.value
        const res = await linkApi.getTodayCharts(query)
        if (destroyed) return
        todayTopIps.value = res?.topIps || []
        updateTodayCharts(res)
        return res
    } catch (error) {
        console.error(error)
        ElMessage.error('获取当天图表数据失败')
        throw error
    }
}

const refreshStats = async () => {
    try {
        refreshLoading.value = true
        await Promise.all([fetchStats({ refresh: true }), fetchTodayCharts({ refresh: true })])
        if (destroyed) return
        ElMessage.success('已刷新')
    } catch (error) {
        console.error(error)
        ElMessage.error('刷新失败')
    } finally {
        refreshLoading.value = false
    }
}

onMounted(() => {
    destroyed = false
    nextTick(() => {
        const run = () => initCharts().catch(() => { })
        if (typeof window !== 'undefined' && typeof window.requestIdleCallback === 'function') {
            window.requestIdleCallback(run, { timeout: 1200 })
        } else {
            window.setTimeout(run, 0)
        }
        Promise.all([fetchStats(), fetchTodayCharts()]).catch(() => { })
    })
})

onBeforeUnmount(() => {
    destroyed = true
    disposeCharts()
})

watch(todayStatsDate, () => {
    if (destroyed) return
    fetchTodayCharts().catch(() => { })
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
                        <div class="stat-icon-wrapper red ">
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
                        <div class="stat-icon-wrapper green">
                            <el-icon>
                                <Mouse />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">累计UV</div>
                            <div class="stat-value">{{ totalUv }}</div>
                        </div>
                    </div>
                    <div class="stat-card glass">
                        <div class="stat-icon-wrapper orange">
                            <el-icon>
                                <WindPower />
                            </el-icon>
                        </div>
                        <div class="stat-details">
                            <div class="stat-label">跳转成功率</div>
                            <div class="stat-value">100%</div>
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
                                <img :src="item.favicon || defaultFavicon" class="favicon" alt="" loading="lazy" />
                                <div class="link-content">
                                    <a :href="item.fullShortUrl" class="link-url" target="_blank">{{ item.fullShortUrl
                                        }}</a>
                                    <el-tooltip v-if="item.description" :content="item.description" placement="top">
                                        <span class="link-desc">{{ item.description.length > 8 ?
                                            item.description.slice(0, 8) + '...' : item.description }}</span>
                                    </el-tooltip>
                                </div>
                                <span class="link-views">PV {{ item.pv || 0 }} / UV {{ item.uv || 0 }}</span>
                            </div>
                        </div>
                    </div>
                    <div class="chart-card glass sub-chart">
                        <div ref="timeChartRef" class="chart-container"></div>
                    </div>
                </div>

                <div class="section-header">
                    <div class="section-title">当天统计</div>
                    <el-date-picker v-model="todayStatsDate" type="date" :clearable="false" value-format="YYYY-MM-DD"
                        format="YYYY-MM-DD" style="width: 140px" />
                </div>
                <div class="charts-row three-equal">
                    <div class="chart-card glass list-card">
                        <div class="card-header">Top 10 访客 IP（当天）</div>
                        <div class="top-list">
                            <div v-for="(item, idx) in todayTopIps" :key="item.name || idx" class="list-item">
                                <span v-if="idx + 1 <= 3" class="fire-icon">🔥</span>
                                <span class="rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
                                <span class="link-url">{{ item.name }}</span>
                                <span class="link-views">{{ item.value }}</span>
                            </div>
                        </div>
                    </div>
                    <div class="chart-card glass sub-chart">
                        <div ref="todayDeviceChartRef" class="chart-container"></div>
                    </div>
                    <div class="chart-card glass sub-chart">
                        <div ref="todayTimeChartRef" class="chart-container"></div>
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

.dashboard-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 0 4px;
}

.toolbar-left {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.toolbar-title {
    font-size: 18px;
    font-weight: 800;
    color: #303133;
}

.section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 4px;
}

.section-title {
    font-size: 16px;
    font-weight: 800;
    color: #303133;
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

    &.red {
        background: #fef0f0;
        color: #f56c6c;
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
    font-size: 0.9rem;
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

.charts-row.three-equal {
    grid-template-columns: repeat(3, 1fr);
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

.link-stats {
    display: flex;
    gap: 8px;
}

.stat-badge {
    display: flex;
    align-items: center;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 600;
}

.stat-badge.pv {
    background: #ecf5ff;
    color: #409eff;
}

.stat-badge.uv {
    background: #f0f9eb;
    color: #67c23a;
}

.stat-label {
    margin-right: 4px;
    opacity: 0.8;
    font-size: 11px;
}

.stat-num {
    font-family: 'DIN Alternate', sans-serif;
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

.link-content {
    flex: 1;
    display: flex;
    align-items: center;
    overflow: hidden;
    margin-right: 12px;
}

.link-content .link-url {
    flex: 0 1 auto;
    margin-right: 8px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.link-desc {
    color: #909399;
    font-size: 12px;
    white-space: nowrap;
    flex: 0 1 auto;
    overflow: hidden;
    text-overflow: ellipsis;
}
</style>
