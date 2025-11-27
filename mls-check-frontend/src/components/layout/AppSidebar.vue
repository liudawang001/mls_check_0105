<script setup>
/**
 * 左侧菜单栏组件
 */
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

// 获取当前用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userRole = userInfo.role || 'employee'

// 所有菜单项配置
const allMenuItems = [
  {
    index: '/work-report',
    title: '工作汇报',
    icon: 'Document',
    roles: ['employee', 'manager', 'admin'] // 所有角色都可见
  },
  {
    index: '/daily-approval',
    title: '日报审核',
    icon: 'CircleCheck',
    roles: ['manager', 'admin'] // 仅主管和管理员可见
  },
  {
    index: '/work-statistics',
    title: '工作统计',
    icon: 'DataAnalysis',
    roles: ['manager', 'admin'] // 仅主管和管理员可见
  },
  {
    index: '/user-management',
    title: '用户管理',
    icon: 'User',
    roles: ['admin'] // 仅系统管理员可见
  },
  {
    index: '/parameter-definition',
    title: '参数定义',
    icon: 'Setting',
    roles: ['admin'] // 仅系统管理员可见
  }
]

// 根据角色过滤菜单项
const menuItems = computed(() => {
  return allMenuItems.filter(item => item.roles.includes(userRole))
})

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

