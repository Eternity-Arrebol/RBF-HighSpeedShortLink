<script setup>
import { onMounted, reactive, ref, h, computed } from 'vue'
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
import linkApi from '@/api/modules/link'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import defaultFavicon from '@/assets/default_favicon.svg'

const tableData = ref([])
const total = ref(0)
const queryParams = reactive({
    pageNum: 1,
    pageSize: 10
})

// Date Picker Shortcuts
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

// Create / Edit Dialog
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

// Delete Dialog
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
        tableData.value = res?.records || []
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

const handleAdd = () => {
    dialogTitle.value = '创建短链接'
    dialogVisible.value = true
    resetForm()
}

const handleEdit = (row) => {
    dialogTitle.value = '编辑短链接'
    dialogVisible.value = true
    formData.fullShortUrl = row.fullShortUrl

    // Split protocol and path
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

// Delete Logic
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

const copyText = async (text) => {
    try {
        if (navigator.clipboard && window.isSecureContext) {
            await navigator.clipboard.writeText(text)
        } else {
            // 兜底方案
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
            // 自动获取标题失败
            ElNotification.warning({ title: '提示', message: '自动获取标题失败，请手动输入' })
        }
    } catch (error) {
        console.error('Failed to fetch title:', error)
        ElNotification.warning({ title: '提示', message: '自动获取标题失败' })
    }
}

const disabledDate = (time) => {
    return time.getTime() < Date.now() - 8.64e7 // Disable dates before today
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
    getList()
})
</script>

