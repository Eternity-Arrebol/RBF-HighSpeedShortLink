import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Link, View, Mouse, WindPower, RefreshRight } from '@element-plus/icons-vue'
import { linkApi } from '@/api/api'
import { useDashboardCharts } from './composables/useDashboardCharts'

export const useDashboardPage = () => {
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

    return {
        loading,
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
    }
}
