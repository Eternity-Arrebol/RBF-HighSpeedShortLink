import { ref, onBeforeUnmount } from 'vue'

let echartsPromise
const getEcharts = async () => {
    if (!echartsPromise) {
        echartsPromise = (async () => {
            const echarts = await import('echarts/core')
            const { LineChart, PieChart, BarChart } = await import('echarts/charts')
            const { TitleComponent, TooltipComponent, LegendComponent, GridComponent } = await import('echarts/components')
            const { CanvasRenderer } = await import('echarts/renderers')

            echarts.use([LineChart, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])
            return echarts
        })()
    }
    return echartsPromise
}

export function useDashboardCharts() {
    const lineChartRef = ref(null)
    const deviceChartRef = ref(null)
    const timeChartRef = ref(null)
    const todayDeviceChartRef = ref(null)
    const todayTimeChartRef = ref(null)

    const lineChartInstance = ref(null)
    const deviceChartInstance = ref(null)
    const timeChartInstance = ref(null)
    const todayDeviceChartInstance = ref(null)
    const todayTimeChartInstance = ref(null)

    const axisNumberFormatter = new Intl.NumberFormat('zh-CN')
    const echartsRef = ref(null)
    const pendingStats = ref(null)
    const pendingTodayStats = ref(null)

    const measureTextWidth = (text, font) => {
        const canvas = measureTextWidth.canvas || (measureTextWidth.canvas = document.createElement('canvas'))
        const ctx = canvas.getContext('2d')
        if (!ctx) return text.length * 8
        ctx.font = font || '12px sans-serif'
        return ctx.measureText(text).width
    }

    const computeTimeChartGridLeft = (values, el) => {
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
            return echartsRef.value?.init(el) ?? null
        } finally {
            el.addEventListener = originalAddEventListener
        }
    }

    const handleLineResize = () => lineChartInstance.value?.resize()
    const handleDeviceResize = () => deviceChartInstance.value?.resize()
    const handleTodayDeviceResize = () => todayDeviceChartInstance.value?.resize()

    const handleTimeResize = () => {
        if (timeChartInstance.value) {
            timeChartInstance.value.resize()
            const option = timeChartInstance.value.getOption()
            const seriesData = option?.series?.[0]?.data || []
            const gridLeft = computeTimeChartGridLeft(seriesData, timeChartRef.value)
            timeChartInstance.value.setOption({ grid: { left: gridLeft } })
        }
    }

    const handleTodayTimeResize = () => {
        if (todayTimeChartInstance.value) {
            todayTimeChartInstance.value.resize()
            const option = todayTimeChartInstance.value.getOption()
            const seriesData = option?.series?.[0]?.data || []
            const gridLeft = computeTimeChartGridLeft(seriesData, todayTimeChartRef.value)
            todayTimeChartInstance.value.setOption({ grid: { left: gridLeft } })
        }
    }

    const removeResizeListeners = () => {
        window.removeEventListener('resize', handleLineResize)
        window.removeEventListener('resize', handleDeviceResize)
        window.removeEventListener('resize', handleTimeResize)
        window.removeEventListener('resize', handleTodayDeviceResize)
        window.removeEventListener('resize', handleTodayTimeResize)
    }

    const disposeCharts = () => {
        lineChartInstance.value?.dispose()
        deviceChartInstance.value?.dispose()
        timeChartInstance.value?.dispose()
        todayDeviceChartInstance.value?.dispose()
        todayTimeChartInstance.value?.dispose()

        lineChartInstance.value = null
        deviceChartInstance.value = null
        timeChartInstance.value = null
        todayDeviceChartInstance.value = null
        todayTimeChartInstance.value = null
    }

    const initCharts = async () => {
        removeResizeListeners()
        disposeCharts()
        echartsRef.value = await getEcharts()

        if (lineChartRef.value) {
            const chart = initEchartsWithPassiveWheel(lineChartRef.value)
            lineChartInstance.value = chart
            if (!chart) return
            chart.setOption({
                title: { text: '近7天访问趋势', left: 'left', textStyle: { fontSize: 14 } },
                tooltip: {
                    trigger: 'item',  // 改为 item，只在数据点触发
                    backgroundColor: 'rgba(255, 255, 255, 0.98)',
                    borderColor: 'rgba(64, 158, 255, 0.25)',
                    borderWidth: 1,
                    textStyle: { color: '#303133' },
                    formatter: (params) => {
                        const day = params.name
                        const seriesName = params.seriesName
                        const value = typeof params.data === 'number' ? params.data : 0
                        return `${day}<br/>${seriesName}: ${axisNumberFormatter.format(value)}`
                    }
                },
                legend: { data: ['PV', 'UV'], right: 0, top: 0 },
                grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
                xAxis: {
                    type: 'category',
                    boundaryGap: false,
                    data: [],
                    axisLabel: {
                        interval: 'auto',  // 自动计算间隔，避免重叠
                        // 或者固定间隔：interval: 1  // 每隔1个显示一个标签
                        fontSize: 11
                    }
                },
                yAxis: { type: 'value' },
                series: [
                    {
                        name: 'PV',
                        type: 'line',
                        smooth: true,
                        data: [],
                        // 显示数据标签，但0值不显示
                        label: {
                            show: true,
                            position: 'top',
                            formatter: (params) => {
                                return params.value === 0 ? '' : params.value
                            },
                            fontSize: 11,
                            color: '#409eff'
                        },
                        // 鼠标悬浮时的样式
                        emphasis: {
                            focus: 'series',
                            label: {
                                show: true,
                                formatter: (params) => {
                                    return params.value === 0 ? '' : params.value
                                },
                                fontSize: 14,
                                fontWeight: 'bold'
                            },
                            itemStyle: {
                                borderColor: '#409eff',
                                borderWidth: 3,
                                shadowBlur: 10,
                                shadowColor: 'rgba(64, 158, 255, 0.5)'
                            }
                        },
                        // 显示所有数据点，并增大触发区域
                        showSymbol: true,
                        symbolSize: 8,
                        areaStyle: {
                            color: new echartsRef.value.graphic.LinearGradient(0, 0, 0, 1, [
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
                        // 显示数据标签，但0值不显示
                        label: {
                            show: true,
                            position: 'top',
                            formatter: (params) => {
                                return params.value === 0 ? '' : params.value
                            },
                            fontSize: 11,
                            color: '#67c23a'
                        },
                        // 鼠标悬浮时的样式
                        emphasis: {
                            focus: 'series',
                            label: {
                                show: true,
                                formatter: (params) => {
                                    return params.value === 0 ? '' : params.value
                                },
                                fontSize: 14,
                                fontWeight: 'bold'
                            },
                            itemStyle: {
                                borderColor: '#67c23a',
                                borderWidth: 3,
                                shadowBlur: 10,
                                shadowColor: 'rgba(103, 194, 58, 0.5)'
                            }
                        },
                        // 显示所有数据点，并增大触发区域
                        showSymbol: true,
                        symbolSize: 8,
                        itemStyle: { color: '#67c23a' }
                    }
                ]
            })
            window.addEventListener('resize', handleLineResize)
        }

        const initPieChart = (elRef, instanceRef, title, resizeHandler) => {
            if (elRef.value) {
                const chart = initEchartsWithPassiveWheel(elRef.value)
                instanceRef.value = chart
                if (!chart) return
                chart.setOption({
                    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
                    tooltip: {
                        trigger: 'item',
                        formatter: '{b}: {c} ({d}%)'  // 显示名称、数值和百分比
                    },
                    legend: { bottom: '0%', left: 'center' },
                    series: [{
                        name: 'Device',
                        type: 'pie',
                        radius: ['40%', '70%'],
                        avoidLabelOverlap: true,  // 改为 true，避免标签重叠
                        itemStyle: {
                            borderRadius: 10,
                            borderColor: '#fff',
                            borderWidth: 2
                        },
                        // 默认显示标签和引导线
                        label: {
                            show: true,
                            formatter: '{b}: {d}%',  // 显示名称和百分比
                            fontSize: 12
                        },
                        labelLine: {
                            show: true,
                            length: 15,
                            length2: 10
                        },
                        // 鼠标悬浮时的效果
                        emphasis: {
                            label: {
                                show: true,
                                fontSize: 16,
                                fontWeight: 'bold',
                                formatter: '{b}\n{c} ({d}%)'  // 显示名称、数值和百分比
                            },
                            itemStyle: {
                                shadowBlur: 20,
                                shadowOffsetX: 0,
                                shadowColor: 'rgba(0, 0, 0, 0.5)'
                            },
                            // 扇区放大效果
                            scaleSize: 8
                        },
                        data: []
                    }]
                })
                window.addEventListener('resize', resizeHandler)
            }
        }

        initPieChart(deviceChartRef, deviceChartInstance, '历史访问设备分布', handleDeviceResize)
        initPieChart(todayDeviceChartRef, todayDeviceChartInstance, '访问设备分布（当天）', handleTodayDeviceResize)

        const initBarChart = (elRef, instanceRef, title, resizeHandler) => {
            if (elRef.value) {
                const chart = initEchartsWithPassiveWheel(elRef.value)
                instanceRef.value = chart
                if (!chart) return
                chart.setOption({
                    title: { text: title, left: 'left', textStyle: { fontSize: 14 } },
                    tooltip: {
                        trigger: 'axis',
                        axisPointer: { type: 'line', lineStyle: { color: 'rgba(64, 158, 255, 0.55)', width: 2 } },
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
                    series: [{
                        name: 'Visits',
                        type: 'bar',
                        barWidth: 24,
                        barCategoryGap: '55%',
                        data: [],
                        itemStyle: {
                            borderRadius: [6, 6, 0, 0],
                            color: new echartsRef.value.graphic.LinearGradient(0, 0, 0, 1, [
                                { offset: 0, color: '#83bff6' },
                                { offset: 0.5, color: '#188df0' },
                                { offset: 1, color: '#188df0' }
                            ])
                        },
                        label: { show: true, position: 'top', color: '#303133', fontSize: 12, formatter: '{c}' }
                    }]
                })
                window.addEventListener('resize', resizeHandler)
            }
        }

        initBarChart(timeChartRef, timeChartInstance, '历史访问时间段分布', handleTimeResize)
        initBarChart(todayTimeChartRef, todayTimeChartInstance, '访问时间段分布（当天）', handleTodayTimeResize)

        if (pendingStats.value) {
            const stats = pendingStats.value
            pendingStats.value = null
            updateCharts(stats)
        }
        if (pendingTodayStats.value) {
            const stats = pendingTodayStats.value
            pendingTodayStats.value = null
            updateTodayCharts(stats)
        }
    }

    const updateCharts = (stats) => {
        if (!stats) return
        if (!lineChartInstance.value && !deviceChartInstance.value && !timeChartInstance.value) {
            pendingStats.value = stats
            return
        }

        if (lineChartInstance.value) {
            const xAxisData = (stats.last7Days || []).map((d) => {
                // 移除年份，只显示 MM-DD
                const dateStr = d.day || ''
                return dateStr.includes('-') && dateStr.length >= 10 ? dateStr.substring(5) : dateStr
            })
            const pvData = (stats.last7Days || []).map((d) => d.pv || 0)
            const uvData = (stats.last7Days || []).map((d) => d.uv || 0)
            lineChartInstance.value.setOption({
                xAxis: { data: xAxisData },
                series: [{ data: pvData }, { data: uvData }]
            })
        }

        if (deviceChartInstance.value) {
            deviceChartInstance.value.setOption({
                series: [{
                    data: (stats.deviceDistribution || []).map((d) => ({
                        value: d.value || 0,
                        name: d.name
                    }))
                }]
            })
        }

        if (timeChartInstance.value) {
            const xAxisData = (stats.timeSlotDistribution || []).map((d) => d.name)
            const seriesData = (stats.timeSlotDistribution || []).map((d) => d.value || 0)
            const gridLeft = computeTimeChartGridLeft(seriesData, timeChartRef.value)
            timeChartInstance.value.setOption({
                grid: { left: gridLeft },
                xAxis: { data: xAxisData },
                series: [{ data: seriesData }]
            })
        }
    }

    const updateTodayCharts = (stats) => {
        if (!stats) return
        if (!todayDeviceChartInstance.value && !todayTimeChartInstance.value) {
            pendingTodayStats.value = stats
            return
        }

        if (todayDeviceChartInstance.value) {
            todayDeviceChartInstance.value.setOption({
                series: [{
                    data: (stats.deviceDistribution || []).map((d) => ({
                        value: d.value || 0,
                        name: d.name
                    }))
                }]
            })
        }

        if (todayTimeChartInstance.value) {
            const xAxisData = (stats.timeSlotDistribution || []).map((d) => d.name)
            const seriesData = (stats.timeSlotDistribution || []).map((d) => d.value || 0)
            const gridLeft = computeTimeChartGridLeft(seriesData, todayTimeChartRef.value)
            todayTimeChartInstance.value.setOption({
                grid: { left: gridLeft },
                xAxis: { data: xAxisData },
                series: [{ data: seriesData }]
            })
        }
    }

    onBeforeUnmount(() => {
        removeResizeListeners()
        disposeCharts()
    })

    return {
        lineChartRef,
        deviceChartRef,
        timeChartRef,
        todayDeviceChartRef,
        todayTimeChartRef,
        initCharts,
        updateCharts,
        updateTodayCharts,
        disposeCharts
    }
}
