import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layout/AdminLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/login/LoginView.vue'),
      meta: { title: '登录', hidden: true }
    },
    {
      path: '/',
      component: AdminLayout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/dashboard/DashboardView.vue'),
          meta: { title: '仪表盘', icon: 'Odometer' }
        }
      ]
    },
    {
      path: '/user',
      component: AdminLayout,
      redirect: '/user/list',
      meta: { title: '用户管理', icon: 'User' },
      children: [
        {
          path: 'list',
          name: 'UserList',
          component: () => import('../views/user/UserListView.vue'),
          meta: { title: '用户列表' }
        },
        {
          path: 'psych',
          name: 'PsychList',
          component: () => import('../views/user/PsychListView.vue'),
          meta: { title: '心理医生管理' }
        }
      ]
    },
    {
      path: '/content',
      component: AdminLayout,
      redirect: '/content/article',
      meta: { title: '内容管理', icon: 'Document' },
      children: [
        {
          path: 'article',
          name: 'ArticleList',
          component: () => import('../views/content/ArticleListView.vue'),
          meta: { title: '文章管理' }
        },
        {
          path: 'post',
          name: 'PostList',
          component: () => import('../views/content/PostListView.vue'),
          meta: { title: '帖子管理' }
        },
        {
          path: 'comment',
          name: 'CommentList',
          component: () => import('../views/content/CommentListView.vue'),
          meta: { title: '评论管理' }
        },
        {
          path: 'category',
          name: 'CategoryList',
          component: () => import('../views/content/CategoryListView.vue'),
          meta: { title: '分类管理' }
        },
        {
          path: 'zone',
          name: 'ZoneList',
          component: () => import('../views/content/ZoneListView.vue'),
          meta: { title: '专区管理' }
        }
      ]
    },
    {
      path: '/consultation',
      component: AdminLayout,
      redirect: '/consultation/list',
      meta: { title: '咨询管理', icon: 'ChatDotRound' },
      children: [
        {
          path: 'list',
          name: 'ConsultationList',
          component: () => import('../views/consultation/ConsultationListView.vue'),
          meta: { title: '咨询列表' }
        },
        {
          path: 'message',
          name: 'MessageList',
          component: () => import('../views/consultation/MessageListView.vue'),
          meta: { title: '消息管理' }
        },
        // 在routes数组中添加预约管理路由
        {
          path: 'appointments',
          name: 'AppointmentList',
          component: () => import('@/views/consultation/AppointmentListView.vue'),
          meta: { title: '预约管理' }  // 移除 requiresAuth: true
        }
      ]
    },
    {
      path: '/banner',
      component: AdminLayout,
      children: [
        {
          path: '',
          name: 'BannerList',
          component: () => import('../views/banner/BannerListView.vue'),
          meta: { title: '轮播图管理', icon: 'Picture' }
        }
      ]
    },
    {
      path: '/system',
      component: AdminLayout,
      children: [
        {
          path: '',
          name: 'SystemConfig',
          component: () => import('../views/system/SystemConfigView.vue'),
          meta: { title: '系统设置', icon: 'Setting' }
        }
      ]
    },
    // 404页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('../views/error/NotFoundView.vue'),
      meta: { hidden: true }
    },  // 这里添加逗号
    // 添加个人信息路由
    {
      path: '/profile',
      component: AdminLayout,
      meta: { hidden: true },
      children: [
        {
          path: '',
          name: 'Profile',
          component: () => import('../views/user/ProfileView.vue'),
          meta: { title: '个人信息' }
        }
      ]
    },
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || '管理系统'} - 天空树洞`
  
  // 检查是否登录
  const isAuthenticated = localStorage.getItem('userId')
  
  if (to.path !== '/login' && !isAuthenticated) {
    next({ path: '/login' })
  } else {
    next()
  }
})

export default router