<template>
    <div class="page">
        <el-config-provider :locale="zhCn">
            <div class="top glass">
                <div class="top-left">
                    <div class="title">短链接管理</div>
                    <div class="desc">创建、编辑、删除短链接，支持复制与跳转</div>
                </div>
                <div class="top-right">
                    <el-input v-model="queryParams.keyword" placeholder="搜索..." :prefix-icon="Search" clearable
                        class="search-input" @keyup.enter="getList" />
                    <el-button type="success" :icon="Search" @click="getList" circle size="small"></el-button>
                    <el-button type="primary" :icon="Plus" class="create-btn" @click="handleAdd">创建</el-button>
                    <el-tooltip content="刷新" placement="top">
                        <el-button circle :icon="RefreshRight" @click="refresh" />
                    </el-tooltip>
                </div>
            </div>

            <div class="table glass">
                <el-table :data="tableData" style="width: 100%" border row-key="id" class="custom-table"
                    @sort-change="handleSortChange">
                    <el-table-column label="短链接信息" min-width="200" prop="createTime">
                        <template #default="scope">
                            <div class="info-cell">
                                <div class="info-icon">
                                    <el-avatar shape="square" :size="30" :src="scope.row.favicon || defaultFavicon" />
                                </div>
                                <div class="info-content">
                                    <div class="info-title">{{ scope.row.description || '暂无描述' }}</div>
                                    <div class="info-time">{{ scope.row.createTime }}</div>
                                </div>
                            </div>
                        </template>
                    </el-table-column>
                    <el-table-column label="短链接网址" min-width="300">
                        <template #default="scope">
                            <div class="link-cell">
                                <div class="short-url-wrapper">
                                    <a class="short-url" :href="scope.row.fullShortUrl" target="_blank">{{
                                        scope.row.fullShortUrl
                                    }}</a>
                                    <el-icon class="copy-icon" @click.stop="copyText(scope.row.fullShortUrl)">
                                        <CopyDocument />
                                    </el-icon>
                                </div>
                                <el-tooltip placement="top" :show-after="500">
                                    <template #content>
                                        <div style="max-width: 300px; word-break: break-all">
                                            {{ scope.row.originUrl }}
                                        </div>
                                    </template>
                                    <div class="origin-url">{{ scope.row.originUrl }}</div>
                                </el-tooltip>
                            </div>
                        </template>
                    </el-table-column>
                    <el-table-column prop="clickNum" label="点击量" width="100" align="center" sortable="custom">
                        <template #default="scope">
                            <span class="click-num">{{ scope.row.clickNum || 0 }}</span>
                        </template>
                    </el-table-column>
                    <el-table-column label="状态" width="100" align="center">
                        <template #default="scope">
                            <el-tag :type="scope.row.enableStatus === 0
                                ? 'success'
                                : scope.row.enableStatus === 2
                                    ? 'warning'
                                    : 'danger'
                                " effect="light" round>
                                {{
                                    scope.row.enableStatus === 0
                                        ? '启用'
                                        : scope.row.enableStatus === 2
                                            ? '已过期'
                                            : '禁用'
                                }}
                            </el-tag>
                        </template>
                    </el-table-column>
                    <el-table-column label="有效期" width="160" align="center">
                        <template #default="scope">
                            <span v-if="scope.row.validDateType === 0" class="valid-forever">永久有效</span>
                            <span v-else class="date">{{ scope.row.validDate }}</span>
                        </template>
                    </el-table-column>

                    <el-table-column label="操作" width="100" fixed="right" align="center">
                        <template #default="scope">
                            <div class="action-cell">
                                <el-tooltip content="编辑" placement="top">
                                    <el-button type="primary" link :icon="Edit" @click="handleEdit(scope.row)" />
                                </el-tooltip>
                                <el-tooltip content="删除" placement="top">
                                    <el-button type="danger" link :icon="Delete"
                                        @click="handleDeleteClick(scope.row)" />
                                </el-tooltip>
                            </div>
                        </template>
                    </el-table-column>
                </el-table>

                <div class="pagination">
                    <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
                        :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper" :total="total"
                        background small @size-change="handleSizeChange" @current-change="handleCurrentChange" />
                </div>
            </div>

            <!-- Create / Edit Dialog -->
            <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close align-center
                class="gorgeous-dialog" @close="resetForm">
                <el-form ref="formRef" :model="formData" :rules="rules" label-width="90px" class="dialog-form">
                    <el-form-item label="跳转链接" prop="originUrl">
                        <div class="url-input-group">
                            <el-select v-model="formData.protocol" class="protocol-select" placeholder="协议">
                                <el-option label="http://" value="http://" />
                                <el-option label="https://" value="https://" />
                            </el-select>
                            <el-input v-model="formData.originUrl" placeholder="example.com/very/long/url"
                                class="url-input" @paste="handlePaste" @blur="fetchTitle" />
                        </div>
                    </el-form-item>
                    <el-form-item label="描述" prop="description">
                        <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述信息（最多50字）"
                            maxlength="50" show-word-limit resize="none" />
                    </el-form-item>
                    <el-form-item label="有效期">
                        <el-radio-group v-model="formData.validDateType" class="custom-radio">
                            <el-radio :value="0">永久</el-radio>
                            <el-radio :value="1">自定义</el-radio>
                        </el-radio-group>
                    </el-form-item>
                    <el-form-item v-if="formData.validDateType === 1" label="失效时间" prop="validDate">
                        <div style="display: flex; gap: 10px; width: 100%;">
                            <el-date-picker v-model="datePart" type="date" placeholder="选择日期" value-format="YYYY-MM-DD"
                                :disabled-date="disabledDate" :shortcuts="dateShortcuts" style="flex: 1"
                                popper-class="small-date-popper" />
                            <el-time-select v-model="timePart" start="00:00" step="00:30" end="23:30" placeholder="选择时间"
                                style="width: 140px" />
                        </div>
                    </el-form-item>
                    <el-form-item v-if="formData.fullShortUrl" label="状态" prop="enableStatus">
                        <el-switch v-model="formData.enableStatus" :active-value="0" :inactive-value="1"
                            active-text="启用" inactive-text="禁用" inline-prompt
                            style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949" />
                    </el-form-item>
                </el-form>
                <template #footer>
                    <div class="dialog-footer">
                        <el-button @click="dialogVisible = false">取消</el-button>
                        <el-button type="primary" :loading="confirmLoading" @click="handleSubmit">确定</el-button>
                    </div>
                </template>
            </el-dialog>

            <!-- Delete Confirmation Dialog -->
            <el-dialog v-model="deleteVisible" title="删除确认" width="400px" align-center class="delete-dialog"
                :show-close="false">
                <div class="delete-content">
                    <div class="delete-icon">
                        <el-icon>
                            <Warning />
                        </el-icon>
                    </div>
                    <div class="delete-text">
                        <h3>确定要删除该短链接吗？</h3>
                        <p>删除后无法恢复，且该链接将立即失效。</p>
                    </div>
                </div>
                <template #footer>
                    <div class="dialog-footer center">
                        <el-button @click="deleteVisible = false">取消</el-button>
                        <el-button type="danger" :loading="deleteLoading" @click="confirmDelete">确认删除</el-button>
                    </div>
                </template>
            </el-dialog>
        </el-config-provider>
    </div>
</template>

<style scoped lang="scss">
.page {
    height: 100%;
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.top {
    padding: 16px 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.6);
}

