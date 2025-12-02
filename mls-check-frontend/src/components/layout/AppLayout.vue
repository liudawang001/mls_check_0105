<script setup>
/**
 * 主布局组件
 * 包含顶部导航栏、左侧菜单栏和主内容区
 */
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
</script>

<template>
  <div class="app-layout">
    <!-- 左侧菜单栏 -->
    <AppSidebar class="app-sidebar" />
    
    <!-- 右侧区域 -->
    <div class="app-main">
      <!-- 顶部导航栏 -->
      <AppHeader class="app-header" />
      
      <!-- 主内容区 -->
      <div class="app-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.app-layout {
  width: 100%;
  height: 100%;
  display: flex;
}

.app-sidebar {
  width: 250px;
  height: 100%;
  flex-shrink: 0;
}

.app-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.app-header {
  height: 60px;
  flex-shrink: 0;
}

.app-content {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background-color: #f5f7fa;
}
</style>

