<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'
import { useRouter, useRoute } from 'vue-router'
import { formatDateTime } from '../utils/dateUtils' // 导入日期格式化函数
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const post = ref(null)
const loading = ref(true)
const comments = ref([])
const newComment = ref('')
const commentLoading = ref(false)
const isLiked = ref(false)
const user = ref(null)
const currentYear = computed(() => new Date().getFullYear())
const error = ref('')
const replyTo = ref(null) // 添加回复功能的状态
const showUserDropdown = ref(false) // 用户下拉菜单状态

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    // 获取帖子详情
    const postId = route.params.id
    await fetchPostDetail(postId)
    if (post.value) {
      await Promise.all([
        fetchComments(postId),
        checkFavoriteStatus(postId)
      ])
    }
  } else {
    router.push('/login')
  }
})

// 获取帖子详情
const fetchPostDetail = async (id) => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get(`/posts/${id}`)
    post.value = response.data
  } catch (err) {
    console.error('获取帖子详情失败', err)
    error.value = '获取帖子详情失败，该帖子可能不存在或已被删除'
    ElMessage.error('获取帖子详情失败')
  } finally {
    loading.value = false
  }
}

// 获取评论列表
const fetchComments = async (postId) => {
  try {
    const response = await axios.get(`/api/api/comments/post/${postId}`)
    comments.value = response.data || []
  } catch (err) {
    console.error('获取评论失败', err)
    ElMessage.error('获取评论列表失败')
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
    const params = {
      content: newComment.value,
      postId: post.value.id,
      userId: user.value.id
    }
    
    // 如果是回复评论，添加父评论ID
    if (replyTo.value) {
      params.parentId = replyTo.value.id
    }
    
    const response = await axios.post('/api/api/comments/post', null, { params })
    
    // 添加新评论到列表
    const newCommentData = {
      ...response.data,
      user: user.value,
      createTime: new Date()
    }
    
    // 如果是回复，可以添加到对应评论下方
    if (replyTo.value) {
      // 这里简化处理，直接添加到列表顶部
      ElMessage.success('回复发布成功')
    } else {
      ElMessage.success('评论发布成功')
    }
    
    comments.value.unshift(newCommentData)
    
    // 清空评论框和回复状态
    newComment.value = ''
    replyTo.value = null
  } catch (err) {
    console.error('发布评论失败', err)
    ElMessage.error('发布评论失败，请稍后重试')
  } finally {
    commentLoading.value = false
  }
}

// 设置回复目标
const setReplyTarget = (comment) => {
  replyTo.value = comment
  // 聚焦评论输入框
  setTimeout(() => {
    document.querySelector('.comment-input').focus()
  }, 100)
}

// 取消回复
const cancelReply = () => {
  replyTo.value = null
}

// 检查收藏状态
const checkFavoriteStatus = async (postId) => {
  try {
    const response = await axios.get(`/api/api/favorites/check/post`, {
      params: {
        userId: user.value.id,
        postId: postId
      }
    })
    isLiked.value = response.data.favorited
  } catch (err) {
    console.error('检查收藏状态失败', err)
    isLiked.value = false
  }
}

// 切换收藏状态
const toggleLike = async () => {
  try {
    if (isLiked.value) {
      // 取消收藏
      await axios.delete(`/api/api/favorites/post`, {
        params: {
          userId: user.value.id,
          postId: post.value.id
        }
      })
      ElMessage.success('已取消点赞')
    } else {
      // 添加收藏
      await axios.post('/api/api/favorites/post', null, {
        params: {
          userId: user.value.id,
          postId: post.value.id
        }
      })
      ElMessage.success('点赞成功')
    }
    // 更新收藏状态
    isLiked.value = !isLiked.value
  } catch (err) {
    console.error('操作点赞失败', err)
    ElMessage.error('操作失败，请稍后重试')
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
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除评论失败', err)
      ElMessage.error('删除评论失败')
    }
  }
}

// 返回帖子列表
const goBack = () => {
  router.push('/posts')
}

// 格式化日期函数
const formatDate = (dateInput) => {
  return formatDateTime(dateInput)
}

// 分享帖子
const sharePost = () => {
  // 复制当前页面链接到剪贴板
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制链接失败')
  })
}

// 切换用户下拉菜单
const toggleUserDropdown = () => {
  showUserDropdown.value = !showUserDropdown.value
}

// 点击外部关闭下拉菜单
const closeUserDropdown = (event) => {
  const dropdown = document.querySelector('.user-info')
  if (dropdown && !dropdown.contains(event.target)) {
    showUserDropdown.value = false
  }
}

// 添加点击外部关闭下拉菜单的事件监听
onMounted(() => {
  document.addEventListener('click', closeUserDropdown)
})

