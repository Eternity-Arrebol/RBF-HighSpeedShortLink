<script setup>
import { ArrowDown, CircleCloseFilled, Key } from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()

const title = computed(() => {
    if (route.path === '/dashboard') return '概览'
    if (route.path === '/links') return '短链接管理'
    return '短链接管理后台'
})

const token = computed(() => localStorage.getItem('token') || '')
const hasToken = computed(() => Boolean(token.value))

const clearToken = () => {
    localStorage.removeItem('token')
    ElMessage.success('已清除本地 Token')
}
</script>

<template>
    <div class="header-container">
        <div class="left-panel">
            <span class="title">{{ title }}</span>
            <span class="sub">简洁 · 高效 · 可视化</span>
        </div>
        <div class="right-panel">
            <el-tag v-if="hasToken" type="success" effect="light" round class="token-tag">
                <el-icon style="margin-right: 6px"><Key /></el-icon>
                已授权
            </el-tag>
            <el-tag v-else type="warning" effect="light" round class="token-tag">
                <el-icon style="margin-right: 6px"><CircleCloseFilled /></el-icon>
                未授权
            </el-tag>

            <el-dropdown trigger="click">
                <div class="avatar-wrapper">
                    <el-avatar size="small" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
                    <span class="username">管理员</span>
                    <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </div>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item @click="clearToken">清除 Token</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </div>
    </div>
</template>

<style scoped lang="scss">
.header-container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 100%;
}

.left-panel {
    display: flex;
    align-items: baseline;
    gap: 10px;
}

.title {
    font-size: 18px;
    font-weight: 800;
    letter-spacing: 0.2px;
    color: var(--app-text);
}

.sub {
    font-size: 12px;
    color: var(--app-text-3);
}

.avatar-wrapper {
    display: flex;
    align-items: center;
    cursor: pointer;
    
    .username {
        margin-left: 8px;
        font-size: 14px;
    }
}

.right-panel {
    display: flex;
    align-items: center;
    gap: 12px;
}

.token-tag {
    height: 28px;
}
</style>
