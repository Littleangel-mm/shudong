<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import logoSvg from '@/assets/logo.svg'

const router = useRouter()
const user = ref(null)
const psychInfoList = ref([])
const loading = ref(true)
const dropdownVisible = ref(false)
const currentYear = computed(() => new Date().getFullYear())

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    fetchPsychInfo()
  } else {
    router.push('/login')
  }
})

// 获取心理资讯列表
const fetchPsychInfo = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/psych-info')
    psychInfoList.value = response.data.content || []
  } catch (error) {
    console.error('获取心理资讯失败', error)
  } finally {
    loading.value = false
  }
}

// 返回首页
const goBack = () => {
  router.push('/')
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString()
}

// 切换下拉菜单显示状态
const toggleDropdown = (event) => {
  event.stopPropagation()
  dropdownVisible.value = !dropdownVisible.value
}

// 关闭下拉菜单
const closeDropdown = () => {
  dropdownVisible.value = false
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<template>
  <div class="teacher-profile-page" @click="closeDropdown">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>
    
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">
          <i class="back-icon"></i>
          <span>返回首页</span>
        </button>
      </div>
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-img" />
        <span>天空树洞 - 心理老师资料</span>
      </div>
      <div class="header-right">
        <div class="user-info" v-if="user" @click.stop>
          <div class="user-avatar" @click="toggleDropdown">
            <span>{{ user.username.charAt(0) }}</span>
          </div>
          <div class="user-dropdown">
            <span class="username">{{ user.username }}</span>
            <div class="dropdown-content" :class="{ 'show': dropdownVisible }">
              <router-link to="/profile" class="dropdown-item">
                <i class="dropdown-icon profile-icon"></i>
                <span>个人中心</span>
              </router-link>
              <div class="dropdown-divider"></div>
              <button class="logout-btn" @click="handleLogout">
                <i class="dropdown-icon logout-icon"></i>
                <span>退出登录</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </header>
    
    <!-- 心理老师资料内容 -->
    <div class="content">
      <div class="section-header">
        <h1 class="page-title">心理老师资料</h1>
        <p class="section-desc">我们的专业心理老师团队随时为您提供帮助和支持</p>
      </div>
      
      <div v-if="!loading && psychInfoList.length > 0" class="teacher-grid">
        <div 
          v-for="(item, index) in psychInfoList" 
          :key="index" 
          class="teacher-card"
        >
          <div class="teacher-avatar">
            <img :src="item.coverImage || logoSvg" alt="头像" />
          </div>
          <div class="teacher-info">
            <h2 class="teacher-name">{{ item.name || '未知' }}</h2>
            <div class="teacher-title">{{ item.title }}</div>
            <div class="teacher-description" v-if="item.content">
              {{ item.content }}
            </div>
            <div class="teacher-contact" v-if="item.contact">
              <i class="contact-icon"></i>
              <span>{{ item.contact }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else-if="!loading && psychInfoList.length === 0" class="empty-tip">
        <i class="empty-icon"></i>
        <p>暂无心理老师信息</p>
      </div>
    </div>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-logo">
          <img src="@/assets/logo.svg" alt="Logo" class="footer-logo-img" />
          <span>天空树洞</span>
        </div>
        <div class="footer-links">
          <a href="#" class="footer-link">关于我们</a>
          <a href="#" class="footer-link">联系方式</a>
          <a href="#" class="footer-link">使用条款</a>
          <a href="#" class="footer-link">隐私政策</a>
        </div>
        <div class="footer-copyright">
          © {{ currentYear }} 天空树洞. 保留所有权利.
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* 基础样式 */
.teacher-profile-page {
  min-height: 100vh;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
  position: relative;
}

/* 加载状态 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.9);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(110, 92, 164, 0.2);
  border-radius: 50%;
  border-top-color: #6e5ca4;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 头部样式 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 40px;
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left, .header-right {
  flex: 1;
}

.header-right {
  display: flex;
  justify-content: flex-end;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 700;
  color: #6e5ca4;
}

.logo-img {
  height: 24px;
  width: auto;
  transition: transform 0.3s;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border: none;
  background-color: #f0f0f0;
  color: #555;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.back-btn:hover {
  background-color: #e0e0e0;
  transform: translateX(-2px);
}

.back-icon {
  width: 16px;
  height: 16px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23555555"><path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #6e5ca4;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.user-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(110, 92, 164, 0.3);
}

.user-dropdown {
  position: relative;
}

.username {
  font-weight: 500;
  color: #333;
}

.dropdown-content {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 10px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  width: 160px;
  z-index: 10;
  overflow: hidden;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s;
}

.dropdown-content.show {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px;
  color: #333;
  text-decoration: none;
  transition: all 0.2s;
}

.dropdown-item:hover {
  background-color: #f5f5f5;
}

.dropdown-divider {
  height: 1px;
  background-color: #eee;
  margin: 5px 0;
}

.dropdown-icon {
  width: 16px;
  height: 16px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.profile-icon {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>');
}

.logout-icon {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z"/></svg>');
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 12px 15px;
  border: none;
  background: none;
  color: #333;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  background-color: #f5f5f5;
}

/* 内容区域 */
.content {
  flex: 1;
  padding: 30px 40px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.section-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  margin-bottom: 10px;
  color: #333;
  position: relative;
  display: inline-block;
}

.page-title::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 3px;
  background: linear-gradient(90deg, #6e5ca4, #9c8ad6);
  border-radius: 3px;
}

.section-desc {
  color: #666;
  font-size: 16px;
  max-width: 600px;
  margin: 0 auto;
  line-height: 1.6;
}

.teacher-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 30px;
  margin-top: 20px;
}

.teacher-card {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  display: flex;
  flex-direction: column;
}

.teacher-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.teacher-avatar {
  height: 220px;
  overflow: hidden;
}

.teacher-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.teacher-card:hover .teacher-avatar img {
  transform: scale(1.05);
}

.teacher-info {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.teacher-name {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 5px 0;
  color: #333;
}

.teacher-title {
  font-size: 14px;
  color: #6e5ca4;
  margin-bottom: 15px;
  font-weight: 600;
}

.teacher-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.6;
  flex: 1;
}

.teacher-contact {
  font-size: 14px;
  color: #333;
  padding: 10px 0;
  border-top: 1px solid #eee;
  display: flex;
  align-items: center;
  gap: 8px;
}

.contact-icon {
  width: 16px;
  height: 16px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.empty-tip {
  text-align: center;
  padding: 50px 20px;
  color: #999;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  width: 60px;
  height: 60px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23cccccc"><path d="M19 5v14H5V5h14m0-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-4.86 8.86l-3 3.87L9 13.14 6 17h12l-3.86-5.14z"/></svg>');
  background-repeat: no-repeat;
  background-position: center;
  opacity: 0.5;
}

/* 页脚 */
.footer {
  background-color: #fff;
  padding: 30px 40px;
  margin-top: auto;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 700;
  color: #6e5ca4;
}

.footer-logo-img {
  height: 24px;
  width: auto;
}

.footer-links {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  justify-content: center;
}

.footer-link {
  color: #666;
  text-decoration: none;
  transition: color 0.2s;
}

.footer-link:hover {
  color: #6e5ca4;
}

.footer-copyright {
  color: #999;
  font-size: 14px;
  text-align: center;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .content {
    padding: 20px;
  }
  
  .teacher-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 15px 20px;
  }
  
  .logo span {
    display: none;
  }
  
  .teacher-grid {
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  }
  
  .teacher-avatar {
    height: 180px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .section-desc {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .header-left, .header-right {
    flex: 0;
  }
  
  .teacher-grid {
    grid-template-columns: 1fr;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .footer {
    padding: 20px;
  }
  
  .footer-links {
    gap: 15px;
  }
}
</style>