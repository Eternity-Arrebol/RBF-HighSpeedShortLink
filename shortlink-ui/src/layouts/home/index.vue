<script setup>
import Left from './left/index.vue'
</script>

<template>
  <el-container class="layout-container">
    <el-aside width="260px" class="layout-sidebar">
      <Left />
    </el-aside>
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
}

.layout-sidebar {
  background: linear-gradient(180deg, #1e293b, #0f172a);
  color: #fff;
  box-shadow: 4px 0 24px rgba(0, 0, 0, 0.1);
  z-index: 10;
  border-top-right-radius: 0;
  border-bottom-right-radius: 0;
}

.main-container {
  height: 100vh;
  overflow: hidden;
  background: radial-gradient(circle at 0% 0%, #f1f5f9, #e2e8f0);
}

.layout-main {
  padding: 20px;
  overflow: hidden;
  height: 100vh;
}

.page-surface {
  height: 100%;
  overflow: auto;
  border-radius: 24px;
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
