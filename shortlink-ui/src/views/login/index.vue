<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Right, Postcard, Iphone, Message } from '@element-plus/icons-vue'
import userApi from '@/api/modules/user'

const router = useRouter()
const loading = ref(false)
const isRegister = ref(false)

const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  mail: ''
})

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await userApi.login({
      username: form.username,
      password: form.password
    })
    localStorage.setItem('token', res.token)
    localStorage.setItem('username', res.username)
    if (res.realName) {
      localStorage.setItem('realName', res.realName)
    }

    ElMessage.success('登录成功，正在进入系统...')
    setTimeout(() => {
      router.push('/')
    }, 500)
  } catch (error) {
    ElMessage.error(error.msg)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await userApi.register(form)
    ElMessage.success('注册成功')
    isRegister.value = false
    form.password = ''
  } catch (error) {
    ElMessage.error(error.msg)
  } finally {
    loading.value = false
  }
}

const toggleMode = () => {
  isRegister.value = !isRegister.value
  form.password = ''
}
</script>

<template>
  <div class="login-container">
    <div class="login-box glass">
      <div class="login-header">
        <div class="logo">
          <img src="https://element-plus.org/images/element-plus-logo.svg" alt="logo" />
        </div>
        <div class="title">Bloom-Filter 高性能短链系统后台</div>
        <div class="sub-title">
          <p>{{ isRegister ? '用户注册' : '用户登录' }}</p>
        </div>
      </div>

      <div class="login-form">
        <div class="form-item">
          <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
        </div>
        <div class="form-item">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </div>

        <template v-if="isRegister">
          <div class="form-item">
            <el-input
              v-model="form.realName"
              placeholder="真实姓名/昵称"
              size="large"
              :prefix-icon="Postcard"
            />
          </div>
        </template>

        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="loading"
          @click="isRegister ? handleRegister() : handleLogin()"
        >
          {{ isRegister ? '立即注册' : '进入系统' }}
          <el-icon v-if="!loading" class="el-icon--right">
            <Right />
          </el-icon>
        </el-button>

        <div class="mode-switch">
          <el-link type="primary" @click="toggleMode">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
        </div>
      </div>

      <div class="login-footer">© 2026 ShortLink Team. All Rights Reserved.</div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: radial-gradient(circle at 10% 20%, rgba(79, 70, 229, 0.15) 0%, transparent 40%),
    radial-gradient(circle at 90% 80%, rgba(59, 130, 246, 0.15) 0%, transparent 40%), var(--app-bg);
}

.login-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.08);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;

  .logo {
    margin-bottom: 16px;

    img {
      height: 48px;
    }
  }

  .title {
    font-size: 24px;
    font-weight: 800;
    color: var(--app-text);
    margin-bottom: 8px;
  }

  .sub-title {
    font-size: 14px;
    color: var(--app-text-3);
    letter-spacing: 1px;
  }
}

.login-form {
  width: 100%;
}

.form-item {
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  margin-top: 10px;
  font-weight: 600;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(90deg, var(--el-color-primary), var(--el-color-primary-light-3));
  border: none;
  transition: transform 0.1s;

  &:active {
    transform: scale(0.98);
  }
}

.mode-switch {
  margin-top: 20px;
  text-align: center;
}

.login-footer {
  margin-top: 30px;
  font-size: 12px;
  color: var(--app-text-3);
  opacity: 0.8;
}

/* Custom Input Styles to match glass theme */
:deep(.el-input__wrapper),
:deep(.el-textarea__inner) {
  background-color: rgba(255, 255, 255, 0.6);
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.08) inset;
}

:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px var(--el-color-primary) inset !important;
  background-color: #fff;
}
</style>
