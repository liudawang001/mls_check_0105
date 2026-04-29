/**
 * 路由配置
 * 设计部工作量考核系统
 */
import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/work-report',
    meta: {
      requiresAuth: true
    },
    children: [
      {
        path: 'work-report',
        name: 'WorkReport',
        component: () => import('@/views/work-report/WorkReportView.vue'),
        meta: {
          title: '工作汇报',
          icon: 'Document'
        }
      },
      {
        path: 'daily-approval',
        name: 'DailyApproval',
        component: () => import('@/views/approval/DailyApprovalView.vue'),
        meta: {
          title: '日报审核',
          icon: 'CircleCheck',
          roles: ['manager', 'admin']
        }
      },
      {
        path: 'work-statistics',
        name: 'WorkStatistics',
        component: () => import('@/views/statistics/WorkStatisticsView.vue'),
        meta: {
          title: '工作统计',
          icon: 'DataAnalysis',
          roles: ['manager', 'admin']
        }
      },
      {
        path: 'user-management',
        name: 'UserManagement',
        component: () => import('@/views/user-management/UserManagementView.vue'),
        meta: {
          title: '用户管理',
          icon: 'User',
          roles: ['admin']
        }
      },
      {
        path: 'parameter-definition',
        name: 'ParameterDefinition',
        component: () => import('@/views/parameter-definition/ParameterDefinitionView.vue'),
        meta: {
          title: '参数定义',
          icon: 'Setting',
          roles: ['admin']
        }
      }
      ,
      {
        path: 'picture-search',
        name: 'PictureSearch',
        component: () => import('@/views/picture-search/PictureSearch.vue'),
        meta: {
          title: '图片查询',
          icon: 'Picture'
        }
      }
    ]
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：登录验证和权限验证
router.beforeEach((to, from, next) => {
  // 设置页面标题
  const title = to.meta.title || '工作量汇报系统'
  document.title = `${title} - 工作量汇报系统`

  // 获取用户登录状态
  const userInfoStr = localStorage.getItem('userInfo')
  const isLoggedIn = !!userInfoStr

  // 判断是否需要登录验证
  if (to.meta.requiresAuth !== false && !isLoggedIn) {
    // 需要登录但未登录，跳转到登录页
    next('/login')
  } else if (to.path === '/login' && isLoggedIn) {
    // 已登录但访问登录页，跳转到首页
    next('/work-report')
  } else {
    // 角色权限验证
    if (to.meta.roles && userInfoStr) {
      const userInfo = JSON.parse(userInfoStr)
      const userRole = userInfo.role

      if (!to.meta.roles.includes(userRole)) {
        // 无权限访问，跳转到首页
        next('/work-report')
        return
      }
    }

    next()
  }
})

export default router

