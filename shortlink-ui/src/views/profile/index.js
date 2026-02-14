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
import { userApi } from '@/api/api'

export const useProfilePage = () => {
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
    lastLoginTime: '-',
    lastLoginIp: '-'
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

  onMounted(() => {
    basicForm.username = localStorage.getItem('username') || ''
    basicForm.realName = localStorage.getItem('realName') || ''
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

  return {
    loading,
    pageLoading,
    passwordDialogVisible,
    passwordForm,
    basicForm,
    extraInfo,
    accountInfo,
    handleUpdate,
    openPasswordDialog,
    handleUpdatePassword,
    User,
    Postcard,
    Iphone,
    Message,
    CreditCard,
    OfficeBuilding,
    Location,
    Calendar,
    Lock
  }
}
