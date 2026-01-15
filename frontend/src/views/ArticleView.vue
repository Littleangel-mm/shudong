<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { formatDateTime } from '../utils/dateUtils' // 导入日期格式化函数

const router = useRouter()
const articles = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')
const filterCategory = ref('')
const categories = ref([])

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    // 获取文章列表
    fetchArticles()
    // 获取分类列表
    fetchCategories()
  } else {
    router.push('/login')
  }
})

// 获取文章列表
const fetchArticles = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/articles', {
      params: {
        page: currentPage.value - 1,  // 后端分页从0开始
        size: pageSize.value,
        search: searchQuery.value || undefined,
        category: filterCategory.value || undefined
      }
    })
    articles.value = response.data.content || []
    total.value = response.data.totalElements || 0
  } catch (error) {
    console.error('获取文章列表失败', error)
  } finally {
    loading.value = false
  }
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await axios.get('/api/categories')
    categories.value = response.data || []
  } catch (error) {
    console.error('获取分类列表失败', error)
  }
}

// 分页处理
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchArticles()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchArticles()
}

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
  fetchArticles()
}

// 分类筛选
const handleCategoryFilter = () => {
  currentPage.value = 1
  fetchArticles()
}

// 重置筛选
const resetFilters = () => {
  searchQuery.value = ''
  filterCategory.value = ''
  currentPage.value = 1
  fetchArticles()
}

// 查看文章详情
const viewArticleDetail = (article) => {
  // 跳转到文章详情页
  router.push(`/article/${article.id}`)
}

// 返回首页
const goBack = () => {
  router.push('/')
}

// 格式化日期函数
const formatDate = (dateInput) => {
  return formatDateTime(dateInput)
}

// 计算文章摘要
const getExcerpt = (content, length = 150) => {
  if (!content) return ''
  return content.length > length ? content.substring(0, length) + '...' : content
}

// 计算是否有筛选条件
const hasFilters = computed(() => {
  return searchQuery.value || filterCategory.value
})
</script>

<template>
  <div class="article-page">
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
        <span>天空树洞 - 文章信息</span>
      </div>
      <div class="header-right"></div>
    </header>
    
    <!-- 文章列表 -->
    <div class="content">
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">文章信息</h2>
          <div class="filter-container">
            <div class="search-box">
              <input 
                type="text" 
                v-model="searchQuery" 
                placeholder="搜索文章标题..." 
                @keyup.enter="handleSearch"
              />
              <button class="search-btn" @click="handleSearch">
                <i class="search-icon"></i>
              </button>
            </div>
            
            <select 
              v-model="filterCategory" 
              class="category-filter"
              @change="handleCategoryFilter"
            >
              <option value="">全部分类</option>
              <option 
                v-for="category in categories" 
                :key="category.id" 
                :value="category.id"
              >
                {{ category.name }}
              </option>
            </select>
            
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
        
        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>
        
        <div v-else class="article-list">
          <div 
            v-for="(item, index) in articles" 
            :key="index" 
            class="article-card"
            @click="viewArticleDetail(item)"
          >
            <div class="card-image">
              <img :src="item.coverImage || require('@/assets/logo.svg')" alt="文章封面" />
              <div class="card-overlay">
                <span class="read-more">阅读全文</span>
              </div>
            </div>
            <div class="card-content">
              <div class="card-header">
                <h3 class="card-title">{{ item.title }}</h3>
                <span class="card-category" v-if="item.category">{{ item.category.name }}</span>
              </div>
              <p class="card-text">{{ getExcerpt(item.content) }}</p>
              <div class="card-footer">
                <div class="card-meta">
                  <div class="meta-item">
                    <i class="calendar-icon"></i>
                    <span>{{ formatDate(item.createTime) }}</span>
                  </div>
                  <div class="meta-item" v-if="item.author">
                    <i class="author-icon"></i>
                    <span>{{ item.author.username }}</span>
                  </div>
                  <div class="meta-item">
                    <i class="view-icon"></i>
                    <span>{{ item.viewCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="articles.length === 0" class="empty-tip">
            <i class="empty-icon"></i>
            <p>暂无文章信息</p>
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
  </div>
</template>

<style scoped>
/* 基础样式 */
.article-page {
  min-height: 100vh;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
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

.category-filter {
  padding: 8px 15px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  font-size: 14px;
  background-color: white;
  color: #333;
  cursor: pointer;
  transition: all 0.3s;
}

.category-filter:focus {
  outline: none;
  border-color: #6e5ca4;
  box-shadow: 0 0 0 2px rgba(110, 92, 164, 0.2);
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

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
  color: #888;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(110, 92, 164, 0.2);
  border-radius: 50%;
  border-top-color: #6e5ca4;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 文章列表 */
.article-list {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.article-card {
  display: flex;
  border-radius: 12px;
  background-color: #fff;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  border: 1px solid #f0f0f0;
}

.article-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
  border-color: rgba(110, 92, 164, 0.2);
}

.card-image {
  width: 240px;
  min-width: 240px;
  height: 200px;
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
  flex: 1;
  padding: 25px;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  color: #333;
  transition: color 0.3s;
  flex: 1;
}

.article-card:hover .card-title {
  color: #6e5ca4;
}

.card-category {
  background-color: #f0e6ff;
  padding: 5px 10px;
  border-radius: 20px;
  color: #6e5ca4;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  margin-left: 10px;
}

.card-text {
  font-size: 15px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
  flex: 1;
}

.card-footer {
  margin-top: auto;
}

.card-meta {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #888;
  font-size: 13px;
}

.calendar-icon, .author-icon, .view-icon {
  width: 14px;
  height: 14px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.calendar-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M19 3h-1V1h-2v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11zM7 10h5v5H7z"/></svg>'); }
.author-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'); }
.view-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/></svg>'); }

/* 空提示样式 */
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

/* 分页容器 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .content {
    padding: 20px;
  }
  
  .card-image {
    width: 200px;
    min-width: 200px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 15px 20px;
  }
  
  .logo span {
    font-size: 16px;
  }
  
  .section {
    padding: 20px;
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
  
  .article-card {
    flex-direction: column;
  }
  
  .card-image {
    width: 100%;
    height: 180px;
  }
  
  .card-content {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .header-left, .header-right {
    flex: 0;
  }
  
  .logo {
    font-size: 14px;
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
  
  .category-filter {
    width: 100%;
  }
  
  .card-header {
    flex-direction: column;
  }
  
  .card-category {
    margin-left: 0;
    margin-top: 10px;
    align-self: flex-start;
  }
  
  .card-meta {
    flex-direction: column;
    gap: 10px;
  }
}
</style>