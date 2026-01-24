<script setup>
import Left from './left/index.vue'
import RightHeader from './right/header/index.vue'
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="'228px'" class="layout-sidebar">
      <Left />
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <RightHeader />
      </el-header>
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" class="page-surface" />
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
}

.layout-sidebar {
  background: linear-gradient(180deg, var(--sidebar-bg), var(--sidebar-bg-2));
  color: var(--sidebar-text);
  overflow: hidden;
  box-shadow: 10px 0 30px rgba(2, 6, 23, 0.35);
  z-index: 10;
}

.layout-header {
  height: var(--header-height);
  line-height: var(--header-height);
  padding: 0 18px;
  margin: 14px 14px 0 14px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(2, 6, 23, 0.08);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: var(--shadow-sm);
  z-index: 9;
}

.layout-main {
  padding: 14px;
  overflow: hidden;
}

.page-surface {
  height: calc(100vh - var(--header-height) - 28px);
  overflow: auto;
}

/* Transition animation */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
