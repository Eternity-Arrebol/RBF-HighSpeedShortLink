<script setup>
import {
    HomeFilled,
    Link,
} from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
    <div class="sidebar-logo-container">
        <transition name="sidebarLogoFade">
            <router-link to="/" class="sidebar-logo-link">
                <img src="https://element-plus.org/images/element-plus-logo.svg" class="sidebar-logo" alt="logo" />
                <h1 class="sidebar-title">ShortLink Admin</h1>
            </router-link>
        </transition>
    </div>
    
    <el-scrollbar wrap-class="scrollbar-wrapper">
        <el-menu
            :default-active="route.path"
            :router="true"
            background-color="transparent"
            text-color="rgba(255,255,255,0.72)"
            active-text-color="#ffffff"
            :unique-opened="false"
            :collapse-transition="false"
            mode="vertical"
            class="el-menu-vertical"
        >
            <el-menu-item index="/dashboard">
                <el-icon><HomeFilled /></el-icon>
                <span>概览</span>
            </el-menu-item>
            
            <el-menu-item index="/links">
                <el-icon><Link /></el-icon>
                <span>短链接管理</span>
            </el-menu-item>
        </el-menu>
    </el-scrollbar>
</template>

<style scoped lang="scss">
.sidebar-logo-container {
    position: relative;
    width: 100%;
    height: 56px;
    line-height: 56px;
    background: rgba(255, 255, 255, 0.06);
    text-align: center;
    overflow: hidden;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);

    & .sidebar-logo-link {
        height: 100%;
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        text-decoration: none;

        & .sidebar-logo {
            width: 32px;
            height: 32px;
            vertical-align: middle;
            margin-right: 12px;
        }

        & .sidebar-title {
            display: inline-block;
            margin: 0;
            color: #fff;
            font-weight: 600;
            line-height: 56px;
            font-size: 15px;
            vertical-align: middle;
        }
    }
}

.el-menu-vertical {
    border-right: none;
    padding: 10px;
}

.el-menu-vertical :deep(.el-menu-item) {
    border-radius: 12px;
    margin: 6px 0;
    height: 44px;
}

.el-menu-vertical :deep(.el-menu-item.is-active) {
    background: var(--sidebar-active);
}
</style>
