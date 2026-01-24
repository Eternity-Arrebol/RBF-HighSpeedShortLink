<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, Right } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)

const form = reactive({
    username: '',
    password: '',
    token: '' // Special field for manual token entry
})

const handleLogin = async () => {
    loading.value = true
    try {
        // 优先使用手动输入的 Token
        if (form.token) {
            localStorage.setItem('token', form.token)
            ElMessage.success('Token 已保存，正在进入系统...')
            setTimeout(() => {
                router.push('/')
            }, 500)
            return
        }

        // 常规登录逻辑（预留）
        if (!form.username || !form.password) {
            ElMessage.warning('请输入用户名和密码，或直接输入 Token')
            return
        }

        ElMessage.info('演示环境：请输入 Token 进行测试')

    } finally {
        loading.value = false
    }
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
                    <!-- <p>Bloom-Filter High-Performance</p> -->
                </div>
            </div>

            <div class="login-form">
                <div class="form-item">
                    <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
                </div>
                <div class="form-item">
                    <el-input v-model="form.password" type="password" placeholder="密码" size="large" :prefix-icon="Lock"
                        show-password />
                </div>

                <div class="divider">
                    <span>或是</span>
                </div>

                <div class="form-item">
                    <el-input v-model="form.token" type="textarea" :rows="3" placeholder="[调试专用] 在此直接粘贴 Token 以便临时测试"
                        resize="none" />
                </div>

                <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
                    进入系统
                    <el-icon class="el-icon--right">
                        <Right />
                    </el-icon>
                </el-button>
            </div>

            <div class="login-footer">
                © 2026 ShortLink Team. All Rights Reserved.
            </div>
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
    // Use the same background as the main layout or a specific login background
    background:
        radial-gradient(circle at 10% 20%, rgba(79, 70, 229, 0.15) 0%, transparent 40%),
        radial-gradient(circle at 90% 80%, rgba(59, 130, 246, 0.15) 0%, transparent 40%),
        var(--app-bg);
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

.divider {
    display: flex;
    align-items: center;
    margin: 20px 0;
    color: var(--app-text-3);
    font-size: 12px;

    &::before,
    &::after {
        content: '';
        flex: 1;
        height: 1px;
        background: rgba(0, 0, 0, 0.06);
    }

    span {
        padding: 0 12px;
    }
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
