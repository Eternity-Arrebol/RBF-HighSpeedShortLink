import { onMounted, reactive, ref, h, computed, shallowRef } from 'vue'
import { ElNotification, ElButton } from 'element-plus'
import {
    CopyDocument,
    Delete,
    Edit,
    Plus,
    RefreshRight,
    Search,
    Warning
} from '@element-plus/icons-vue'
import { linkApi } from '@/api/api'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import defaultFavicon from '@/assets/default_favicon.svg'

const dateShortcuts = [
    {
        text: '1天',
        value: () => {
            const date = new Date()
            date.setTime(date.getTime() + 3600 * 1000 * 24)
            return date
        }
    },
    {
        text: '3天',
        value: () => {
            const date = new Date()
            date.setTime(date.getTime() + 3600 * 1000 * 24 * 3)
            return date
        }
    },
    {
        text: '1周',
        value: () => {
            const date = new Date()
            date.setTime(date.getTime() + 3600 * 1000 * 24 * 7)
            return date
        }
    },
    {
        text: '1个月',
        value: () => {
            const date = new Date()
            date.setMonth(date.getMonth() + 1)
            return date
        }
    }
]

export const useLinkPage = () => {
    const tableData = shallowRef([])
    const total = ref(0)
    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('创建短链接')
    const formRef = ref()
    const formData = reactive({
        fullShortUrl: '',
        protocol: 'http://',
        originUrl: '',
        description: '',
        validDateType: 0,
        validDate: null,
        enableStatus: 0
    })

    const deleteVisible = ref(false)
    const deleteTarget = ref(null)
    const deleteLoading = ref(false)

    const rules = {
        originUrl: [{ required: true, message: '请输入跳转链接', trigger: 'blur' }],
        description: [{ max: 50, message: '描述长度不能超过 50 个字符', trigger: 'change' }],
        validDate: [
            {
                validator: (_rule, value, callback) => {
                    if (formData.validDateType === 1 && !value) {
                        callback(new Error('请选择失效时间'))
                        return
                    }
                    callback()
                },
                trigger: 'change'
            }
        ]
    }

    const getList = async () => {
        try {
            const res = await linkApi.getShortLinkPage(queryParams)
            tableData.value = Array.isArray(res?.records) ? res.records : []
            total.value = res?.total || 0
        } catch (error) {
            console.error(error)
            ElNotification.error({ title: '错误', message: error.msg || '获取列表失败' })
        }
    }

    const handleSortChange = ({ prop, order }) => {
        queryParams.orderDes = undefined
        queryParams.orderAsc = undefined
        if (prop === 'clickNum') {
            if (order === 'descending') {
                queryParams.orderDes = 'click_num'
            } else if (order === 'ascending') {
                queryParams.orderAsc = 'click_num'
            }
            getList()
        }
    }

    const handleSizeChange = (val) => {
        queryParams.pageSize = val
        getList()
    }
    const handleCurrentChange = (val) => {
        queryParams.pageNum = val
        getList()
    }

    const resetForm = () => {
        formData.fullShortUrl = ''
        formData.protocol = 'http://'
        formData.originUrl = ''
        formData.description = ''
        formData.validDateType = 0
        formData.validDate = null
        formData.enableStatus = 0
        if (formRef.value) formRef.value.resetFields()
    }

    const handleAdd = () => {
        dialogTitle.value = '创建短链接'
        dialogVisible.value = true
        resetForm()
    }

    const handleEdit = (row) => {
        dialogTitle.value = '编辑短链接'
        dialogVisible.value = true
        formData.fullShortUrl = row.fullShortUrl

        const url = row.originUrl || ''
        if (url.startsWith('https://')) {
            formData.protocol = 'https://'
            formData.originUrl = url.replace('https://', '')
        } else if (url.startsWith('http://')) {
            formData.protocol = 'http://'
            formData.originUrl = url.replace('http://', '')
        } else {
            formData.protocol = 'http://'
            formData.originUrl = url
        }

        formData.description = row.description
        formData.validDateType = row.validDateType
        formData.validDate = row.validDate || null
        formData.enableStatus = row.enableStatus === 2 ? 1 : row.enableStatus
    }
    const confirmLoading = ref(false)

    const copyText = async (text) => {
        try {
            if (navigator.clipboard && window.isSecureContext) {
                await navigator.clipboard.writeText(text)
            } else {
                const input = document.createElement('input')
                input.value = text
                document.body.appendChild(input)
                input.select()
                document.execCommand('copy')
                document.body.removeChild(input)
            }
            ElNotification.success({ title: '成功', message: '已复制到剪贴板' })
        } catch (error) {
            console.log('复制失败:{}', error);
            ElNotification.error({ title: '错误', message: '复制失败，请手动复制' })
        }
    }

    const handleSubmit = async () => {
        if (!formRef.value) return

        await formRef.value.validate(async (valid) => {
            if (valid) {
                confirmLoading.value = true
                try {
                    const fullOriginUrl = formData.protocol + formData.originUrl
                    const payload = {
                        fullShortUrl: formData.fullShortUrl,
                        originUrl: fullOriginUrl,
                        description: formData.description,
                        validDateType: formData.validDateType,
                        validDate: formData.validDateType === 1 ? formData.validDate : null,
                        enableStatus: formData.enableStatus
                    }

                    if (formData.fullShortUrl) {
                        await linkApi.updateShortLink(payload)
                        ElNotification.success({ title: '成功', message: '更新成功' })
                    } else {
                        const created = await linkApi.createShortLink(payload)
                        let notifyInstance = null
                        notifyInstance = ElNotification.success({
                            title: '创建成功',
                            message: h('div', [
                                h('p', { style: 'margin-bottom: 8px' }, created?.fullShortUrl || '未知链接'),
                                h(
                                    ElButton,
                                    {
                                        size: 'small',
                                        type: 'primary',
                                        onClick: () => {
                                            copyText(created?.fullShortUrl)
                                            notifyInstance?.close()
                                        }
                                    },
                                    () => '点击复制'
                                )
                            ]),
                            duration: 3000
                        })
                    }
                    dialogVisible.value = false
                    getList()
                } catch (error) {
                    console.error(error)
                    ElNotification.error({
                        title: '错误',
                        message: error.msg || (formData.fullShortUrl ? '更新失败' : '创建失败')
                    })
                } finally {
                    confirmLoading.value = false
                }
            }
        })
    }

    const handleDeleteClick = (row) => {
        deleteTarget.value = row
        deleteVisible.value = true
    }

    const confirmDelete = async () => {
        if (!deleteTarget.value) return
        deleteLoading.value = true
        try {
            await linkApi.deleteShortLink(deleteTarget.value.fullShortUrl)
            ElNotification.success({ title: '成功', message: '删除成功' })
            deleteVisible.value = false
            getList()
        } catch (error) {
            console.error(error)
            ElNotification.error({ title: '错误', message: error.msg || '删除失败' })
        } finally {
            deleteLoading.value = false
        }
    }

    const refresh = () => {
        getList()
    }

    const handlePaste = (event) => {
        const text = event.clipboardData.getData('text')
        if (text.startsWith('http://')) {
            event.preventDefault()
            formData.protocol = 'http://'
            formData.originUrl = text.replace('http://', '')
        } else if (text.startsWith('https://')) {
            event.preventDefault()
            formData.protocol = 'https://'
            formData.originUrl = text.replace('https://', '')
        }
    }

    const fetchTitle = async () => {
        if (!formData.originUrl) return
        const fullOriginUrl = formData.protocol + formData.originUrl
        try {
            const title = await linkApi.getTitleByUrl(fullOriginUrl)
            if (title) {
                formData.description = title
            } else {
                ElNotification.warning({ title: '提示', message: '自动获取标题失败，请手动输入' })
            }
        } catch (error) {
            console.error('Failed to fetch title:', error)
            ElNotification.warning({ title: '提示', message: '自动获取标题失败' })
        }
    }

    const disabledDate = (time) => {
        return time.getTime() < Date.now() - 8.64e7
    }

    const datePart = computed({
        get: () => formData.validDate ? formData.validDate.split(' ')[0] : '',
        set: (val) => {
            const currentTime = timePart.value || '00:00'
            formData.validDate = val ? `${val} ${currentTime}:00` : null
        }
    })

    const timePart = computed({
        get: () => {
            if (!formData.validDate) return ''
            const parts = formData.validDate.split(' ')
            if (parts.length > 1) return parts[1].substring(0, 5)
            return ''
        },
        set: (val) => {
            const currentDate = datePart.value
            if (currentDate && val) {
                formData.validDate = `${currentDate} ${val}:00`
            }
        }
    })

    onMounted(() => {
        const run = () => {
            getList()
        }

        if (typeof window !== 'undefined' && typeof window.requestIdleCallback === 'function') {
            window.requestIdleCallback(run, { timeout: 800 })
            return
        }
        window.setTimeout(run, 0)
    })

    return {
        tableData,
        total,
        queryParams,
        dateShortcuts,
        dialogVisible,
        dialogTitle,
        formRef,
        formData,
        deleteVisible,
        deleteLoading,
        rules,
        getList,
        handleSortChange,
        handleSizeChange,
        handleCurrentChange,
        resetForm,
        handleAdd,
        handleEdit,
        confirmLoading,
        handleSubmit,
        handleDeleteClick,
        confirmDelete,
        refresh,
        copyText,
        handlePaste,
        fetchTitle,
        disabledDate,
        datePart,
        timePart,
        zhCn,
        defaultFavicon,
        CopyDocument,
        Delete,
        Edit,
        Plus,
        RefreshRight,
        Search,
        Warning
    }
}
