import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Right, Postcard } from '@element-plus/icons-vue'
import { userApi } from '@/api/api'

export const useLoginPage = () => {
    const router = useRouter()
    const loading = ref(false)
    const isRegister = ref(false)
    const tokenStorageKey = import.meta.env.VITE_TOKEN_STORAGE_KEY ?? 'token'
    const appTitle = import.meta.env.VITE_WEBSITE_TITLE ?? 'RBF高性能短链接平台'
    const footerText = import.meta.env.VITE_LOGIN_FOOTER_TEXT ?? '© 2026 ShortLink Team. All Rights Reserved.'

    const form = reactive({
        username: '',
        password: '',
        realName: '',
        phone: '',
        mail: ''
    })

    const warmupEcharts = () => {
        const run = () => {
            Promise.all([
                import('echarts/core'),
                import('echarts/charts'),
                import('echarts/components'),
                import('echarts/renderers')
            ]).catch(() => { })
        }

        if (typeof window !== 'undefined' && typeof window.requestIdleCallback === 'function') {
            window.requestIdleCallback(run, { timeout: 1500 })
            return
        }
        window.setTimeout(run, 500)
    }

    onMounted(() => {
        warmupEcharts()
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
            localStorage.setItem(tokenStorageKey, res.token)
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

    return {
        loading,
        isRegister,
        appTitle,
        footerText,
        form,
        handleLogin,
        handleRegister,
        toggleMode,
        User,
        Lock,
        Right,
        Postcard
    }
}
