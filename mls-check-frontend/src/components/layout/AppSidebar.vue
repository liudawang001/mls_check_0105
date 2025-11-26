<script setup>
/**
 * 左侧菜单栏组件
 */
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

// 菜单项配置
const menuItems = [
  {
    index: '/work-report',
    title: '工作汇报',
    icon: 'Document'
  }
]

// 当前激活的菜单
const activeMenu = ref(route.path)

/**
 * 菜单点击处理
 */
function handleMenuSelect(index) {
  router.push(index)
}
</script>

<template>
  <div class="app-sidebar">
    <!-- 系统Logo -->
    <div class="sidebar-logo">
      <el-icon :size="28"><Grid /></el-icon>
      <span class="logo-text">考核系统</span>
    </div>

    <!-- 菜单 -->
    <el-menu
      :default-active="activeMenu"
      class="sidebar-menu"
      @select="handleMenuSelect"
    >
      <el-menu-item
        v-for="item in menuItems"
        :key="item.index"
        :index="item.index"
      >
        <el-icon>
          <component :is="item.icon" />
        </el-icon>
        <span>{{ item.title }}</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<style lang="scss" scoped>
.app-sidebar {
  width: 100%;
  height: 100%;
  background-color: #304156;
  display: flex;
  flex-direction: column;
}

.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #263445;
  color: #fff;

  .el-icon {
    color: #409EFF;
  }

  .logo-text {
    margin-left: 10px;
    font-size: 18px;
    font-weight: 600;
  }
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background-color: transparent;

  :deep(.el-menu-item) {
    color: #bfcbd9;
    
    &:hover {
      background-color: #263445;
    }

    &.is-active {
      color: #409EFF;
      background-color: #263445;
    }

    .el-icon {
      color: inherit;
    }
  }
}
</style>

