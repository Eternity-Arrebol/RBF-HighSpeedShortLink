<script setup>
import { useLinkPage } from './index.js'
import { useResponsive } from '@/composables/useResponsive'

const { isMobile } = useResponsive()
const {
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
} = useLinkPage()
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
                <el-table v-if="!isMobile" :data="tableData" style="width: 100%" border row-key="id"
                    class="custom-table" @sort-change="handleSortChange">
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

                <!-- Mobile Card List -->
                <div v-else class="mobile-list">
                    <div v-for="item in tableData" :key="item.id" class="mobile-card">
                        <div class="card-header">
                            <div class="card-info">
                                <el-avatar shape="square" :size="32" :src="item.favicon || defaultFavicon" />
                                <div class="card-title-group">
                                    <div class="card-title">{{ item.description || '暂无描述' }}</div>
                                    <div class="card-time">{{ item.createTime }}</div>
                                </div>
                            </div>
                            <div class="card-status">
                                <el-tag
                                    :type="item.enableStatus === 0 ? 'success' : item.enableStatus === 2 ? 'warning' : 'danger'"
                                    size="small" round>
                                    {{ item.enableStatus === 0 ? '启用' : item.enableStatus === 2 ? '已过期' : '禁用' }}
                                </el-tag>
                            </div>
                        </div>
                        <div class="card-content">
                            <div class="url-item">
                                <div class="url-label">短链</div>
                                <div class="url-value">
                                    <a :href="item.fullShortUrl" target="_blank" class="short-url-link">{{
                                        item.fullShortUrl }}</a>
                                    <el-icon class="copy-icon" @click.stop="copyText(item.fullShortUrl)">
                                        <CopyDocument />
                                    </el-icon>
                                </div>
                            </div>
                            <div class="url-item">
                                <div class="url-label">原链</div>
                                <div class="url-value origin-url">{{ item.originUrl }}</div>
                            </div>
                        </div>
                        <div class="card-footer">
                            <div class="card-stats">
                                <span class="stat-item">点击量: <strong>{{ item.clickNum || 0 }}</strong></span>
                                <span class="stat-item">有效期: <strong>{{ item.validDateType === 0 ? '永久' : item.validDate
                                        }}</strong></span>
                            </div>
                            <div class="card-actions">
                                <el-button type="primary" link :icon="Edit" @click="handleEdit(item)">编辑</el-button>
                                <el-button type="danger" link :icon="Delete"
                                    @click="handleDeleteClick(item)">删除</el-button>
                            </div>
                        </div>
                    </div>
                    <el-empty v-if="tableData.length === 0" description="暂无数据" />
                </div>

                <div class="pagination">
                    <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
                        :page-sizes="[10, 20, 50, 100]"
                        :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
                        :total="total" background small @size-change="handleSizeChange"
                        @current-change="handleCurrentChange" />
                </div>
            </div>

            <!-- Create / Edit Dialog -->
            <el-dialog v-model="dialogVisible" :title="dialogTitle" :width="isMobile ? '95%' : '680px'" destroy-on-close
                align-center class="gorgeous-dialog" @close="resetForm">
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

<style scoped lang="scss" src="./index.scss"></style>
