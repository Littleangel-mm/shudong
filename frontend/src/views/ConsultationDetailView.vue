<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getConsultationDetail, getConsultationMessages, sendConsultationMessage } from '../api/consultation'
import logoSvg from '@/assets/logo.svg'
import { formatDateTime } from '../utils/dateUtils'

const route = useRoute()
const router = useRouter()
const consultationId = ref(parseInt(route.params.id as string))
const consultation = ref(null)
const messages = ref([])
const loading = ref(true)
const messageLoading = ref(true)
const user = ref(null)
const newMessage = ref('')
const sending = ref(false)

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    fetchConsultationDetail()
    fetchMessages()
  } else {
    router.push('/login')
  }
})

// 获取咨询详情
const fetchConsultationDetail = async () => {
  try {
    loading.value = true
    const response = await getConsultationDetail(consultationId.value)
    consultation.value = response.data
    loading.value = false
  } catch (error) {
    console.error('获取咨询详情失败', error)
    loading.value = false
  }
}

// 获取咨询消息
const fetchMessages = async () => {
  try {
    messageLoading.value = true
    const response = await getConsultationMessages(consultationId.value)
    messages.value = response.data || []
    messageLoading.value = false
  } catch (error) {
    console.error('获取咨询消息失败', error)
    messageLoading.value = false
  }
}

// 发送消息
const sendMessage = async () => {
  if (!newMessage.value.trim()) {
    return
  }
  
  if (!user.value || !user.value.id) {
    alert('请先登录')
    return
  }
  
  try {
    sending.value = true
    await sendConsultationMessage(
      consultationId.value,
      { content: newMessage.value },
      user.value.id
    )
    
    // 清空消息输入框
    newMessage.value = ''
    
    // 重新获取消息列表
    await fetchMessages()
    sending.value = false
  } catch (error) {
    console.error('发送消息失败', error)
    sending.value = false
    alert('发送失败，请稍后再试')
  }
}

// 返回咨询列表
const goBack = () => {
  router.push('/counseling')
}

// 格式化时间
// 替换原来的formatTime函数
const formatTime = (timeStr) => {
  return formatDateTime(timeStr)
}

// 判断消息是否由当前用户发送
const isCurrentUserMessage = (message) => {
  return message.sender && user.value && message.sender.id === user.value.id
}
</script>

