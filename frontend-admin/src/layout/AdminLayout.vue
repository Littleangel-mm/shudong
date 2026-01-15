<template>
  <div class="admin-layout">
    <el-container class="layout-container">
      <!-- 侧边栏 -->
      <el-aside width="220px" class="aside">
        <div class="logo">
          <h2>天空树洞管理系统</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          :collapse="isCollapse"
          router
        >
          <el-menu-item index="/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          
          <el-sub-menu index="/user">
            <template #title>
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/user/list">用户列表</el-menu-item>
            <el-menu-item index="/user/psych">心理医生管理</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="/content">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>内容管理</span>
            </template>
            <el-menu-item index="/content/article">文章管理</el-menu-item>
            <el-menu-item index="/content/post">帖子管理</el-menu-item>
            <el-menu-item index="/content/comment">评论管理</el-menu-item>
            <el-menu-item index="/content/category">分类管理</el-menu-item>
            <el-menu-item index="/content/zone">专区管理</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="/consultation">
            <template #title>
              <el-icon><ChatDotRound /></el-icon>
              <span>咨询管理</span>
            </template>
            <el-menu-item index="/consultation/list">咨询列表</el-menu-item>
            <el-menu-item index="/consultation/message">消息管理</el-menu-item>
            <el-menu-item index="/consultation/appointments">预约管理</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/banner">
            <el-icon><Picture /></el-icon>
            <span>轮播图管理</span>
          </el-menu-item>
          
          <el-menu-item index="/system">
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主体区域 -->
      <el-container>
        <!-- 头部 -->
        <el-header class="header">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="toggleSidebar">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
            <breadcrumb />
          </div>
          <div class="header-right">
            <el-dropdown trigger="click">
              <div class="avatar-container">
                <el-avatar :size="30" :src="userInfo?.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
                <span class="username">{{ userInfo?.username || '管理员' }}</span>
                <el-icon><CaretBottom /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleProfile">个人信息</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 内容区域 -->
        <el-main>
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
// 删除这行: import { useRoute } from 'vue-router'
// import Breadcrumb from './components/Breadcrumb.vue'

// 侧边栏折叠状态
const isCollapse = ref(false)

// 获取当前路由
const route = useRoute()
const activeMenu = computed(() => route.path)

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 引入router
import { useRouter, useRoute } from 'vue-router'
import { logout } from '@/api/user'

const router = useRouter()
// 删除这行: const route = useRoute()

// 处理个人信息
const handleProfile = () => {
  router.push('/profile')
}

// 处理退出登录
const handleLogout = () => {
  // 调用登出接口
  logout()
    .then(() => {
      // 清除登录信息并跳转到登录页
      localStorage.removeItem('user')
      localStorage.removeItem('userId')
      router.push('/login')
    })
    .catch(error => {
      console.error('退出登录失败:', error)
      // 即使API调用失败，也清除本地存储并跳转到登录页
      localStorage.removeItem('user')
      localStorage.removeItem('userId')
      router.push('/login')
    })
}

// 用户信息
const userInfo = ref(null)

// 获取用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
  }
}

// 监听 localStorage 变化
window.addEventListener('storage', (e) => {
  if (e.key === 'user') {
    getUserInfo()
  }
})

// 组件挂载时获取用户信息
onMounted(() => {
  getUserInfo()
})
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  width: 100vw; /* 添加宽度100vw */
  overflow: hidden; /* 防止出现滚动条 */
}

.layout-container {
  height: 100%;
  width: 100%; /* 确保容器宽度100% */
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background-color: #2b3649;
}

.el-menu-vertical {
  border-right: none;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 15px;
}

.header-right {
  display: flex;
  align-items: center;
}

.avatar-container {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.username {
  margin: 0 5px;
}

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