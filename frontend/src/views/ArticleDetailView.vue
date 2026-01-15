<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter, useRoute } from 'vue-router'
import { formatDateTime } from '../utils/dateUtils' // 导入日期格式化函数
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const article = ref(null)
const loading = ref(true)
const comments = ref([])
const newComment = ref('')
const commentLoading = ref(false)
const isFavorite = ref(false)
const user = ref(null)
const relatedArticles = ref([])
const currentYear = computed(() => new Date().getFullYear())

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    // 获取文章详情
    const articleId = route.params.id
    await fetchArticleDetail(articleId)
    await Promise.all([
      fetchComments(articleId),
      checkFavoriteStatus(articleId),
      fetchRelatedArticles(articleId)
    ])
  } else {
    router.push('/login')
  }
})

// 获取文章详情
const fetchArticleDetail = async (id) => {
  loading.value = true
  try {
    const response = await axios.get(`/api/articles/${id}`)
    article.value = response.data
  } catch (error) {
    console.error('获取文章详情失败', error)
    ElMessage.error('获取文章详情失败')
  } finally {
    loading.value = false
  }
}

// 获取评论列表
const fetchComments = async (articleId) => {
  try {
    const response = await axios.get(`/api/api/comments/article/${articleId}`)
    comments.value = response.data || []
  } catch (error) {
    console.error('获取评论失败', error)
  }
}

// 提交评论
const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  
  commentLoading.value = true
  try {
    // 修改为使用请求参数而非请求体
    const response = await axios.post('/api/api/comments/article', null, {
      params: {
        content: newComment.value,
        articleId: article.value.id,
        userId: user.value.id
      }
    })
    
    // 添加新评论到列表
    comments.value.unshift({
      ...response.data,
      author: user.value,
      createTime: new Date()
    })
    
    // 清空评论框
    newComment.value = ''
    ElMessage.success('评论发布成功')
  } catch (error) {
    console.error('发布评论失败', error)
    ElMessage.error('发布评论失败，请稍后重试')
  } finally {
    commentLoading.value = false
  }
}

// 检查收藏状态
const checkFavoriteStatus = async (articleId) => {
  try {
    const response = await axios.get(`/api/api/favorites/check/article`, {
      params: {
        userId: user.value.id,
        articleId: articleId
      }
    })
    isFavorite.value = response.data.favorited
  } catch (error) {
    console.error('检查收藏状态失败', error)
    isFavorite.value = false
  }
}

