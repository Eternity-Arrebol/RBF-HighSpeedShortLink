<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CopyDocument, Link, Plus, Right } from '@element-plus/icons-vue'
import linkApi from '@/api/modules/link'

const router = useRouter()

const loading = ref(false)
const recentLinks = ref([])

const createFormRef = ref()
const createForm = reactive({
  originUrl: '',
  description: '',
  validDateType: 0,
  validDate: null
})

const createRules = {
  originUrl: [{ required: true, message: '请输入原始链接', trigger: 'blur' }],
  validDate: [
    {
      validator: (_rule, value, callback) => {
        if (createForm.validDateType === 1 && !value) {
          callback(new Error('请选择失效时间'))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ]
}

const stats = computed(() => {
  const total = recentLinks.value.length
  const active = recentLinks.value.filter((x) => x.enableStatus === 0).length
  const disabled = recentLinks.value.filter((x) => x.enableStatus === 1).length
  return { total, active, disabled }
})

const fetchRecent = async () => {
  loading.value = true
  try {
    const res = await linkApi.getShortLinkPage({ pageNum: 1, pageSize: 6 })
    recentLinks.value = res?.records || []
  } finally {
    loading.value = false
  }
}

const openLinks = () => {
  router.push('/links')
}

const copyText = async (text) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.success('复制失败，请手动复制')
  }
}

const submitCreate = async () => {
  if (!createFormRef.value) return
  await createFormRef.value.validate(async (valid) => {
    if (!valid) return
    const payload = {
      originUrl: createForm.originUrl,
      description: createForm.description,
      validDateType: createForm.validDateType,
      validDate: createForm.validDateType === 1 ? createForm.validDate : null
    }
    const res = await linkApi.createShortLink(payload)
    if (res?.fullShortUrl) {
      ElMessage.success('创建成功')
      await copyText(res.fullShortUrl)
      createForm.originUrl = ''
      createForm.description = ''
      createForm.validDateType = 0
      createForm.validDate = null
      fetchRecent()
    }
  })
}

onMounted(() => {
  fetchRecent()
})
</script>

<template>
  <div class="dashboard">
    <div class="hero glass">
      <div class="hero-left">
        <div class="hero-title">短链接管理后台</div>
        <div class="hero-sub">一站式创建、维护与跳转短链接，让分享更简单</div>
        <div class="hero-actions">
          <el-button type="primary" size="large" :icon="Right" @click="openLinks">进入管理</el-button>
          <el-button size="large" :icon="Link" @click="openLinks">查看短链列表</el-button>
        </div>
      </div>
      <div class="hero-right">
        <div class="stat">
          <div class="stat-title">最近短链（当前页）</div>
          <div class="stat-value">{{ stats.total }}</div>
        </div>
        <div class="stat">
          <div class="stat-title">启用</div>
          <div class="stat-value">{{ stats.active }}</div>
        </div>
        <div class="stat">
          <div class="stat-title">禁用</div>
          <div class="stat-value">{{ stats.disabled }}</div>
        </div>
      </div>
    </div>

    <div class="grid">
      <div class="card glass">
        <div class="card-head">
          <div class="card-title">快速创建</div>
          <div class="card-sub">填写原始链接，一键生成短链接</div>
        </div>

        <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="86px">
          <el-form-item label="原始链接" prop="originUrl">
            <el-input v-model="createForm.originUrl" placeholder="https://example.com/very/long/url" />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input v-model="createForm.description" placeholder="可选：便于管理" />
          </el-form-item>
          <el-form-item label="有效期">
            <el-radio-group v-model="createForm.validDateType">
              <el-radio :value="0">永久</el-radio>
              <el-radio :value="1">自定义</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="createForm.validDateType === 1" label="失效时间" prop="validDate">
            <el-date-picker
              v-model="createForm.validDate"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="选择日期时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Plus" @click="submitCreate">创建短链接</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="card glass">
        <div class="card-head">
          <div class="card-title">最近创建</div>
          <div class="card-sub">快速复制、快速跳转</div>
        </div>

        <el-table :data="recentLinks" v-loading="loading" border style="width: 100%">
          <el-table-column label="短链接" min-width="220">
            <template #default="scope">
              <div class="link-line">
                <el-tag type="primary" effect="light" round>短</el-tag>
                <a class="link" :href="scope.row.fullShortUrl" target="_blank">{{ scope.row.fullShortUrl }}</a>
                <el-button
                  class="copy"
                  link
                  type="primary"
                  :icon="CopyDocument"
                  @click="copyText(scope.row.fullShortUrl)"
                />
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="originUrl" label="原始链接" min-width="260" show-overflow-tooltip />
          <el-table-column label="状态" width="90" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.enableStatus === 0 ? 'success' : 'danger'" effect="dark">
                {{ scope.row.enableStatus === 0 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div class="more">
          <el-button text type="primary" @click="openLinks">查看全部</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.dashboard {
  height: 100%;
}

.hero {
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  padding: 18px;
  box-shadow: var(--shadow-md);
}

.hero-left {
  max-width: 720px;
}

.hero-title {
  font-size: 22px;
  font-weight: 900;
  color: var(--app-text);
}

.hero-sub {
  margin-top: 8px;
  color: var(--app-text-2);
}

.hero-actions {
  margin-top: 14px;
  display: flex;
  gap: 10px;
}

.hero-right {
  display: grid;
  grid-template-columns: repeat(3, minmax(120px, 1fr));
  gap: 10px;
  min-width: 420px;
}

.stat {
  border-radius: 14px;
  padding: 14px;
  background: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(2, 6, 23, 0.06);
}

.stat-title {
  color: var(--app-text-3);
  font-size: 12px;
}

.stat-value {
  margin-top: 8px;
  font-size: 24px;
  font-weight: 900;
  color: var(--app-text);
}

.grid {
  margin-top: 14px;
  display: grid;
  grid-template-columns: 1.05fr 1.45fr;
  gap: 14px;
  height: calc(100% - 140px);
}

.card {
  padding: 16px;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.card-head {
  margin-bottom: 12px;
}

.card-title {
  font-size: 16px;
  font-weight: 800;
}

.card-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--app-text-3);
}

.link-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.link {
  color: var(--el-color-primary);
  font-weight: 700;
}

.copy {
  margin-left: auto;
}

.more {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1100px) {
  .hero {
    flex-direction: column;
    gap: 14px;
  }

  .hero-right {
    min-width: auto;
  }

  .grid {
    grid-template-columns: 1fr;
    height: auto;
  }
}
</style>
