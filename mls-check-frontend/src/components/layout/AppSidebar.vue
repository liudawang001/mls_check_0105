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
  ,
  {
    index: '/picture-search',
    title: '图片查询',
    icon: 'Picture',
    roles: ['employee', 'manager', 'admin'] // 所有角色可见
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
      <div class="logo-icon">
        <el-icon :size="24"><Grid /></el-icon>
      </div>
      <span class="logo-text">工作量汇报系统</span>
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
  background: #111827; /* Deep dark background */
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(255, 255, 255, 0.05);
}

.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background: transparent;
  color: #fff;
  margin-bottom: 8px;

  .logo-icon {
    width: 36px;
    height: 36px;
    background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
    box-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);

    .el-icon {
      color: #fff;
    }
  }

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    letter-spacing: 0.5px;
    color: #f3f4f6;
  }
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background-color: transparent;
  padding: 0 12px;

  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    margin-bottom: 4px;
    border-radius: 8px;
    color: #9ca3af;
    
    .el-icon {
      color: inherit;
      font-size: 18px;
      margin-right: 12px;
    }

    span {
      font-weight: 500;
    }
    
    &:hover {
      background-color: rgba(255, 255, 255, 0.05);
      color: #f3f4f6;
    }

    &.is-active {
      background: linear-gradient(90deg, #3b82f6 0%, #2563eb 100%);
      color: #fff;
      box-shadow: 0 2px 6px rgba(37, 99, 235, 0.2);
      
      .el-icon {
        color: #fff;
      }
    }
  }
}
</style>