<template>
  <div class="consultation-detail-page">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="logo">天空树洞</div>
      <button class="back-btn" @click="goBack">返回咨询列表</button>
    </header>
    
    <!-- 咨询详情内容 -->
    <div class="content">
      <div v-if="loading" class="loading-tip">加载中...</div>
      
      <div v-else-if="consultation" class="consultation-container">
        <!-- 咨询基本信息 -->
        <div class="consultation-header">
          <h1 class="consultation-title">{{ consultation.title }}</h1>
          <span class="consultation-status" :class="consultation.status?.toLowerCase()">
            {{ consultation.status === 'ONGOING' ? '进行中' : 
               consultation.status === 'COMPLETED' ? '已完成' : '已关闭' }}
          </span>
        </div>
        
        <div class="consultation-info">
          <div class="info-item">
            <span class="info-label">咨询师：</span>
            <span class="info-value">{{ consultation.teacherName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">创建时间：</span>
            <span class="info-value">{{ formatTime(consultation.createTime) }}</span>
          </div>
          <div class="info-item" v-if="consultation.description">
            <span class="info-label">问题描述：</span>
            <span class="info-value">{{ consultation.description }}</span>
          </div>
        </div>
        
        <!-- 消息列表 -->
        <div class="message-section">
          <h2 class="section-title">咨询消息</h2>
          
          <div v-if="messageLoading" class="loading-tip">加载消息中...</div>
          
          <div v-else-if="messages.length === 0" class="empty-tip">暂无消息记录</div>
          
          <div v-else class="message-list">
            <div 
              v-for="message in messages" 
              :key="message.id" 
              class="message-item"
              :class="{ 'self-message': isCurrentUserMessage(message) }"
            >
              <div class="message-avatar">
                <img :src="logoSvg" alt="头像" />
              </div>
              <div class="message-content">
                <div class="message-header">
                  <span class="message-sender">{{ isCurrentUserMessage(message) ? '我' : message.senderName }}</span>
                  <span class="message-time">{{ formatTime(message.createTime) }}</span>
                </div>
                <div class="message-text">{{ message.content }}</div>
              </div>
            </div>
          </div>
          
          <!-- 发送消息 -->
          <div class="message-input-container" v-if="consultation.status === 'ONGOING'">
            <textarea 
              v-model="newMessage" 
              class="message-input" 
              placeholder="请输入消息内容..."
              :disabled="sending"
            ></textarea>
            <button 
              class="send-btn" 
              @click="sendMessage" 
              :disabled="sending || !newMessage.trim()"
            >
              {{ sending ? '发送中...' : '发送' }}
            </button>
          </div>
          
          <div v-else class="closed-tip">
            该咨询已{{ consultation.status === 'COMPLETED' ? '完成' : '关闭' }}，无法继续发送消息
          </div>
        </div>
      </div>
      
      <div v-else class="error-tip">未找到咨询信息或加载失败</div>
    </div>
  </div>
</template>

<style scoped>
.consultation-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo {
  font-size: 18px;
  font-weight: bold;
  color: #6e5ca4;
}

.back-btn {
  padding: 5px 10px;
  border: none;
  background-color: #f5f5f5;
  color: #333;
  border-radius: 4px;
  cursor: pointer;
}

.back-btn:hover {
  background-color: #e0e0e0;
}

.content {
  padding: 20px 30px;
  max-width: 800px;
  margin: 0 auto;
}

.consultation-container {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.consultation-header {
  padding: 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.consultation-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
  color: #333;
}

.consultation-status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.consultation-status.ongoing {
  background-color: #e6f7ff;
  color: #1890ff;
}

.consultation-status.completed {
  background-color: #f6ffed;
  color: #52c41a;
}

.consultation-status.closed {
  background-color: #fff1f0;
  color: #ff4d4f;
}

.consultation-info {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.info-item {
  margin-bottom: 10px;
  font-size: 14px;
}

.info-label {
  color: #999;
  margin-right: 5px;
}

.info-value {
  color: #333;
}

.message-section {
  padding: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 15px 0;
  color: #333;
}

.message-list {
  margin-bottom: 20px;
}

.message-item {
  display: flex;
  margin-bottom: 15px;
}

.self-message {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 10px;
}

.self-message .message-avatar {
  margin-right: 0;
  margin-left: 10px;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-content {
  max-width: 70%;
}

.message-header {
  margin-bottom: 5px;
  display: flex;
  align-items: center;
}

.self-message .message-header {
  justify-content: flex-end;
}

.message-sender {
  font-size: 12px;
  font-weight: 500;
  color: #666;
  margin-right: 5px;
}

.self-message .message-sender {
  margin-right: 0;
  margin-left: 5px;
  order: 2;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-text {
  padding: 10px 15px;
  background-color: #f0f0f0;
  border-radius: 4px;
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  word-break: break-word;
}

.self-message .message-text {
  background-color: #e6f7ff;
  color: #1890ff;
  text-align: right;
}

.message-input-container {
  display: flex;
  margin-top: 20px;
}

.message-input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  resize: vertical;
  min-height: 60px;
}

.send-btn {
  margin-left: 10px;
  padding: 0 20px;
  background-color: #6e5ca4;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.send-btn:hover:not(:disabled) {
  background-color: #5a4a87;
}

.send-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.loading-tip, .empty-tip, .error-tip, .closed-tip {
  text-align: center;
  padding: 50px 0;
  color: #999;
  font-size: 16px;
}

.error-tip {
  color: #ff4d4f;
}

.closed-tip {
  padding: 20px 0;
  color: #ff4d4f;
  font-style: italic;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .content {
    padding: 15px;
  }
  
  .message-content {
    max-width: 85%;
  }
}
</style>