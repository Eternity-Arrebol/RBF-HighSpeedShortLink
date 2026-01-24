<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CopyDocument, Delete, Edit, Link, Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import linkApi from '@/api/modules/link'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const keyword = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('创建短链接')
const formRef = ref()
const formData = reactive({
  fullShortUrl: '',
  originUrl: '',
  description: '',
  validDateType: 0,
  validDate: null,
  enableStatus: 0
})

const rules = {
  originUrl: [{ required: true, message: '请输入原始链接', trigger: 'blur' }],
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
  loading.value = true
  try {
    const res = await linkApi.getShortLinkPage(queryParams)
    tableData.value = res?.records || []
    total.value = res?.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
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
  formData.originUrl = row.originUrl
  formData.description = row.description
  formData.validDateType = row.validDateType
  formData.validDate = row.validDate || null
  formData.enableStatus = row.enableStatus
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const payload = {
          fullShortUrl: formData.fullShortUrl,
          originUrl: formData.originUrl,
          description: formData.description,
          validDateType: formData.validDateType,
          validDate: formData.validDateType === 1 ? formData.validDate : null,
          enableStatus: formData.enableStatus
        }

        if (formData.fullShortUrl) {
          await linkApi.updateShortLink(payload)
          ElMessage.success('更新成功')
        } else {
          const created = await linkApi.createShortLink(payload)
          ElMessage.success('创建成功')
          if (created?.fullShortUrl) {
            await copyText(created.fullShortUrl)
          }
        }
        dialogVisible.value = false
        getList()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const resetForm = () => {
  formData.fullShortUrl = ''
  formData.originUrl = ''
  formData.description = ''
  formData.validDateType = 0
  formData.validDate = null
  formData.enableStatus = 0
  if (formRef.value) formRef.value.resetFields()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该短链接吗？删除后无法恢复。', '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await linkApi.deleteShortLink(row.fullShortUrl)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error(error)
    }
  })
}

const refresh = () => {
  getList()
}

const filteredData = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  if (!k) return tableData.value
  return tableData.value.filter((row) => {
    return (
      String(row.fullShortUrl || '').toLowerCase().includes(k) ||
      String(row.originUrl || '').toLowerCase().includes(k) ||
      String(row.description || '').toLowerCase().includes(k)
    )
  })
})

const copyText = async (text) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

onMounted(() => {
  getList()
})
</script>

<template>
  <div class="page">
    <div class="top glass">
      <div class="top-left">
        <div class="title">短链接管理</div>
        <div class="desc">创建、编辑、删除短链接，支持复制与跳转</div>
      </div>
      <div class="top-right">
        <el-input v-model="keyword" placeholder="搜索：短链接 / 原始链接 / 描述" :prefix-icon="Search" clearable style="width: 320px" />
        <el-button type="primary" :icon="Plus" @click="handleAdd">创建短链接</el-button>
        <el-tooltip content="刷新" placement="top">
          <el-button circle :icon="RefreshRight" @click="refresh" />
        </el-tooltip>
      </div>
    </div>

    <div class="table glass">
      <el-table :data="filteredData" v-loading="loading" style="width: 100%" border>
        <el-table-column label="短链接" min-width="260">
          <template #default="scope">
            <div class="short-cell">
              <el-icon class="short-icon"><Link /></el-icon>
              <a class="short-link" :href="scope.row.fullShortUrl" target="_blank">{{ scope.row.fullShortUrl }}</a>
              <el-button link type="primary" :icon="CopyDocument" @click="copyText(scope.row.fullShortUrl)" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="originUrl" label="原始链接" min-width="320" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
        <el-table-column prop="clickNum" label="点击" width="90" align="center">
          <template #default="scope">
            <el-tag type="info" effect="plain" round>{{ scope.row.clickNum || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.enableStatus === 0 ? 'success' : 'danger'" effect="dark">
              {{ scope.row.enableStatus === 0 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="180" align="center">
          <template #default="scope">
            <span v-if="scope.row.validDateType === 0">永久</span>
            <span v-else class="date">{{ scope.row.validDate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="580px" @close="resetForm" destroy-on-close align-center>
      <div class="dialog-tip">提示：永久短链不需要填写失效时间</div>
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="96px" class="dialog-form">
        <el-form-item label="原始链接" prop="originUrl">
          <el-input v-model="formData.originUrl" placeholder="https://example.com/very/long/url" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" placeholder="可选：便于管理" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-radio-group v-model="formData.validDateType">
            <el-radio :value="0">永久</el-radio>
            <el-radio :value="1">自定义</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="formData.validDateType === 1" label="失效时间" prop="validDate">
          <el-date-picker
            v-model="formData.validDate"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="formData.fullShortUrl" label="状态" prop="enableStatus">
          <el-switch
            v-model="formData.enableStatus"
            :active-value="0"
            :inactive-value="1"
            active-text="启用"
            inactive-text="禁用"
            inline-prompt
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.page {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.top {
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: var(--shadow-sm);
}

.top-left {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.title {
  font-size: 16px;
  font-weight: 900;
}

.desc {
  font-size: 12px;
  color: var(--app-text-3);
}

.top-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table {
  flex: 1;
  padding: 16px;
  overflow: hidden;
  box-shadow: var(--shadow-md);
}

.pagination {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

.short-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.short-icon {
  color: var(--el-color-primary);
}

.short-link {
  color: var(--el-color-primary);
  font-weight: 800;
}

.short-link:hover {
  text-decoration: underline;
}

.date {
  color: var(--app-text-3);
  font-size: 12px;
}

.dialog-form {
  padding-top: 6px;
}

.dialog-tip {
  margin-bottom: 10px;
  font-size: 12px;
  color: var(--app-text-3);
}
</style>