// 退出登录
const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<template>
  <div class="post-detail-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-overlay">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <el-button class="back-btn" @click="goBack" type="text">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回帖子列表</span>
        </el-button>
      </div>
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-img" />
        <span>天空树洞 - 帖子详情</span>
      </div>
      <div class="header-right">
        <div class="user-info" v-if="user" @click="toggleUserDropdown">
          <div class="user-avatar">
            <span>{{ user.username.charAt(0) }}</span>
          </div>
          <span class="username">{{ user.username }}</span>
          <el-icon><ArrowDown /></el-icon>
          
          <div class="user-dropdown" v-show="showUserDropdown">
            <div class="dropdown-menu">
              <div class="dropdown-item" @click="router.push('/profile')">
                <el-icon><User /></el-icon>
                <span>个人中心</span>
              </div>
              <div class="dropdown-item" @click="logout">
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </header>
    
    <!-- 帖子详情 -->
    <div class="content" v-if="!loading">
      <!-- 错误信息 -->
      <div v-if="error" class="error-message">
        <el-icon class="error-icon"><WarningFilled /></el-icon>
        <p>{{ error }}</p>
        <el-button class="back-to-list" type="primary" @click="goBack">返回帖子列表</el-button>
      </div>
      
      <div v-else-if="post" class="post-container">
        <div class="post-main">
          <h1 class="post-title">{{ post.title }}</h1>
          
          <!-- 帖子标签 -->
          <div class="post-tags" v-if="post.isTop || post.isEssence">
            <el-tag v-if="post.isTop" type="danger" effect="dark" class="tag">置顶</el-tag>
            <el-tag v-if="post.isEssence" type="warning" effect="dark" class="tag">精华</el-tag>
          </div>
          
          <div class="post-meta">
            <div class="meta-left">
              <div class="meta-item" v-if="post.user && !post.isAnonymous">
                <el-icon><User /></el-icon>
                <span>{{ post.user.username }}</span>
              </div>
              <div class="meta-item" v-else>
                <el-icon><User /></el-icon>
                <span>匿名用户</span>
              </div>
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ formatDate(post.createTime) }}</span>
              </div>
              <div class="meta-item" v-if="post.zone">
                <el-icon><Location /></el-icon>
                <span class="zone-link" @click="router.push(`/posts?zone=${post.zone.id}`)">
                  {{ post.zone.name }}
                </span>
              </div>
              <div class="meta-item">
                <el-icon><View /></el-icon>
                <span>{{ post.viewCount || 0 }} 次浏览</span>
              </div>
            </div>
            
            <div class="meta-right">
              <el-button 
                class="action-btn" 
                :type="isLiked ? 'danger' : 'default'" 
                :icon="isLiked ? 'Star' : 'StarFilled'"
                @click="toggleLike"
                size="small"
              >
                {{ isLiked ? '已点赞' : '点赞' }}
              </el-button>
              
              <el-button 
                class="action-btn" 
                type="default" 
                icon="Share"
                @click="sharePost"
                size="small"
              >
                分享
              </el-button>
            </div>
          </div>
          
          <div class="post-content" v-html="post.content"></div>
        </div>
        
        <!-- 评论区 -->
        <div class="comment-section">
          <h3 class="section-title">
            <el-icon><ChatDotRound /></el-icon>
            <span>评论区</span>
            <el-badge :value="comments.length" class="comment-count" type="info" />
          </h3>
          
          <!-- 发表评论 -->
          <div class="comment-form">
            <div class="user-avatar" v-if="user">
              <span>{{ user.username.charAt(0) }}</span>
            </div>
            <div class="comment-input-wrapper">
              <!-- 回复提示 -->
              <div v-if="replyTo" class="reply-info">
                <span>回复 <strong>{{ replyTo.user ? replyTo.user.username : '匿名用户' }}</strong>:</span>
                <el-button type="text" @click="cancelReply" class="cancel-reply">
                  <el-icon><Close /></el-icon>
                </el-button>
              </div>
              
              <el-input 
                v-model="newComment" 
                class="comment-input" 
                type="textarea"
                :placeholder="replyTo ? '写下你的回复...' : '写下你的评论...'"
                :rows="3"
                resize="none"
              />
              
              <el-button 
                type="primary" 
                @click="submitComment" 
                :loading="commentLoading"
                class="submit-btn"
              >
                {{ commentLoading ? '提交中...' : (replyTo ? '发表回复' : '发表评论') }}
              </el-button>
            </div>
          </div>
          
          <!-- 评论列表 -->
          <div class="comment-list">
            <el-empty 
              v-if="comments.length === 0" 
              description="暂无评论，快来发表第一条评论吧！"
              :image-size="100"
            />
            
            <div 
              v-for="(comment, index) in comments" 
              :key="index" 
              class="comment-item"
            >
              <div class="comment-avatar" v-if="comment.user">
                <span>{{ comment.user.username.charAt(0) }}</span>
              </div>
              <div class="comment-content">
                <div class="comment-header">
                  <div class="comment-info">
                    <span class="comment-author" v-if="comment.user">{{ comment.user.username }}</span>
                    <span class="comment-date">{{ formatDate(comment.createTime) }}</span>
                  </div>
                  <div class="comment-actions-top">
                    <el-button 
                      v-if="user && comment.user && user.id === comment.user.id" 
                      class="delete-btn"
                      @click="deleteComment(comment.id)"
                      type="text"
                      size="small"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
                
                <!-- 如果有父评论，显示回复关系 -->
                <div v-if="comment.parentId && comment.parentComment" class="reply-reference">
                  <el-icon><Connection /></el-icon>
                  <span>回复 </span>
                  <span class="parent-author">{{ comment.parentComment.user ? comment.parentComment.user.username : '匿名用户' }}</span>
                </div>
                
                <div class="comment-text">{{ comment.content }}</div>
                
                <div class="comment-actions">
                  <el-button 
                    class="reply-btn" 
                    type="text"
                    @click="setReplyTarget(comment)"
                    size="small"
                  >
                    <el-icon><ChatLineRound /></el-icon>
                    <span>回复</span>
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-logo">
          <img src="@/assets/logo.svg" alt="Logo" class="footer-logo-img" />
          <span>天空树洞</span>
        </div>
        <div class="footer-info">
          <p>© {{ currentYear }} 天空树洞. 保留所有权利.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.post-detail-page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f7fa;
}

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

