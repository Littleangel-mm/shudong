<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { formatDateTime } from '../utils/dateUtils' // 导入日期格式化函数
import { ElMessage } from 'element-plus'

const router = useRouter()
const posts = ref([])
const loading = ref(false)
const error = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const zones = ref([])
const currentZone = ref('')
const user = ref(null)
const dropdownVisible = ref(false)
const searchQuery = ref('')

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    // 获取分区列表
    fetchZones()
    // 获取帖子列表
    fetchPosts()
  } else {
    router.push('/login')
  }
})

// 获取分区列表
const fetchZones = async () => {
  try {
    const response = await axios.get('/zones')
    zones.value = response.data || []
  } catch (error) {
    console.error('获取分区列表失败', error)
    ElMessage.error('获取分区列表失败')
  }
}

// 获取帖子列表
const fetchPosts = async () => {
  loading.value = true
  error.value = ''
  try {
    // 根据是否选择了分区，使用不同的API路径
    let url = '/posts'
    let params = {
      page: currentPage.value - 1,  // 后端分页从0开始
      size: pageSize.value,
      sortBy: 'createTime',
      direction: 'desc'
    }
    
    // 如果选择了分区，使用分区专用API
    if (currentZone.value) {
      url = `/posts/zone/${currentZone.value}`
    }
    
    // 如果有搜索关键词，添加到参数中
    if (searchQuery.value) {
      url = '/posts/search'
      params['keyword'] = searchQuery.value
    }
    
    const response = await axios.get(url, { params })
    
    // 确保数据格式正确
    const postsData = response.data.content || []
    
    // 处理帖子数据，确保字段名称正确
    posts.value = postsData.map(post => ({
      ...post,
      // 确保字段名称正确，处理可能的命名不一致问题
      id: post.id,
      title: post.title,
      content: post.content,
      user: post.user,
      zone: post.zone,
      viewCount: post.viewCount || 0,
      likeCount: post.likeCount || 0,
      commentCount: post.commentCount || 0,
      isTop: post.isTop || false,
      isEssence: post.isEssence || false,
      createTime: post.createTime
    }))
    
    total.value = response.data.totalElements || 0
    
    // 调试输出
    console.log('获取到的帖子数据:', posts.value)
  } catch (err) {
    console.error('获取帖子列表失败', err)
    error.value = '获取帖子列表失败，请稍后重试'
    ElMessage.error('获取帖子列表失败')
  } finally {
    loading.value = false
  }
}

// 切换分区
const changeZone = (zoneId) => {
  currentZone.value = zoneId
  currentPage.value = 1
  fetchPosts()
}

// 查看帖子详情
const viewPostDetail = (post) => {
  router.push(`/post/${post.id}`)
}

// 分页处理
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchPosts()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchPosts()
}

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
  fetchPosts()
}

