<script setup>
import { HomeFilled, Link, Key, CircleCloseFilled, User } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/api'
import { useResponsive } from '@/composables/useResponsive'

const route = useRoute()
const router = useRouter()
const { isMobile } = useResponsive()

const tokenStorageKey = import.meta.env.VITE_TOKEN_STORAGE_KEY ?? 'token'
const sidebarTitle = import.meta.env.VITE_WEBSITE_TITLE ?? 'RBF高性能短链接平台'
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const token = computed(() => localStorage.getItem(tokenStorageKey) || '')
const hasToken = computed(() => Boolean(token.value))
const username = computed(() => localStorage.getItem('username') || '用户')
const realName = computed(() => localStorage.getItem('realName') || '普通用户')

const handleLogout = async () => {
    try {
        const currentUsername = localStorage.getItem('username')
        const currentToken = localStorage.getItem(tokenStorageKey)

        if (currentUsername && currentToken) {
            await userApi.logout(currentUsername, currentToken)
        }
    } catch (error) {
        console.error('Logout failed:', error)
    } finally {
        localStorage.clear()
        ElMessage.success('退出登录成功')
        setTimeout(() => {
            router.push('/login')
        }, 500)
    }
}

const goToProfile = () => {
    router.push('/profile')
}
</script>

<template>
    <div class="sidebar-wrapper">
        <div class="sidebar-logo-container">
            <router-link to="/" class="sidebar-logo-link">
                <div class="logo-icon">
                    <img class="logo-img" src="@/assets/lightning.png" alt="" />
                </div>
                <h1 class="sidebar-title">{{ sidebarTitle }}</h1>
            </router-link>
        </div>

        <el-scrollbar class="menu-scroll">
            <el-menu :default-active="route.path" :router="true" background-color="transparent"
                text-color="rgba(255,255,255,0.72)" active-text-color="#ffffff" :unique-opened="false"
                :collapse-transition="false" mode="vertical" class="el-menu-vertical">
                <el-menu-item index="/dashboard">
                    <el-icon>
                        <HomeFilled />
                    </el-icon>
                    <span>概览</span>
                </el-menu-item>

                <el-menu-item index="/links">
                    <el-icon>
                        <Link />
                    </el-icon>
                    <span>短链接管理</span>
                </el-menu-item>
            </el-menu>
        </el-scrollbar>

        <div class="user-profile">
            <div class="auth-status" :class="{ active: hasToken }">
                <el-icon v-if="hasToken">
                    <Key />
                </el-icon>
                <el-icon v-else>
                    <CircleCloseFilled />
                </el-icon>
                <span>{{ hasToken ? '已授权' : '未授权' }}</span>
            </div>

            <el-dropdown trigger="click" placement="top" class="user-dropdown-trigger">
                <div class="user-info">
                    <el-avatar :size="36" :src="defaultAvatarUrl" />
                    <div class="user-details">
                        <div class="username">{{ username }}</div>
                        <div class="role">{{ realName }}</div>
                    </div>
                </div>
                <template #dropdown>
                    <el-dropdown-menu class="user-dropdown">
                        <el-dropdown-item :icon="User" @click="goToProfile">个人设置</el-dropdown-item>
                        <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </div>
    </div>
</template>

<style scoped lang="scss">
.sidebar-wrapper {
    display: flex;
    flex-direction: column;
    height: 100%;
    overflow: hidden;
}

.sidebar-logo-container {
    flex-shrink: 0;
    position: relative;
    width: 100%;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;

    .sidebar-logo-link {
        display: flex;
        align-items: center;
        gap: 6px;
        text-decoration: none;

        .logo-icon {
            width: 36px;
            height: 36px;
            // background: rgba(255, 255, 255, 0.2);
            backdrop-filter: blur(10px);
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #fff;
            font-size: 20px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        .logo-img {
            width: 100%;
            height: 100%;
            object-fit: contain;
            display: block;
            margin: 0 auto;
        }

        .sidebar-title {
            margin: 0;
            color: #fff;
            font-weight: 800;
            font-size: 18px;
            font-family: 'DIN Alternate', sans-serif;
            letter-spacing: 0.5px;
        }
    }
}

.menu-scroll {
    flex: 1;
    overflow-y: auto;
}

.el-menu-vertical {
    border-right: none;
    padding: 0 16px;
}

.el-menu-vertical :deep(.el-menu-item) {
    border-radius: 12px;
    margin: 8px 0;
    height: 48px;
    font-weight: 500;

    &:hover {
        background: rgba(255, 255, 255, 0.1);
    }

    &.is-active {
        background: linear-gradient(90deg, rgba(255, 255, 255, 0.2), rgba(255, 255, 255, 0.1));
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        font-weight: 700;
    }

    .el-icon {
        font-size: 18px;
    }
}

.user-profile {
    flex-shrink: 0;
    padding: 20px;
    background: rgba(0, 0, 0, 0.1);
    backdrop-filter: blur(10px);
    border-top: 1px solid rgba(255, 255, 255, 0.05);
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.auth-status {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    padding: 8px 12px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 8px;
    color: rgba(255, 255, 255, 0.6);
    transition: all 0.3s;
    width: fit-content;

    &.active {
        background: rgba(103, 194, 58, 0.2);
        color: #67c23a;
        border: 1px solid rgba(103, 194, 58, 0.3);
    }
}

.user-dropdown-trigger {
    width: 100%;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    padding: 8px;
    border-radius: 12px;
    width: 100%;
    transition: all 0.3s;
    box-sizing: border-box;

    &:hover {
        background: rgba(255, 255, 255, 0.1);
    }

    .user-details {
        display: flex;
        flex-direction: column;
        align-items: flex-start;

        .username {
            color: #fff;
            font-size: 14px;
            font-weight: 600;
        }

        .role {
            color: rgba(255, 255, 255, 0.5);
            font-size: 11px;
            margin-top: 2px;
        }
    }
}
</style>