.loading-icon {
  font-size: 40px;
  color: #409EFF;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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

.back-btn {
  display: flex;
  align-items: center;
  color: #606266;
}

.back-btn .el-icon {
  margin-right: 5px;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.logo-img {
  width: 30px;
  height: 30px;
  margin-right: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  position: relative;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  margin: 0 8px;
  font-size: 14px;
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  width: 150px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  margin-top: 5px;
}

.dropdown-menu {
  padding: 5px 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.dropdown-item:hover {
  background-color: #f5f7fa;
}

.dropdown-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
}

.content {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.post-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  margin-bottom: 20px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.post-container:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.post-main {
  padding: 30px;
}

.post-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #303133;
  line-height: 1.4;
}

.post-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.tag {
  font-size: 12px;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.meta-left {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.meta-item {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
}

.meta-item .el-icon {
  margin-right: 5px;
  font-size: 16px;
}

.post-content {
  line-height: 1.8;
  color: #303133;
  word-break: break-word;
  font-size: 16px;
}

.comment-section {
  padding: 30px;
  border-top: 1px solid #f0f0f0;
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.section-title .el-icon {
  margin-right: 10px;
  font-size: 22px;
  color: #409EFF;
}

.comment-count {
  margin-left: 10px;
}

.comment-form {
  display: flex;
  margin-bottom: 30px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  margin-right: 15px;
  flex-shrink: 0;
}

.comment-input-wrapper {
  flex: 1;
}

.reply-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.cancel-reply {
  padding: 2px;
}

.comment-input {
  margin-bottom: 10px;
}

.submit-btn {
  float: right;
}

.comment-list {
  margin-top: 30px;
}

.comment-item {
  display: flex;
  margin-bottom: 25px;
  padding-bottom: 25px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  margin-right: 15px;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.comment-info {
  display: flex;
  align-items: center;
}

.comment-author {
  font-weight: 600;
  margin-right: 10px;
  color: #303133;
}

.comment-date {
  color: #909399;
  font-size: 12px;
}

.reply-reference {
  background-color: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
}

.reply-reference .el-icon {
  margin-right: 5px;
  color: #909399;
}

.parent-author {
  font-weight: 600;
  color: #409EFF;
  margin-left: 5px;
}

.comment-text {
  line-height: 1.6;
  color: #303133;
  margin-bottom: 10px;
  font-size: 15px;
}

.comment-actions {
  display: flex;
  gap: 15px;
}

.reply-btn {
  color: #909399;
  display: flex;
  align-items: center;
}

.reply-btn:hover {
  color: #409EFF;
}

.reply-btn .el-icon {
  margin-right: 5px;
}

.footer {
  background-color: #fff;
  padding: 20px;
  text-align: center;
  border-top: 1px solid #f0f0f0;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.footer-logo {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.footer-logo-img {
  width: 30px;
  height: 30px;
  margin-right: 10px;
}

.footer-info {
  color: #909399;
  font-size: 14px;
}

.error-message {
  text-align: center;
  padding: 50px 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.error-icon {
  font-size: 48px;
  color: #F56C6C;
  margin-bottom: 20px;
}

.error-message p {
  color: #F56C6C;
  margin-bottom: 20px;
  font-size: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 10px 15px;
  }
  
  .logo span {
    display: none;
  }
  
  .post-main, .comment-section {
    padding: 20px;
  }
  
  .post-title {
    font-size: 22px;
  }
  
  .meta-left {
    flex-direction: column;
    gap: 8px;
  }
  
  .meta-right {
    flex-direction: column;
    gap: 8px;
  }
  
  .comment-form {
    flex-direction: column;
  }
  
  .user-avatar {
    margin-bottom: 10px;
    align-self: center;
  }
  
  .comment-item {
    flex-direction: column;
  }
  
  .comment-avatar {
    margin-bottom: 10px;
    align-self: flex-start;
  }
}
.zone-link {
  cursor: pointer;
  color: #6e5ca4;
  text-decoration: underline;
}

.zone-link:hover {
  color: #8a76c5;
}
</style>