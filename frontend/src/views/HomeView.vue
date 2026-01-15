<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElCarousel, ElCarouselItem } from 'element-plus'
import aboutUsImage from '@/assets/about-us.jpg'
// 导入日期格式化工具
import { formatDateTime } from '@/utils/dateUtils'

const router = useRouter()
const user = ref(null)
const psychInfoList = ref([])
const articles = ref([])
const bannerList = ref([])
const aboutUs = ref(null)
const dropdownVisible = ref(false)
const loading = ref(true)
const currentYear = computed(() => new Date().getFullYear())

// 检查用户是否已登录并加载数据
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    // 并行加载所有数据
    try {
      await Promise.all([
        fetchBanners(),
        fetchPsychInfo(),
        fetchArticles(),
        fetchAboutUs()
      ])
    } catch (error) {
      console.error('加载数据失败', error)
    } finally {
      loading.value = false
    }
  } else {
    router.push('/login')
  }
})

// 获取轮播图数据
const fetchBanners = async () => {
  try {
    const response = await axios.get('/api/api/banners')
    bannerList.value = response.data || []
    if (bannerList.value.length === 0) {
      bannerList.value = [{
        id: 1,
        imageUrl: require('@/assets/logo.svg'),
        title: '校园风景',
        link: '#'
      }]
    }
  } catch (error) {
    console.error('获取轮播图数据失败', error)
    bannerList.value = [{
      id: 1,
      imageUrl: require('@/assets/logo.svg'),
      title: '校园风景',
      link: '#'
    }]
  }
}

// 获取心理资讯列表
const fetchPsychInfo = async () => {
  try {
    const response = await axios.get('/api/psych-info', {
      params: { page: 0, size: 3 }
    })
    psychInfoList.value = response.data.content || []
  } catch (error) {
    console.error('获取心理资讯失败', error)
  }
}

// 获取文章列表
const fetchArticles = async () => {
  try {
    const response = await axios.get('/api/articles', {
      params: { page: 0, size: 5 }
    })
    articles.value = response.data.content || []
  } catch (error) {
    console.error('获取文章列表失败', error)
  }
}

