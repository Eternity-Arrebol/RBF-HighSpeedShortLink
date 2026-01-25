<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  Postcard,
  Iphone,
  Message,
  CreditCard,
  OfficeBuilding,
  Location,
  Calendar,
  Lock
} from '@element-plus/icons-vue'
import userApi from '@/api/modules/user'

const loading = ref(false)
const pageLoading = ref(false)
const passwordDialogVisible = ref(false)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const basicForm = reactive({
  username: '',
  realName: ''
})

const extraInfo = reactive({
  phone: '',
  mail: '',
  idCard: '',
  birthday: '',
  address: '',
  company: '',
  position: ''
})

const accountInfo = reactive({
  statusText: '正常',
  registerTime: '-',
  lastLoginTime: '2026-01-25 10:12:00',
  lastLoginIp: '127.0.0.1'
})

const loadProfile = async () => {
  const username = localStorage.getItem('username') || ''
  if (!username) return

  pageLoading.value = true
  try {
    const data = await userApi.profile(username)

    basicForm.username = data?.username || username
    basicForm.realName = data?.realName || localStorage.getItem('realName') || ''
    accountInfo.registerTime = data?.createTime || '-'

    localStorage.setItem('username', basicForm.username)
    localStorage.setItem('realName', basicForm.realName)
  } catch (error) {
    console.error(error)
    ElMessage.error(error?.msg || error?.message || '获取个人信息失败')
  } finally {
    pageLoading.value = false
  }
}

const initFakeExtraInfo = () => {
  extraInfo.phone = '138****8000'
  extraInfo.mail = 'user@example.com'
  extraInfo.idCard = '11010119900101****'
  extraInfo.birthday = '1990-01-01'
  extraInfo.address = '北京市朝阳区'
  extraInfo.company = '示例科技有限公司'
  extraInfo.position = '产品经理'
}

onMounted(() => {
  basicForm.username = localStorage.getItem('username') || ''
  basicForm.realName = localStorage.getItem('realName') || ''
  initFakeExtraInfo()
  loadProfile()
})

const handleUpdate = async () => {
  loading.value = true
  try {
    await userApi.updateUser({
      username: basicForm.username,
      realName: basicForm.realName
    })
    localStorage.setItem('realName', basicForm.realName)
    ElMessage.success('个人信息修改成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error?.msg || error?.message || '个人信息修改失败')
  } finally {
    loading.value = false
  }
}

const openPasswordDialog = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

const handleUpdatePassword = async () => {
  if (!basicForm.username) {
    ElMessage.error('未获取到用户名')
    return
  }
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.error('请填写完整的密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }

  loading.value = true
  try {
    await userApi.updatePassword({
      username: basicForm.username,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    passwordDialogVisible.value = false
    ElMessage.success('密码修改成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error?.msg || error?.message || '密码修改失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="dashboard">
    <el-skeleton :loading="pageLoading" animated>
      <template #template>
        <div class="dashboard-content">
          <div class="stats-row">
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
          </div>
          <div class="content-row">
            <div class="panel-card glass">
              <el-skeleton-item variant="text" style="width: 40%" />
              <el-skeleton-item variant="p" style="margin-top: 14px" />
              <el-skeleton-item variant="p" />
              <el-skeleton-item variant="p" />
            </div>
            <div class="panel-card glass">
              <el-skeleton-item variant="text" style="width: 60%" />
              <el-skeleton-item variant="p" style="margin-top: 14px" />
              <el-skeleton-item variant="p" />
              <el-skeleton-item variant="p" />
            </div>
          </div>
        </div>
      </template>

      <template #default>
        <div class="dashboard-content">
          <div class="stats-row">
            <div class="stat-card glass">
              <div class="stat-icon-wrapper blue">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">用户名</div>
                <div class="stat-value">{{ basicForm.username || '-' }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper purple">
                <el-icon><Postcard /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">真实姓名/昵称</div>
                <div class="stat-value">{{ basicForm.realName || '-' }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper green">
                <el-icon><OfficeBuilding /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">账号状态</div>
                <div class="stat-value">{{ accountInfo.statusText }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper orange">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">注册时间</div>
                <div class="stat-value">{{ accountInfo.registerTime }}</div>
              </div>
            </div>
          </div>

          <div class="content-row">
            <div class="panel-card glass">
              <div class="panel-header">
                <span>基础信息</span>
                <el-button :icon="Lock" plain @click="openPasswordDialog">修改密码</el-button>
              </div>
              <el-form :model="basicForm" label-width="120px" class="profile-form">
                <el-form-item label="用户名">
                  <el-input v-model="basicForm.username" disabled :prefix-icon="User" />
                </el-form-item>
                <el-form-item label="真实姓名/昵称">
                  <el-input v-model="basicForm.realName" :prefix-icon="Postcard" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="loading" @click="handleUpdate">保存修改</el-button>
                </el-form-item>
              </el-form>
            </div>

            <div class="panel-card glass">
              <div class="panel-header">
                <span>扩展信息（暂不支持编辑）</span>
              </div>
              <el-form :model="extraInfo" label-width="120px" class="profile-form">
                <el-form-item label="手机号">
                  <el-input v-model="extraInfo.phone" disabled :prefix-icon="Iphone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="extraInfo.mail" disabled :prefix-icon="Message" />
                </el-form-item>
                <el-form-item label="身份证号">
                  <el-input v-model="extraInfo.idCard" disabled :prefix-icon="CreditCard" />
                </el-form-item>
                <el-form-item label="常住地址">
                  <el-input v-model="extraInfo.address" disabled :prefix-icon="Location" />
                </el-form-item>
              </el-form>
            </div>
          </div>

          <div class="content-row single">
            <div class="panel-card glass">
              <div class="panel-header">
                <span>登录信息</span>
              </div>
              <div class="info-grid">
                <div class="info-item">
                  <div class="info-label">最近登录时间</div>
                  <div class="info-value">{{ accountInfo.lastLoginTime }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">最近登录 IP</div>
                  <div class="info-value">{{ accountInfo.lastLoginIp }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">生日</div>
                  <div class="info-value">{{ extraInfo.birthday }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">公司</div>
                  <div class="info-value">{{ extraInfo.company }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">职位</div>
                  <div class="info-value">{{ extraInfo.position }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-skeleton>

    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="420px">
      <el-form :model="passwordForm" label-width="110px">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleUpdatePassword">确认修改</el-button>
      </template>
    </el-dialog>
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
  padding: 20px 0;
}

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
  min-width: 0;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 22px;
  font-weight: 800;
  color: #303133;
  font-family: 'DIN Alternate', sans-serif;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.content-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;

  &.single {
    grid-template-columns: 1fr;
  }
}

.panel-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #303133;
}

.profile-form {
  padding: 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.info-item {
  background: #f8fafc;
  border-radius: 12px;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-label {
  font-size: 12px;
  color: #909399;
}

.info-value {
  font-size: 14px;
  font-weight: 700;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-row {
    grid-template-columns: 1fr;
  }

  .info-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
