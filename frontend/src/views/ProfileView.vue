<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '@/utils/dateUtils'

const router = useRouter()
const user = ref(null)
const loading = ref(true)
const activeTab = ref('profile')
const isEditing = ref(false)
const avatarPreview = ref('')
const dropdownVisible = ref(false)
const currentYear = computed(() => new Date().getFullYear())

// 用户表单数据
const userForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  introduction: ''
})

// 密码表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 检查用户是否已登录
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    fetchUserInfo()
  } else {
    router.push('/login')
  }
})

// 获取用户详细信息
const fetchUserInfo = async () => {
  if (!user.value || !user.value.id) return
  
  try {
    loading.value = true
    const response = await axios.get(`/users/${user.value.id}`)
    if (response.data) {
      // 更新本地用户信息
      user.value = response.data
      localStorage.setItem('user', JSON.stringify(response.data))
      
      // 填充表单数据
      userForm.username = response.data.username || ''
      userForm.realName = response.data.realName || ''
      userForm.phone = response.data.phone || ''
      userForm.email = response.data.email || ''
      userForm.avatar = response.data.avatar || ''
      userForm.introduction = response.data.introduction || ''
      
      // 设置头像预览
      avatarPreview.value = response.data.avatar || ''
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
    ElMessage.error('获取用户信息失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 开始编辑个人资料
const startEditing = () => {
  isEditing.value = true
}

// 取消编辑
const cancelEditing = () => {
  isEditing.value = false
  // 重置表单数据
  if (user.value) {
    userForm.username = user.value.username || ''
    userForm.realName = user.value.realName || ''
    userForm.phone = user.value.phone || ''
    userForm.email = user.value.email || ''
    userForm.avatar = user.value.avatar || ''
    userForm.introduction = user.value.introduction || ''
    avatarPreview.value = user.value.avatar || ''
  }
}

// 保存个人资料
const saveProfile = async () => {
  if (!user.value || !user.value.id) return
  
  try {
    loading.value = true
    const updateData = {
      realName: userForm.realName,
      phone: userForm.phone,
      email: userForm.email,
      avatar: userForm.avatar,
      introduction: userForm.introduction
    }
    
    const response = await axios.put(`/users/${user.value.id}`, updateData)
    if (response.data) {
      // 更新本地用户信息
      user.value = response.data
      localStorage.setItem('user', JSON.stringify(response.data))
      ElMessage.success('个人资料更新成功')
      isEditing.value = false
    }
  } catch (error) {
    console.error('更新个人资料失败', error)
    ElMessage.error('更新个人资料失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 修改密码
const changePassword = async () => {
  if (!user.value || !user.value.id) return
  
  // 验证新密码
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  
  if (passwordForm.newPassword.length < 6) {
    ElMessage.error('新密码长度不能少于6个字符')
    return
  }
  
  try {
    loading.value = true
    await axios.put(`/users/${user.value.id}/password`, null, {
      params: {
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      }
    })
    
    ElMessage.success('密码修改成功')
    // 清空密码表单
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改密码失败', error)
    ElMessage.error('修改密码失败，请确认原密码是否正确')
  } finally {
    loading.value = false
  }
}

// 预览头像
const handleAvatarPreview = () => {
  avatarPreview.value = userForm.avatar
}

// 返回首页
const goBack = () => {
  router.push('/')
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
  <div class="profile-page" @click="closeDropdown">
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
        <span>天空树洞 - 个人中心</span>
      </div>
      <div class="header-right">
        <div class="user-info" v-if="user" @click.stop>
          <div class="user-avatar" @click="toggleDropdown">
            <img v-if="user.avatar" :src="user.avatar" alt="头像" />
            <span v-else>{{ user.username.charAt(0) }}</span>
          </div>
          <div class="user-dropdown">
            <span class="username">{{ user.username }}</span>
            <div class="dropdown-content" :class="{ 'show': dropdownVisible }">
              <router-link to="/profile" class="dropdown-item active">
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
    
    <!-- 个人中心内容 -->
    <div class="content">
      <div class="profile-container">
        <div class="profile-header">
          <h1>个人中心</h1>
          <p>查看和管理您的个人信息</p>
        </div>
        
        <div class="profile-tabs">
          <div 
            class="tab" 
            :class="{ 'active': activeTab === 'profile' }" 
            @click="activeTab = 'profile'"
          >
            <i class="tab-icon profile-icon"></i>
            <span>个人资料</span>
          </div>
          <div 
            class="tab" 
            :class="{ 'active': activeTab === 'password' }" 
            @click="activeTab = 'password'"
          >
            <i class="tab-icon password-icon"></i>
            <span>修改密码</span>
          </div>
        </div>
        
        <!-- 个人资料标签页 -->
        <div v-if="activeTab === 'profile'" class="tab-content">
          <div class="profile-card">
            <div class="profile-info" v-if="!isEditing">
              <div class="avatar-container">
                <div class="avatar">
                  <img v-if="user && user.avatar" :src="user.avatar" alt="头像" />
                  <span v-else>{{ user ? user.username.charAt(0) : '' }}</span>
                </div>
              </div>
              
              <div class="info-list">
                <div class="info-item">
                  <span class="info-label">用户名</span>
                  <span class="info-value">{{ user ? user.username : '' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">真实姓名</span>
                  <span class="info-value">{{ user && user.realName ? user.realName : '未设置' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">电话</span>
                  <span class="info-value">{{ user && user.phone ? user.phone : '未设置' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">邮箱</span>
                  <span class="info-value">{{ user && user.email ? user.email : '未设置' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">角色</span>
                  <span class="info-value">{{ user ? user.role : '' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">注册时间</span>
                  <span class="info-value">{{ user && user.createTime ? formatDateTime(user.createTime) : '' }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">个人简介</span>
                  <span class="info-value">{{ user && user.introduction ? user.introduction : '未设置' }}</span>
                </div>
              </div>
              
              <div class="profile-actions">
                <button class="edit-btn" @click="startEditing">编辑资料</button>
              </div>
            </div>
            
            <!-- 编辑模式 -->
            <div class="profile-edit" v-if="isEditing">
              <div class="avatar-edit">
                <div class="avatar-preview">
                  <img v-if="avatarPreview" :src="avatarPreview" alt="头像预览" />
                  <span v-else>{{ userForm.username.charAt(0) }}</span>
                </div>
                <div class="avatar-input">
                  <input 
                    type="text" 
                    v-model="userForm.avatar" 
                    placeholder="请输入头像URL" 
                    @blur="handleAvatarPreview"
                  />
                  <button class="preview-btn" @click="handleAvatarPreview">预览</button>
                </div>
              </div>
              
              <div class="form-group">
                <label>用户名</label>
                <input type="text" v-model="userForm.username" disabled />
                <span class="form-hint">用户名不可修改</span>
              </div>
              
              <div class="form-group">
                <label>真实姓名</label>
                <input type="text" v-model="userForm.realName" placeholder="请输入真实姓名" />
              </div>
              
              <div class="form-group">
                <label>电话</label>
                <input type="text" v-model="userForm.phone" placeholder="请输入电话号码" />
              </div>
              
              <div class="form-group">
                <label>邮箱</label>
                <input type="email" v-model="userForm.email" placeholder="请输入邮箱地址" />
              </div>
              
              <div class="form-group">
                <label>个人简介</label>
                <textarea 
                  v-model="userForm.introduction" 
                  placeholder="请输入个人简介" 
                  rows="4"
                ></textarea>
              </div>
              
              <div class="form-actions">
                <button class="cancel-btn" @click="cancelEditing">取消</button>
                <button class="save-btn" @click="saveProfile">保存</button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 修改密码标签页 -->
        <div v-if="activeTab === 'password'" class="tab-content">
          <div class="password-card">
            <h2>修改密码</h2>
            <p class="password-tip">为了保证账号安全，建议定期修改密码</p>
            
            <div class="form-group">
              <label>原密码</label>
              <input 
                type="password" 
                v-model="passwordForm.oldPassword" 
                placeholder="请输入原密码" 
              />
            </div>
            
            <div class="form-group">
              <label>新密码</label>
              <input 
                type="password" 
                v-model="passwordForm.newPassword" 
                placeholder="请输入新密码" 
              />
              <span class="form-hint">密码长度不少于6个字符</span>
            </div>
            
            <div class="form-group">
              <label>确认新密码</label>
              <input 
                type="password" 
                v-model="passwordForm.confirmPassword" 
                placeholder="请再次输入新密码" 
              />
            </div>
            
            <div class="form-actions">
              <button class="save-btn" @click="changePassword">确认修改</button>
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
.profile-page {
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
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 顶部导航栏 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left, .header-right {
  flex: 1;
}

.header-left {
  display: flex;
  justify-content: flex-start;
}

.header-right {
  display: flex;
  justify-content: flex-end;
}

.back-btn {
  display: flex;
  align-items: center;
  background: none;
  border: none;
  color: #6e5ca4;
  cursor: pointer;
  font-size: 14px;
  padding: 5px 10px;
  transition: all 0.3s ease;
}

.back-btn:hover {
  color: #9c88d9;
}

.back-icon {
  display: inline-block;
  width: 16px;
  height: 16px;
  margin-right: 5px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%236e5ca4'%3E%3Cpath d='M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z'/%3E%3C/svg%3E");
  background-size: contain;
  background-repeat: no-repeat;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-img {
  height: 30px;
  margin-right: 10px;
}

.logo span {
  font-size: 18px;
  font-weight: 600;
  color: #6e5ca4;
}

/* 用户信息和下拉菜单 */
.user-info {
  position: relative;
  display: flex;
  align-items: center;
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
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  overflow: hidden;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-dropdown {
  position: relative;
}

.username {
  margin-left: 10px;
  font-size: 14px;
  color: #333;
}

.dropdown-content {
  position: absolute;
  top: 45px;
  right: 0;
  width: 180px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  padding: 10px 0;
  z-index: 10;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s ease;
}

.dropdown-content.show {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.dropdown-item {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  color: #333;
  text-decoration: none;
  transition: background-color 0.3s ease;
}

.dropdown-item:hover, .dropdown-item.active {
  background-color: #f5f5f5;
  color: #6e5ca4;
}

.dropdown-icon {
  width: 16px;
  height: 16px;
  margin-right: 10px;
  background-size: contain;
  background-repeat: no-repeat;
}

.profile-icon {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%236e5ca4'%3E%3Cpath d='M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z'/%3E%3C/svg%3E");
}

.logout-icon {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%236e5ca4'%3E%3Cpath d='M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z'/%3E%3C/svg%3E");
}

.dropdown-divider {
  height: 1px;
  background-color: #eee;
  margin: 5px 0;
}

.logout-btn {
  width: 100%;
  text-align: left;
  background: none;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  padding: 10px 15px;
  color: #333;
  transition: background-color 0.3s ease;
}

.logout-btn:hover {
  background-color: #f5f5f5;
  color: #6e5ca4;
}

/* 主要内容区域 */
.content {
  flex: 1;
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.profile-container {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.profile-header {
  padding: 30px;
  background: linear-gradient(135deg, #6e5ca4 0%, #9c88d9 100%);
  color: white;
}

.profile-header h1 {
  font-size: 24px;
  margin-bottom: 10px;
  font-weight: 600;
}

.profile-header p {
  font-size: 16px;
  opacity: 0.9;
}

/* 标签页 */
.profile-tabs {
  display: flex;
  border-bottom: 1px solid #eee;
}

.tab {
  padding: 15px 30px;
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #666;
  transition: all 0.3s ease;
  border-bottom: 2px solid transparent;
}

.tab:hover {
  color: #6e5ca4;
  background-color: #f9f9f9;
}

.tab.active {
  color: #6e5ca4;
  border-bottom-color: #6e5ca4;
  font-weight: 500;
}

.tab-icon {
  width: 18px;
  height: 18px;
  margin-right: 8px;
  background-size: contain;
  background-repeat: no-repeat;
}

.password-icon {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%236e5ca4'%3E%3Cpath d='M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z'/%3E%3C/svg%3E");
}

.tab-content {
  padding: 30px;
}

/* 个人资料卡片 */
.profile-card, .password-card {
  background-color: #fff;
  border-radius: 8px;
}

.profile-info {
  display: flex;
  flex-direction: column;
}

.avatar-container {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background-color: #6e5ca4;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  font-weight: 600;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-list {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 30px;
}

.info-item {
  width: 50%;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.info-item.full-width {
  width: 100%;
}

.info-label {
  display: block;
  font-size: 14px;
  color: #888;
  margin-bottom: 5px;
}

.info-value {
  font-size: 16px;
  color: #333;
}

.profile-actions {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.edit-btn {
  padding: 10px 30px;
  background-color: #6e5ca4;
  color: white;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  background-color: #9c88d9;
}

/* 编辑模式 */
.profile-edit {
  padding: 20px 0;
}

.avatar-edit {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
}

.avatar-preview {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background-color: #6e5ca4;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  font-weight: 600;
  overflow: hidden;
  margin-bottom: 15px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-input {
  display: flex;
  width: 100%;
  max-width: 400px;
}

.avatar-input input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  font-size: 14px;
}

.preview-btn {
  padding: 10px 15px;
  background-color: #6e5ca4;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.preview-btn:hover {
  background-color: #9c88d9;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.form-group input, .form-group textarea {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  transition: border-color 0.3s ease;
}

.form-group input:focus, .form-group textarea:focus {
  border-color: #6e5ca4;
  outline: none;
}

.form-group input:disabled {
  background-color: #f9f9f9;
  cursor: not-allowed;
}

.form-hint {
  display: block;
  font-size: 12px;
  color: #888;
  margin-top: 5px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.cancel-btn {
  padding: 10px 25px;
  background-color: #f5f5f5;
  color: #666;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background-color: #e5e5e5;
}

.save-btn {
  padding: 10px 25px;
  background-color: #6e5ca4;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
}

.save-btn:hover {
  background-color: #9c88d9;
}

/* 密码修改卡片 */
.password-card {
  padding: 20px 0;
}

.password-card h2 {
  font-size: 20px;
  color: #333;
  margin-bottom: 10px;
}

.password-tip {
  font-size: 14px;
  color: #888;
  margin-bottom: 30px;
}

/* 页脚 */
.footer {
  background-color: #fff;
  padding: 30px;
  margin-top: 50px;
  border-top: 1px solid #eee;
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
  margin-bottom: 20px;
}

.footer-logo-img {
  height: 30px;
  margin-right: 10px;
}

.footer-logo span {
  font-size: 18px;
  font-weight: 600;
  color: #6e5ca4;
}

.footer-links {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.footer-link {
  color: #666;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-link:hover {
  color: #6e5ca4;
}

.footer-copyright {
  font-size: 14px;
  color: #888;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 15px;
  }
  
  .content {
    padding: 15px;
  }
  
  .profile-header {
    padding: 20px;
  }
  
  .tab {
    padding: 12px 15px;
    font-size: 14px;
  }
  
  .tab-content {
    padding: 20px;
  }
  
  .info-item {
    width: 100%;
  }
  
  .form-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .cancel-btn, .save-btn {
    width: 100%;
  }
}
</style>