<script setup>
import { ref } from 'vue'
import { Menu } from '@element-plus/icons-vue'
import Left from './left/index.vue'
import { useResponsive } from '@/composables/useResponsive'

const { isMobile } = useResponsive()
const drawerVisible = ref(false)

const toggleDrawer = () => {
  drawerVisible.value = !drawerVisible.value
}
</script>

<template>
  <el-container class="layout-container" :class="{ 'is-mobile': isMobile }">
    <!-- PC Sidebar -->
    <el-aside v-if="!isMobile" width="260px" class="layout-sidebar">
      <Left />
    </el-aside>

    <!-- Mobile Header -->
    <el-header v-if="isMobile" class="mobile-header">
      <div class="header-content">
        <div class="menu-trigger" @click="toggleDrawer">
          <el-icon :size="24">
            <Menu />
          </el-icon>
        </div>
        <div class="mobile-logo">
          <img src="@/assets/lightning.png" alt="logo" />
          <span>短链接平台</span>
        </div>
      </div>
    </el-header>

    <!-- Mobile Drawer -->
    <el-drawer v-if="isMobile" v-model="drawerVisible" direction="ltr" size="280px" :with-header="false"
      class="mobile-menu-drawer">
      <Left @click="drawerVisible = false" />
    </el-drawer>

    <el-container class="main-container">
      <el-main class="layout-main">
        <router-view v-slot="{ Component, route }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" :key="route.fullPath" class="page-surface" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
  width: 100vw;
  background: #f0f2f5;

  &.is-mobile {
    flex-direction: column;
  }
}

.layout-sidebar {
  background: linear-gradient(180deg, #1e293b, #0f172a);
  color: #fff;
  box-shadow: 4px 0 24px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.mobile-header {
  height: 60px;
  background: #0f172a;
  color: #fff;
  padding: 0 16px;
  display: flex;
  align-items: center;
  z-index: 100;

  .header-content {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .menu-trigger {
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .mobile-logo {
    display: flex;
    align-items: center;
    gap: 8px;

    img {
      height: 24px;
    }

    span {
      font-size: 18px;
      font-weight: 600;
    }
  }
}

:deep(.mobile-menu-drawer) {
  .el-drawer__body {
    padding: 0;
    background: #0f172a;
    display: flex;
    flex-direction: column;
    height: 100%;
    overflow: hidden;
  }
}

.main-container {
  height: 100vh;
  flex: 1;
  overflow: hidden;
  background: radial-gradient(circle at 0% 0%, #f1f5f9, #e2e8f0);

  .is-mobile & {
    height: calc(100vh - 60px);
  }
}

.layout-main {
  padding: 20px;
  overflow: hidden;
  height: 100%;

  .is-mobile & {
    padding: 12px;
  }
}

.page-surface {
  height: 100%;
  overflow: auto;
  border-radius: 24px;

  .is-mobile & {
    border-radius: 12px;
  }
}

/* Transition animation */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.98);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.98);
}
</style>