// 获取关于我们的数据
const fetchAboutUs = async () => {
  try {
    const response = await axios.get('/api/api/about')
    // 处理后端返回的数据
    if (response.data) {
      // 如果content是字符串，按换行符分割成数组
      if (typeof response.data.content === 'string') {
        response.data.content = response.data.content.split('\n').filter(p => p.trim() !== '')
      }
      aboutUs.value = response.data
    } else {
      aboutUs.value = null
    }
  } catch (error) {
    console.error('获取关于我们数据失败', error)
    aboutUs.value = {
      title: '关于我们',
      content: [
        '不管你想要怎样的生活，你都要去努力争取，不多努力，你的愿望就会变成空想。',
        '不管你现在处于什么位置，做得怎样，成绩有多差，你都不必为自己的现状感到难过，你仍然有无数的机会。'
      ],
      imageUrl: ''
    }
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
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

// 查看文章详情
const viewArticleDetail = (article) => {
  router.push(`/article/${article.id}`)
}

// 查看更多文章
const viewMoreArticles = () => {
  router.push('/articles')
}

// 查看更多心理资讯
const viewMorePsychInfo = () => {
  router.push('/psych-info')
}
</script>

<template>
  <div class="home-container" @click="closeDropdown">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>
    
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-img" />
        <span>天空树洞</span>
      </div>
      
      <div class="user-info" v-if="user" @click.stop>
        <div class="user-avatar" @click="toggleDropdown">
          <img v-if="user && user.avatar" :src="user.avatar" alt="头像" />
          <span v-else>{{ user.username.charAt(0) }}</span>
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
    </header>
    
    <!-- 主导航菜单 -->
    <nav class="main-nav">
      <div class="nav-container">
        <router-link to="/" class="nav-item">
          <i class="nav-icon home-icon"></i>
          <span>首页</span>
        </router-link>
        <router-link to="/articles" class="nav-item" active-class="active">
          <i class="nav-icon article-icon"></i>
          <span>文章信息</span>
        </router-link>
        <router-link to="/posts" class="nav-item" active-class="active">
          <i class="nav-icon post-icon"></i>
          <span>帖子信息</span>
        </router-link>
        <router-link to="/teachers" class="nav-item" active-class="active">
          <i class="nav-icon profile-icon"></i>
          <span>个人资料</span>
        </router-link>
        <router-link to="/profile" class="nav-item" active-class="active">
          <i class="nav-icon user-icon"></i>
          <span>个人中心</span>
        </router-link>
        <router-link to="/counseling" class="nav-item" active-class="active">
          <i class="nav-icon counseling-icon"></i>
          <span>心理咨询</span>
        </router-link>
      </div>
    </nav>
    
    <!-- 轮播图区域 -->
    <div class="banner-section">
      <el-carousel height="300px" indicator-position="outside" arrow="always" class="banner-carousel" :interval="5000" trigger="hover">
        <el-carousel-item v-for="item in bannerList" :key="item.id">
          <a :href="item.link" class="banner-link">
            <img :src="item.imageUrl" :alt="item.title" class="carousel-img" />
            <div class="carousel-caption">
              <h3>{{ item.title }}</h3>
              <div class="caption-underline"></div>
            </div>
          </a>
        </el-carousel-item>
      </el-carousel>
    </div>
    
    <!-- 内容区域 -->
    <div class="content">
      <!-- 文章信息 -->
      <section class="section article-section">
        <div class="section-header">
          <h2 class="section-title">精选文章</h2>
          <button class="view-more" @click="viewMoreArticles">查看更多</button>
        </div>
        
        <div class="card-grid">
          <div 
            v-for="(item, index) in articles" 
            :key="index" 
            class="article-card"
            @click="viewArticleDetail(item)"
          >
            <div class="card-image">
              <img :src="item.coverImage || require('@/assets/logo.svg')" alt="封面" />
              <div class="card-overlay">
                <span class="read-more">阅读更多</span>
              </div>
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-excerpt" v-if="item.content">{{ item.content.substring(0, 60) }}...</p>
              <div class="card-meta">
                <span class="card-date" v-if="item.createTime">{{ formatDateTime(item.createTime) }}</span>
                <span class="card-author" v-if="item.author">{{ item.author.username }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="articles.length === 0" class="empty-tip">
            <i class="empty-icon"></i>
            <p>暂无文章信息</p>
          </div>
        </div>
      </section>
      
      <!-- 心理资讯 -->
      <section class="section psych-section">
        <div class="section-header">
          <h2 class="section-title">心理资讯</h2>
          <button class="view-more" @click="viewMorePsychInfo">查看更多</button>
        </div>
        
        <div class="psych-grid">
          <div 
            v-for="(item, index) in psychInfoList" 
            :key="index" 
            class="psych-card"
          >
            <div class="psych-image">
              <img :src="item.coverImage || require('@/assets/logo.svg')" alt="封面" />
            </div>
            <div class="psych-content">
              <h3 class="psych-title">{{ item.title }}</h3>
              <div class="psych-info">
                <span class="psych-name" v-if="item.name">{{ item.name }}</span>
                <span class="psych-date" v-if="item.createTime">{{ formatDateTime(item.createTime) }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="psychInfoList.length === 0" class="empty-tip">
            <i class="empty-icon"></i>
            <p>暂无心理资讯</p>
          </div>
        </div>
      </section>
      
      <!-- 关于我们 -->
      <section class="section about-section">
        <h2 class="section-title">关于我们</h2>
        
        <div class="about-container">
          <div class="about-image">
            <img 
              :src="aboutUs && aboutUs.imageUrl ? aboutUs.imageUrl : aboutUsImage" 
              alt="关于我们" 
            />
          </div>
          
          <div class="about-content">
            <h3 class="about-title">{{ aboutUs ? aboutUs.title : '关于我们' }}</h3>
            <div class="about-text">
              <p v-for="(paragraph, index) in (aboutUs ? aboutUs.content : [])" :key="index">{{ paragraph }}</p>
            </div>
          </div>
        </div>
      </section>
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
.home-container {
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

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 700;
  color: #6e5ca4;
}

.logo-img {
  height: 30px;
  width: auto;
  transition: transform 0.3s;
}

.logo:hover .logo-img {
  transform: scale(1.1);
}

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
  background: linear-gradient(135deg, #6e5ca4, #9c88d9);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  overflow: hidden; /* 添加这一行 */
}

/* 添加这个样式 */
.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 0 10px rgba(110, 92, 164, 0.5);
}

.user-dropdown {
  position: relative;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #333;
}

.dropdown-content {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 10px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  width: 150px;
  padding: 8px 0;
  display: none;
  z-index: 10;
  transform: translateY(-10px);
  opacity: 0;
  transition: transform 0.3s, opacity 0.3s;
}

.dropdown-content.show {
  display: block;
  transform: translateY(0);
  opacity: 1;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 15px;
  color: #333;
  text-decoration: none;
  transition: background 0.2s;
}

.dropdown-item:hover {
  background: #f5f5f5;
}

.dropdown-divider {
  height: 1px;
  background: #eee;
  margin: 5px 0;
}

.dropdown-icon {
  width: 16px;
  height: 16px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.profile-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23333"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'); }
.logout-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23e74c3c"><path d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z"/></svg>'); }

.logout-btn {
  width: 100%;
  text-align: left;
  padding: 8px 15px;
  border: none;
  background: none;
  color: #e74c3c;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.logout-btn:hover {
  background: #f5f5f5;
}

/* 导航样式 */
.main-nav {
  background: linear-gradient(to right, #6e5ca4, #9c88d9);
  padding: 0;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.nav-container {
  display: flex;
  justify-content: center;
  max-width: 1200px;
  margin: 0 auto;
  flex-wrap: wrap;
}

.nav-item {
  padding: 15px 25px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
  position: relative;
}

.nav-item:hover {
  color: white;
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-item:hover::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 25%;
  width: 50%;
  height: 3px;
  background-color: white;
  border-radius: 3px 3px 0 0;
}

/* 移除或注释掉以下样式 */
/*
.nav-item.active {
  color: white;
  background-color: rgba(255, 255, 255, 0.15);
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 25%;
  width: 50%;
  height: 3px;
  background-color: white;
  border-radius: 3px 3px 0 0;
}
*/

.nav-icon {
  width: 18px;
  height: 18px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

/* 图标样式 - 使用SVG或图标字体替换 */
.home-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/></svg>'); }
.article-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/></svg>'); }
.post-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M21 6h-2v9H6v2c0 .55.45 1 1 1h11l4 4V7c0-.55-.45-1-1-1zm-4 6V3c0-.55-.45-1-1-1H3c-.55 0-1 .45-1 1v14l4-4h10c.55 0 1-.45 1-1z"/></svg>'); }
.profile-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'); }
.user-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6 3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/></svg>'); }
.counseling-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white"><path d="M21 6h-2v9H6v2c0 .55.45 1 1 1h11l4 4V7c0-.55-.45-1-1-1zm-4 6V3c0-.55-.45-1-1-1H3c-.55 0-1 .45-1 1v14l4-4h10c.55 0 1-.45 1-1z"/></svg>'); }

/* 轮播图样式 */
.banner-section {
  padding: 30px 40px;
  background: linear-gradient(to bottom, #f8f9fa, white);
}

.banner-carousel {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.banner-link {
  display: block;
  height: 100%;
  position: relative;
  overflow: hidden;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.banner-link:hover .carousel-img {
  transform: scale(1.05);
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px 30px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7), transparent);
  color: white;
  transform: translateY(0);
  transition: transform 0.3s;
}

.caption-underline {
  width: 50px;
  height: 3px;
  background-color: #6e5ca4;
  margin-top: 8px;
  transition: width 0.3s;
}

.banner-link:hover .caption-underline {
  width: 80px;
}

.carousel-caption h3 {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

/* 内容区域样式 */
.content {
  flex: 1;
  padding: 40px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.section {
  margin-bottom: 50px;
  background-color: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.section:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  position: relative;
  padding-bottom: 10px;
  margin: 0;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(to right, #6e5ca4, #9c88d9);
  border-radius: 3px;
  transition: width 0.3s;
}

.section:hover .section-title::after {
  width: 100px;
}

.view-more {
  padding: 8px 15px;
  background: none;
  border: 1px solid #6e5ca4;
  color: #6e5ca4;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.view-more:hover {
  background-color: #6e5ca4;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(110, 92, 164, 0.3);
}

/* 文章卡片样式 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
}

.article-card {
  border-radius: 10px;
  overflow: hidden;
  background-color: white;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.article-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.card-image {
  height: 180px;
  overflow: hidden;
  position: relative;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.article-card:hover .card-image img {
  transform: scale(1.05);
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.article-card:hover .card-overlay {
  opacity: 1;
}

.read-more {
  color: white;
  background: rgba(110, 92, 164, 0.8);
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  transform: translateY(20px);
  transition: transform 0.3s;
}

.article-card:hover .read-more {
  transform: translateY(0);
}

.card-content {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.3s;
}

.article-card:hover .card-title {
  color: #6e5ca4;
}

.card-excerpt {
  font-size: 14px;
  color: #666;
  margin: 0 0 15px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #888;
  margin-top: auto;
}

/* 心理资讯样式 */
.psych-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 25px;
}

.psych-card {
  display: flex;
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.psych-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.psych-image {
  width: 120px;
  min-width: 120px;
  height: 120px;
  overflow: hidden;
}

.psych-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.psych-card:hover .psych-image img {
  transform: scale(1.05);
}

.psych-content {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.psych-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #333;
  transition: color 0.3s;
}

.psych-card:hover .psych-title {
  color: #6e5ca4;
}

.psych-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-top: auto;
}

.psych-name {
  color: #6e5ca4;
  font-weight: 500;
  font-size: 14px;
}

.psych-date {
  color: #888;
  font-size: 13px;
}

/* 关于我们样式 */
.about-container {
  display: flex;
  gap: 30px;
  align-items: center;
}

.about-image {
  flex: 1;
  max-width: 40%;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.about-section:hover .about-image {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.about-image img {
  width: 100%;
  height: auto;
  display: block;
  transition: transform 0.5s;
}

.about-section:hover .about-image img {
  transform: scale(1.05);
}

.about-content {
  flex: 1.5;
}

.about-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 20px 0;
  color: #333;
  position: relative;
  padding-bottom: 10px;
}

.about-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(to right, #6e5ca4, #9c88d9);
  border-radius: 3px;
  transition: width 0.3s;
}

.about-section:hover .about-title::after {
  width: 100px;
}

.about-text {
  font-size: 16px;
  line-height: 1.8;
  color: #555;
}

.about-text p {
  margin-bottom: 15px;
  position: relative;
  padding-left: 20px;
}

.about-text p::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #6e5ca4;
}

/* 空提示样式 */
.empty-tip {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  grid-column: 1 / -1;
}

.empty-icon {
  width: 60px;
  height: 60px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23cccccc"><path d="M19 5v14H5V5h14m0-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-4.86 8.86l-3 3.87L9 13.14 6 17h12l-3.86-5.14z"/></svg>');
  background-repeat: no-repeat;
  background-position: center;
  opacity: 0.5;
}

/* 页脚样式 */
.footer {
  background: linear-gradient(to right, #2c3e50, #4a5568);
  color: white;
  padding: 40px;
  margin-top: auto;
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
  font-weight: 600;
}

.footer-logo-img {
  height: 24px;
  width: auto;
  filter: brightness(0) invert(1);
  transition: transform 0.3s;
}

.footer-logo:hover .footer-logo-img {
  transform: rotate(10deg);
}

.footer-links {
  display: flex;
  gap: 20px;
  margin: 15px 0;
  flex-wrap: wrap;
  justify-content: center;
}

.footer-link {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  transition: color 0.3s, transform 0.3s;
  position: relative;
}

.footer-link::after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 0;
  width: 0;
  height: 1px;
  background-color: white;
  transition: width 0.3s;
}

.footer-link:hover {
  color: white;
  transform: translateY(-2px);
}

.footer-link:hover::after {
  width: 100%;
}

.footer-copyright {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .content {
    padding: 30px 20px;
  }
  
  .about-container {
    flex-direction: column;
  }
  
  .about-image {
    max-width: 100%;
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 15px 20px;
  }
  
  .nav-container {
    flex-wrap: wrap;
  }
  
  .nav-item {
    padding: 12px 15px;
    font-size: 14px;
  }
  
  .banner-section {
    padding: 20px;
  }
  
  .card-grid,
  .psych-grid {
    grid-template-columns: 1fr;
  }
  
  .section {
    padding: 20px;
  }
  
  .footer {
    padding: 30px 20px;
  }
}

@media (max-width: 480px) {
  .logo span {
    display: none;
  }
  
  .nav-item span {
    display: none;
  }
  
  .nav-item {
    padding: 15px;
  }
  
  .nav-icon {
    width: 20px;
    height: 20px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .view-more {
    align-self: flex-end;
  }
}
</style>