// 切换收藏状态
const toggleFavorite = async () => {
  try {
    if (isFavorite.value) {
      // 取消收藏 - 已正确使用请求参数
      await axios.delete(`/api/api/favorites/article`, {
        params: {
          userId: user.value.id,
          articleId: article.value.id
        }
      })
      ElMessage.success('已取消收藏')
    } else {
      // 添加收藏 - 修改为使用请求参数而非请求体
      await axios.post('/api/api/favorites/article', null, {
        params: {
          userId: user.value.id,
          articleId: article.value.id
        }
      })
      ElMessage.success('收藏成功')
    }
    // 更新收藏状态
    isFavorite.value = !isFavorite.value
  } catch (error) {
    console.error('操作收藏失败', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 获取相关文章
const fetchRelatedArticles = async (articleId) => {
  try {
    const response = await axios.get('/api/articles', {
      params: {
        page: 0,
        size: 3,
        excludeId: articleId
      }
    })
    relatedArticles.value = response.data.content || []
  } catch (error) {
    console.error('获取相关文章失败', error)
  }
}

// 删除评论
const deleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/api/comments/${commentId}`)
    comments.value = comments.value.filter(comment => comment.id !== commentId)
    ElMessage.success('评论已删除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败', error)
      ElMessage.error('删除评论失败')
    }
  }
}

// 返回文章列表
const goBack = () => {
  router.push('/articles')
}

// 查看相关文章
const viewRelatedArticle = (article) => {
  router.push(`/article/${article.id}`)
}

// 格式化日期函数
const formatDate = (dateInput) => {
  return formatDateTime(dateInput)
}

// 分享文章
const shareArticle = () => {
  // 复制当前页面链接到剪贴板
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制链接失败')
  })
}
</script>

<template>
  <div class="article-detail-page">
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
          <span>返回文章列表</span>
        </button>
      </div>
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-img" />
        <span>天空树洞 - 文章详情</span>
      </div>
      <div class="header-right"></div>
    </header>
    
    <!-- 文章详情 -->
    <div class="content" v-if="!loading">
      <div v-if="article" class="article-container">
        <div class="article-main">
          <h1 class="article-title">{{ article.title }}</h1>
          
          <div class="article-meta">
            <div class="meta-left">
              <div class="meta-item" v-if="article.author">
                <i class="author-icon"></i>
                <span>{{ article.author.username }}</span>
              </div>
              <div class="meta-item">
                <i class="calendar-icon"></i>
                <span>{{ formatDate(article.createTime) }}</span>
              </div>
              <div class="meta-item" v-if="article.category">
                <i class="category-icon"></i>
                <span>{{ article.category.name }}</span>
              </div>
              <div class="meta-item">
                <i class="view-icon"></i>
                <span>{{ article.viewCount || 0 }} 次浏览</span>
              </div>
            </div>
            
            <div class="meta-right">
              <button 
                class="action-btn favorite-btn" 
                :class="{ 'active': isFavorite }"
                @click="toggleFavorite"
              >
                <i class="favorite-icon"></i>
                <span>{{ isFavorite ? '已收藏' : '收藏' }}</span>
              </button>
              
              <button class="action-btn share-btn" @click="shareArticle">
                <i class="share-icon"></i>
                <span>分享</span>
              </button>
            </div>
          </div>
          
          <div class="article-cover" v-if="article.coverImage">
            <img :src="article.coverImage" alt="文章封面" />
          </div>
          
          <div class="article-content" v-html="article.content"></div>
          
          <!-- 文章标签 -->
          <div class="article-tags" v-if="article.tags && article.tags.length > 0">
            <span class="tag-label">标签：</span>
            <div class="tag-list">
              <span 
                v-for="(tag, index) in article.tags" 
                :key="index" 
                class="tag-item"
              >
                {{ tag.name }}
              </span>
            </div>
          </div>
        </div>
        
        <!-- 评论区 -->
        <div class="comment-section">
          <h3 class="section-title">
            <i class="comment-icon"></i>
            <span>评论区</span>
            <span class="comment-count">{{ comments.length }}</span>
          </h3>
          
          <!-- 发表评论 -->
          <div class="comment-form">
            <div class="user-avatar" v-if="user">
              <img v-if="user && user.avatar" :src="user.avatar" alt="头像" />
              <span v-else>{{ user.username.charAt(0) }}</span>
            </div>
            <div class="comment-input-wrapper">
              <textarea 
                v-model="newComment" 
                class="comment-input" 
                placeholder="写下你的评论..."
                rows="3"
              ></textarea>
              <button 
                class="submit-btn" 
                @click="submitComment" 
                :disabled="commentLoading"
              >
                {{ commentLoading ? '提交中...' : '发表评论' }}
              </button>
            </div>
          </div>
          
          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-if="comments.length === 0" class="empty-tip">
              <i class="empty-icon"></i>
              <p>暂无评论，快来发表第一条评论吧！</p>
            </div>
            
            <div 
              v-for="(comment, index) in comments" 
              :key="index" 
              class="comment-item"
            >
              <div class="comment-avatar" v-if="comment.author">
                <img v-if="comment.author && comment.author.avatar" :src="comment.author.avatar" alt="头像" />
                <span v-else>{{ comment.author.username.charAt(0) }}</span>
              </div>
              <div class="comment-content">
                <div class="comment-header">
                  <div class="comment-info">
                    <span class="comment-author" v-if="comment.author">{{ comment.author.username }}</span>
                    <span class="comment-date">{{ formatDate(comment.createTime) }}</span>
                  </div>
                  <button 
                    v-if="user && comment.author && user.id === comment.author.id" 
                    class="delete-btn"
                    @click="deleteComment(comment.id)"
                  >
                    <i class="delete-icon"></i>
                  </button>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-actions">
                  <button class="reply-btn">
                    <i class="reply-icon"></i>
                    <span>回复</span>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 相关文章 -->
      <div class="related-articles" v-if="relatedArticles.length > 0">
        <h3 class="section-title">相关文章</h3>
        <div class="related-list">
          <div 
            v-for="(item, index) in relatedArticles" 
            :key="index" 
            class="related-item"
            @click="viewRelatedArticle(item)"
          >
            <div class="related-image">
              <img :src="item.coverImage || require('@/assets/logo.svg')" alt="封面" />
            </div>
            <div class="related-content">
              <h4 class="related-title">{{ item.title }}</h4>
              <div class="related-meta">
                <span class="related-date">{{ formatDate(item.createTime) }}</span>
                <span class="related-views">{{ item.viewCount || 0 }} 次浏览</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else-if="!loading" class="empty-tip">
        <i class="empty-icon"></i>
        <p>文章不存在或已被删除</p>
        <button class="back-to-list" @click="goBack">返回文章列表</button>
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
.article-detail-page {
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

.article-container {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  margin-bottom: 30px;
}

.article-main {
  padding: 30px;
}

.article-title {
  font-size: 28px;
  font-weight: 800;
  margin-bottom: 20px;
  color: #333;
  line-height: 1.3;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  flex-wrap: wrap;
  gap: 15px;
}

.meta-left {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.meta-right {
  display: flex;
  gap: 10px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
  font-size: 14px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 15px;
  border: 1px solid #e0e0e0;
  background-color: #fff;
  color: #555;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.action-btn:hover {
  background-color: #f9f9f9;
  border-color: #d0d0d0;
}

.favorite-btn.active {
  background-color: #f0e6ff;
  color: #6e5ca4;
  border-color: #6e5ca4;
}

.author-icon, .calendar-icon, .category-icon, .view-icon, .favorite-icon, .share-icon {
  width: 16px;
  height: 16px;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.author-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'); }
.calendar-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M19 3h-1V1h-2v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11zM7 10h5v5H7z"/></svg>'); }
.category-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M10 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z"/></svg>'); }
.view-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/></svg>'); }
.favorite-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M16.5 3c-1.74 0-3.41.81-4.5 2.09C10.91 3.81 9.24 3 7.5 3 4.42 3 2 5.42 2 8.5c0 3.78 3.4 6.86 8.55 11.54L12 21.35l1.45-1.32C18.6 15.36 22 12.28 22 8.5 22 5.42 19.58 3 16.5 3zm-4.4 15.55l-.1.1-.1-.1C7.14 14.24 4 11.39 4 8.5 4 6.5 5.5 5 7.5 5c1.54 0 3.04.99 3.57 2.36h1.87C13.46 5.99 14.96 5 16.5 5c2 0 3.5 1.5 3.5 3.5 0 2.89-3.14 5.74-7.9 10.05z"/></svg>'); }
.favorite-btn.active .favorite-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%236e5ca4"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>'); }
.share-icon { background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23666666"><path d="M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92 1.61 0 2.92-1.31 2.92-2.92s-1.31-2.92-2.92-2.92z"/></svg>'); }

.article-cover {
  margin: 0 -30px 25px;
  text-align: center;
  overflow: hidden;
  max-height: 500px;
}

.article-cover img {
  width: 100%;
  max-height: 500px;
  object-fit: cover;
  transition: transform 0.5s;
}

.article-content {
  line-height: 1.8;
  color: #333;
  font-size: 16px;
}

.article-content img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 20px 0;
}

.article-content p {
  margin-bottom: 20px;
}

.article-content h1, .article-content h2, .article-content h3 {
  margin-top: 30px;
  margin-bottom: 15px;
  color: #333;
}

.article-tags {
  display: flex;
  align-items: center;
  margin-top: 30px;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-label {
  font-weight: 600;
  color: #555;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-item {
  background-color: #f0e6ff;
  color: #6e5ca4;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 13px;
  transition: all 0.2s;
}

.tag-item:hover {
  background-color: #e0d0ff;
}

/* 评论区样式 */
.comment-section {
  padding: 30px;
  border-top: 1px solid #f0f0f0;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 25px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-icon {
  width: 20px;
  height: 20px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%236e5ca4"><path d="M21.99 4c0-1.1-.89-2-1.99-2H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h14l4 4-.01-18zM18 14H6v-2h12v2zm0-3H6V9h12v2zm0-3H6V6h12v2z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.comment-count {
  background-color: #f0e6ff;
  color: #6e5ca4;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 14px;
  margin-left: 5px;
}

.comment-form {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #6e5ca4;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
  flex-shrink: 0;
  overflow: hidden; /* 添加这一行 */
}

.comment-input-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.comment-input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  resize: vertical;
  font-family: inherit;
  font-size: 14px;
  transition: all 0.3s;
}

.comment-input:focus {
  outline: none;
  border-color: #6e5ca4;
  box-shadow: 0 0 0 2px rgba(110, 92, 164, 0.2);
}

.submit-btn {
  align-self: flex-end;
  padding: 8px 20px;
  background-color: #6e5ca4;
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.2s;
}

.submit-btn:hover {
  background-color: #5d4c8c;
}

.submit-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 15px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #6e5ca4;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  flex-shrink: 0;
  overflow: hidden; /* 添加这一行 */
}

.comment-content {
  flex: 1;
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 15px;
  position: relative;
}

.comment-content::before {
  content: '';
  position: absolute;
  left: -8px;
  top: 15px;
  width: 0;
  height: 0;
  border-top: 8px solid transparent;
  border-bottom: 8px solid transparent;
  border-right: 8px solid #f9f9f9;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.comment-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-author {
  font-weight: 600;
  color: #333;
}

.comment-date {
  color: #888;
  font-size: 12px;
}

.delete-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #999;
  padding: 5px;
  border-radius: 50%;
  transition: all 0.2s;
}

.delete-btn:hover {
  background-color: #f0f0f0;
  color: #ff4d4f;
}

.delete-icon {
  width: 14px;
  height: 14px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23999999"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  transition: all 0.2s;
}

.delete-btn:hover .delete-icon {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23ff4d4f"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg>');
}

/* 添加这个样式 */
.comment-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 10px;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 15px;
}

.reply-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  background: none;
  border: none;
  color: #888;
  font-size: 12px;
  cursor: pointer;
  padding: 0;
  transition: all 0.2s;
}

.reply-btn:hover {
  color: #6e5ca4;
}

.reply-icon {
  width: 12px;
  height: 12px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23888888"><path d="M10 9V5l-7 7 7 7v-4.1c5 0 8.5 1.6 11 5.1-1-5-4-10-11-11z"/></svg>');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  transition: all 0.2s;
}

.reply-btn:hover .reply-icon {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%236e5ca4"><path d="M10 9V5l-7 7 7 7v-4.1c5 0 8.5 1.6 11 5.1-1-5-4-10-11-11z"/></svg>');
}

/* 相关文章 */
.related-articles {
  background-color: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
}

.related-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.related-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
  border: 1px solid #f0f0f0;
}

.related-item:hover {
  background-color: #f9f9f9;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  border-color: #e0e0e0;
}

.related-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.related-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.related-item:hover .related-image img {
  transform: scale(1.05);
}

.related-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.related-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 10px;
  color: #333;
  transition: color 0.3s;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.related-item:hover .related-title {
  color: #6e5ca4;
}

.related-meta {
  display: flex;
  justify-content: space-between;
  color: #888;
  font-size: 12px;
  margin-top: auto;
}

/* 空提示样式 */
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

.back-to-list {
  margin-top: 10px;
  padding: 8px 20px;
  background-color: #6e5ca4;
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.back-to-list:hover {
  background-color: #5d4c8c;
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
  
  .article-main {
    padding: 25px;
  }
  
  .comment-section {
    padding: 25px;
  }
  
  .article-title {
    font-size: 24px;
  }
  
  .related-list {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
}

@media (max-width: 768px) {
  .header {
    padding: 15px 20px;
  }
  
  .logo span {
    display: none;
  }
  
  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .meta-right {
    width: 100%;
    justify-content: flex-start;
  }
  
  .article-main {
    padding: 20px;
  }
  
  .comment-section {
    padding: 20px;
  }
  
  .related-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .header-left, .header-right {
    flex: 0;
  }
  
  .article-title {
    font-size: 20px;
  }
  
  .meta-left {
    flex-direction: column;
    gap: 10px;
  }
  
  .comment-form {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .comment-input-wrapper {
    width: 100%;
  }
  
  .submit-btn {
    align-self: flex-end;
  }
  
  .footer {
    padding: 20px;
  }
  
  .footer-links {
    gap: 15px;
  }
}
</style>