.top-left {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.title {
    font-size: 1.25rem;
    font-weight: 800;
    color: var(--app-text);
    letter-spacing: -0.5px;
}

.desc {
    font-size: 0.8rem;
    color: var(--app-text-3);
}

.top-right {
    display: flex;
    align-items: center;
    gap: 12px;
}

.search-input {
    width: 280px;
    transition: width 0.3s;

    &:focus-within {
        width: 320px;
    }
}

.table {
    flex: 1;
    padding: 20px;
    overflow: hidden;
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.04);
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(10px);
    display: flex;
    flex-direction: column;
    border: 1px solid rgba(255, 255, 255, 0.6);
}

.pagination {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
}

.info-cell {
    display: flex;
    align-items: center;
    gap: 12px;
}

.info-icon {
    flex-shrink: 0;
}

.info-icon :deep(.el-avatar) {
    --el-avatar-bg-color: transparent;
    background-color: transparent;
}

.info-content {
    display: flex;
    flex-direction: column;
    gap: 4px;
    overflow: hidden;
}

.info-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--app-text);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.info-time {
    font-size: 12px;
    color: var(--app-text-3);
}

.link-cell {
    display: flex;
    flex-direction: column;
    gap: 4px;
    overflow: hidden;
}

.short-url-wrapper {
    display: flex;
    align-items: center;
    gap: 8px;

    .copy-icon {
        cursor: pointer;
        font-size: 14px;
        color: var(--app-text-3);
        opacity: 0;
        transition: all 0.2s;

        &:hover {
            color: var(--el-color-primary);
            transform: scale(1.1);
        }
    }

    &:hover .copy-icon {
        opacity: 1;
    }
}

.short-url {
    font-size: 13px;
    color: var(--el-color-primary);
    text-decoration: none;
    font-weight: 500;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;

    &:hover {
        text-decoration: underline;
    }
}

.origin-url {
    font-size: 12px;
    color: var(--app-text-3);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.click-num {
    font-family: 'DIN Alternate', sans-serif;
    font-weight: 700;
    font-size: 16px;
    color: var(--app-text);
}

.status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    margin: 0 auto;

    &.active {
        background: #10b981;
        box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.1);
    }

    &.inactive {
        background: #ef4444;
        box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.1);
    }
}

.valid-forever {
    color: #10b981;
    font-size: 12px;
    font-weight: 500;
}

.date {
    color: var(--app-text-3);
    font-size: 0.8rem;
    font-family: 'JetBrains Mono', monospace;
}

.action-cell {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 8px;
}

/* Dialog Styles */
.url-input-group {
    display: flex;
    width: 100%;
    gap: 8px;
}

.protocol-select {
    flex: 0 0 110px;
    width: 110px;
}

.url-input {
    flex: 1;
}

/* Delete Dialog Content */
.delete-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 10px 0;
    gap: 16px;
}

.delete-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #fef2f2;
    color: #ef4444;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
}

.delete-text h3 {
    font-size: 16px;
    font-weight: 700;
    color: #1f2937;
    margin-bottom: 8px;
}

.delete-text p {
    font-size: 14px;
    color: #6b7280;
}

.dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;

    &.center {
        justify-content: center;
    }
}

/* Custom Table Overrides */
:deep(.el-table) {
    border-radius: 12px;
    overflow: hidden;
    --el-table-header-bg-color: #f8fafc;
    --el-table-row-hover-bg-color: #f1f5f9;
}

:deep(.el-table th.el-table__cell) {
    font-weight: 600;
    color: #475569;
    height: 48px;
}

:deep(.el-table td.el-table__cell) {
    padding: 12px 0;
}

/* Dialog Global Overrides */
:deep(.gorgeous-dialog) {
    border-radius: 20px;
    overflow: hidden;
    box-shadow:
        0 20px 25px -5px rgba(0, 0, 0, 0.1),
        0 10px 10px -5px rgba(0, 0, 0, 0.04);

    .el-dialog__header {
        margin: 0;
        padding: 20px 24px;
        border-bottom: 1px solid #f1f5f9;

        .el-dialog__title {
            font-weight: 700;
            font-size: 18px;
        }
    }

    .el-dialog__body {
        padding: 24px;
    }

    .el-dialog__footer {
        padding: 16px 24px;
        background: #f8fafc;
        border-top: 1px solid #f1f5f9;
    }
}

:deep(.delete-dialog) {
    border-radius: 20px;

    .el-dialog__header {
        display: none;
    }

    .el-dialog__body {
        padding: 32px 24px 24px;
    }
}
</style>
