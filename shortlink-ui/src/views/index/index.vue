<script setup>
import { useDashboardPage } from './index.js'

const {
    refreshLoading,
    totalLinks,
    totalUv,
    totalPv,
    topLinks,
    topIps,
    todayTopIps,
    defaultFavicon,
    todayStatsDate,
    lineChartRef,
    deviceChartRef,
    timeChartRef,
    todayDeviceChartRef,
    todayTimeChartRef,
    refreshStats,
    Link,
    View,
    Mouse,
    WindPower,
    RefreshRight
} = useDashboardPage()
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

<style scoped lang="scss" src="./index.scss"></style>
