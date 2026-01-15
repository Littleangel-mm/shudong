<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()

const loginForm = reactive({
  username: '',
  password: ''
})

const loading = ref(false)

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    const response = await axios.post('/users/login', null, {
      params: {
        username: loginForm.username,
        password: loginForm.password
      }
    })
    
    if (response.data && response.data.user) {
      // 保存用户信息到本地存储
      localStorage.setItem('user', JSON.stringify(response.data.user))
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (error: any) {
    if (error.response) {
      ElMessage.error(error.response.data || '登录失败')
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>天空树洞</h1>
        <p>欢迎回来，请登录您的账号</p>
      </div>
      
      <div class="form-item">
        <label>账号</label>
        <input type="text" v-model="loginForm.username" placeholder="请输入账号" />
      </div>
      
      <div class="form-item">
        <label>密码</label>
        <input type="password" v-model="loginForm.password" placeholder="请输入密码" />
      </div>
      
      <div class="form-actions">
        <button class="login-btn" @click="handleLogin" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
        <button class="register-btn" @click="goToRegister">注册</button>
      </div>
      
      <div class="form-footer">
        <a href="javascript:void(0)" @click="goToRegister">还没有账号？立即注册</a>
      </div>
    </div>
    
    <div class="animated-bg">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>
  </div>
</template>

<style scoped>
/* 全局渐变背景 */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100%;
  overflow: hidden;
  position: relative;
  background: linear-gradient(135deg, #6e5ca4 0%, #9c88d9 50%, #ffc0cb 100%);
}

/* 动画背景元素 */
.animated-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  animation: float 15s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -50px;
  animation-delay: 0s;
}

.circle-2 {
  width: 500px;
  height: 500px;
  bottom: -200px;
  left: -100px;
  animation-delay: 5s;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 30%;
  right: 20%;
  animation-delay: 2s;
}

@keyframes float {
  0% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
  100% { transform: translateY(0) rotate(0deg); }
}

/* 登录卡片 */
.login-card {
  width: 400px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
  z-index: 1;
  animation: fadeIn 0.8s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.login-header {
  margin-bottom: 40px;
  text-align: center;
}

.login-header h1 {
  font-size: 28px;
  margin-bottom: 10px;
  color: #6e5ca4;
  font-weight: 700;
}

.login-header p {
  font-size: 16px;
  color: #666;
}

.form-item {
  margin-bottom: 25px;
  position: relative;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #555;
  font-weight: 500;
}

.form-item input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  font-size: 14px;
  transition: all 0.3s;
  background: rgba(255, 255, 255, 0.8);
}

.form-item input:focus {
  outline: none;
  border-color: #9c88d9;
  box-shadow: 0 0 0 3px rgba(156, 136, 217, 0.2);
  background: white;
}

.form-actions {
  display: flex;
  gap: 15px;
  margin-top: 35px;
}

.login-btn {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(to right, #6e5ca4, #9c88d9);
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(110, 92, 164, 0.3);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(110, 92, 164, 0.4);
}

.login-btn:active {
  transform: translateY(1px);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.register-btn {
  flex: 1;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  background: white;
  color: #6e5ca4;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.register-btn:hover {
  background-color: #f5f5f5;
  border-color: #9c88d9;
}

.form-footer {
  margin-top: 25px;
  text-align: center;
}

.form-footer a {
  color: #6e5ca4;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.form-footer a:hover {
  color: #9c88d9;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
  
  .form-actions {
    flex-direction: column;
  }
}
</style>