// 重置筛选
const resetFilters = () => {
  searchQuery.value = ''
  currentZone.value = ''
  currentPage.value = 1
  fetchPosts()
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

// 格式化日期函数
const formatDate = (dateInput) => {
  return formatDateTime(dateInput)
}

// 计算是否有筛选条件
const hasFilters = computed(() => {
  return searchQuery.value || currentZone.value
})

// 返回首页
const goBack = () => {
  router.push('/')
}
</script>

<template>
  <div class="post-page" @click="closeDropdown">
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
        <span>天空树洞 - 帖子信息</span>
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
    
    <!-- 内容区域 -->
    <div class="content">
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">帖子信息</h2>
          <div class="filter-container">
            <div class="search-box">
              <input 
                type="text" 
                v-model="searchQuery" 
                placeholder="搜索帖子标题..." 
                @keyup.enter="handleSearch"
              />
              <button class="search-btn" @click="handleSearch">
                <i class="search-icon"></i>
              </button>
            </div>
            
            <button 
              v-if="hasFilters" 
              class="reset-btn" 
              @click="resetFilters"
            >
              <i class="reset-icon"></i>
              <span>重置</span>
            </button>
          </div>
        </div>
        
        <!-- 分区选择 -->
        <div class="zone-tabs">
          <button 
            class="zone-btn" 
            :class="{ 'active': currentZone === '' }" 
            @click="changeZone('')"
          >
            全部分区
          </button>
          <button 
            v-for="zone in zones" 
            :key="zone.id" 
            class="zone-btn" 
            :class="{ 'active': currentZone === zone.id }" 
            @click="changeZone(zone.id)"
          >
            {{ zone.name }}
          </button>
        </div>
        
        <!-- 错误提示 -->
        <div v-if="error" class="error-tip">
          <i class="error-icon"></i>
          <p>{{ error }}</p>
        </div>
        
        <!-- 帖子列表 -->
        <div v-else-if="!loading" class="post-list">
          <div 
            v-for="(post, index) in posts" 
            :key="index" 
            class="post-card"
            @click="viewPostDetail(post)"
          >
            <div class="post-header">
              <div class="post-title-container">
                <span v-if="post.isTop" class="post-tag top-tag">置顶</span>
                <span v-if="post.isEssence" class="post-tag essence-tag">精华</span>
                <h3 class="post-title">{{ post.title }}</h3>
              </div>
              <div class="post-zone" v-if="post.zone">
                <span>{{ post.zone.name }}</span>
              </div>
            </div>
            
            <div class="post-content">
              <p>{{ post.content }}</p>
            </div>
            
            <div class="post-footer">
              <div class="post-meta">
                <div class="meta-item" v-if="post.user && !post.isAnonymous">
                  <i class="author-icon"></i>
                  <span class="post-author">{{ post.user.username }}</span>
                </div>
                <div class="meta-item" v-else>
                  <i class="author-icon"></i>
                  <span class="post-author">匿名用户</span>
                </div>
                <div class="meta-item">
                  <i class="calendar-icon"></i>
                  <span class="post-time">{{ formatDate(post.createTime) }}</span>
                </div>
              </div>
              
              <div class="post-stats">
                <div class="stat-item">
                  <i class="view-icon"></i>
                  <span>{{ post.viewCount || 0 }}</span>
                </div>
                <div class="stat-item">
                  <i class="like-icon"></i>
                  <span>{{ post.likeCount || 0 }}</span>
                </div>
                <div class="stat-item">
                  <i class="comment-icon"></i>
                  <span>{{ post.commentCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="posts.length === 0" class="empty-tip">
            <i class="empty-icon"></i>
            <p>暂无帖子信息</p>
            <p v-if="hasFilters" class="empty-sub-tip">尝试更改搜索条件或重置筛选</p>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            background
            layout="prev, pager, next, sizes"
            :current-page="currentPage"
            :page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="total"
            @current-change="handleCurrentChange"
            @size-change="handleSizeChange"
          >
          </el-pagination>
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
          © {{ new Date().getFullYear() }} 天空树洞. 保留所有权利.
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* 基础样式 */
.post-page {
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

.logo:hover .logo-img {
  transform: scale(1.1);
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

/* 用户信息样式 */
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

/* 内容区域 */
.content {
  flex: 1;
  padding: 30px 40px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.section {
  background-color: #fff;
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
  flex-wrap: wrap;
  gap: 20px;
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

/* 筛选区域 */
.filter-container {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
}

.search-box {
  display: flex;
  align-items: center;
  position: relative;
}

.search-box input {
  padding: 8px 15px;
  padding-right: 40px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  font-size: 14px;
  width: 200px;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  border-color: #6e5ca4;
  box-shadow: 0 0 0 2px rgba(110, 92, 164, 0.2);
  width: 250px;
}

.search-btn {
  position: absolute;
  right: 5px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-icon {
  width: 16px;
  height: 16px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%236e5ca4"><path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.reset-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 15px;
  background-color: #f0f0f0;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  color: #555;
  cursor: pointer;
  transition: all 0.2s;
}

.reset-btn:hover {
  background-color: #e0e0e0;
}

.reset-icon {
  width: 14px;
  height: 14px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23555555"><path d="M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

/* 分区选择样式 */
.zone-tabs {
  display: flex;
  overflow-x: auto;
  margin-bottom: 25px;
  padding-bottom: 10px;
  gap: 10px;
  scrollbar-width: thin;
  scrollbar-color: #d0d0d0 #f0f0f0;
}

.zone-tabs::-webkit-scrollbar {
  height: 6px;
}

.zone-tabs::-webkit-scrollbar-track {
  background: #f0f0f0;
  border-radius: 10px;
}

.zone-tabs::-webkit-scrollbar-thumb {
  background-color: #d0d0d0;
  border-radius: 10px;
}

.zone-btn {
  padding: 8px 16px;
  background: none;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
  border-radius: 20px;
  transition: all 0.3s;
  color: #555;
}

.zone-btn.active {
  background-color: #6e5ca4;
  color: #fff;
  border-color: #6e5ca4;
  font-weight: 600;
  box-shadow: 0 4px 10px rgba(110, 92, 164, 0.3);
}

.zone-btn:hover:not(.active) {
  background-color: #f0f0f0;
  border-color: #d0d0d0;
  transform: translateY(-2px);
}

/* 提示样式 */
.error-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: #f5222d;
  gap: 15px;
}

.error-icon {
  width: 40px;
  height: 40px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23f5222d"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/></svg>');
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
}

.empty-icon {
  width: 60px;
  height: 60px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23cccccc"><path d="M19 5v14H5V5h14m0-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-4.86 8.86l-3 3.87L9 13.14 6 17h12l-3.86-5.14z"/></svg>');
  background-repeat: no-repeat;
  background-position: center;
  opacity: 0.5;
}

.empty-sub-tip {
  font-size: 14px;
  color: #6e5ca4;
  margin-top: -5px;
}

/* 帖子列表样式 */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s, border-color 0.3s;
  cursor: pointer;
  border: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
  border-color: rgba(110, 92, 164, 0.2);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  gap: 15px;
}

.post-title-container {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.post-tag {
  display: inline-block;
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 4px;
  color: white;
  font-weight: 600;
}

.top-tag {
  background-color: #f5222d;
}

.essence-tag {
  background-color: #52c41a;
}

.post-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  transition: color 0.3s;
  line-height: 1.4;
}

.post-card:hover .post-title {
  color: #6e5ca4;
}

.post-zone {
  background-color: #f0e6ff;
  padding: 5px 12px;
  border-radius: 20px;
  color: #6e5ca4;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
}

.post-content {
  color: #666;
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 20px;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
  flex-wrap: wrap;
  gap: 10px;
}

.post-meta {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #888;
  font-size: 13px;
}

.post-author {
  color: #6e5ca4;
  font-weight: 600;
}

.post-stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #888;
  font-size: 13px;
}

.author-icon, .calendar-icon, .view-icon, .like-icon, .comment-icon {
  width: 16px;
  height: 16px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.author-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'); }
.calendar-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M19 3h-1V1h-2v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11zM7 10h5v5H7z"/></svg>'); }
.view-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/></svg>'); }
.like-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M1 21h4V9H1v12zm22-11c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.59 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-1.91l-.01-.01L23 10z"/></svg>'); }
.comment-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M21.99 4c0-1.1-.89-2-1.99-2H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h14l4 4-.01-18zM18 14H6v-2h12v2zm0-3H6V9h12v2zm0-3H6V6h12v2z"/></svg>'); }

/* 分页容器 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 页脚 */
.footer {
  background-color: #fff;
  padding: 30px 40px;
  margin-top: 40px;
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
  
  .section {
    padding: 25px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 15px 20px;
  }
  
  .logo span {
    font-size: 16px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-container {
    width: 100%;
    justify-content: space-between;
  }
  
  .search-box input {
    width: 150px;
  }
  
  .search-box input:focus {
    width: 180px;
  }
  
  .post-header {
    flex-direction: column;
  }
  
  .post-zone {
    align-self: flex-start;
  }
  
  .post-footer {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .post-stats {
    width: 100%;
    justify-content: space-between;
  }
  
  .footer {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .header-left, .header-right {
    flex: 0;
  }
  
  .logo span {
    display: none;
  }
  
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    width: 100%;
  }
  
  .search-box input, .search-box input:focus {
    width: 100%;
  }
  
  .post-meta {
    flex-direction: column;
    gap: 10px;
  }
  
  .footer-links {
    gap: 15px;
  }
}
</style>