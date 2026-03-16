import { ref, onMounted, onUnmounted } from 'vue'

/**
 * 响应式状态检测 Hook
 * 用于判断当前是否为移动端
 */
export function useResponsive() {
    const isMobile = ref(false)

    const checkIsMobile = () => {
        isMobile.value = window.innerWidth < 768
    }

    onMounted(() => {
        checkIsMobile()
        window.addEventListener('resize', checkIsMobile)
    })

    onUnmounted(() => {
        window.removeEventListener('resize', checkIsMobile)
    })

    return {
        isMobile
    }
}
