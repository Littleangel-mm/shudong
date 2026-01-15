<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: ''
})

const loading = ref(false)

const handleRegister = async () => {
  // 表单验证
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('用户名和密码不能为空')
    return
  }
  
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  loading.value = true
  try {
    const response = await axios.post('/users/register', {
      username: registerForm.username,
      password: registerForm.password,
      email: registerForm.email,
      phone: registerForm.phone,
      role: 'student' // 默认角色为学生
    })
    
    if (response.data) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    }
  } catch (error: any) {
    if (error.response) {
      ElMessage.error(error.response.data || '注册失败')
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<template>
  <div class="register-container">
    <div class="register-bg"></div>
    <div class="register-form">
      <div class="register-header">
        <h1>USER / REGISTER</h1>
        <p>金审学院心理树洞管理系统注册</p>
      </div>
      
      <div class="form-item">
        <label>用户名：</label>
        <input type="text" v-model="registerForm.username" placeholder="请输入用户名" />
      </div>
      
      <div class="form-item">
        <label>密码：</label>
        <input type="password" v-model="registerForm.password" placeholder="请输入密码" />
      </div>
      
      <div class="form-item">
        <label>确认密码：</label>
        <input type="password" v-model="registerForm.confirmPassword" placeholder="请再次输入密码" />
      </div>
      
      <div class="form-item">
        <label>邮箱：</label>
        <input type="email" v-model="registerForm.email" placeholder="请输入邮箱" />
      </div>
      
      <div class="form-item">
        <label>手机号：</label>
        <input type="tel" v-model="registerForm.phone" placeholder="请输入手机号" />
      </div>
      
      <div class="form-actions">
        <button class="register-btn" @click="handleRegister" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
        <button class="login-btn" @click="goToLogin">返回登录</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

.register-bg {
  flex: 1;
  background: linear-gradient(135deg, #6e5ca4 0%, #9c88d9 50%, #ffc0cb 100%);
  position: relative;
  overflow: hidden;
}

.register-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  /* 删除SVG背景，使用纯CSS渐变 */
  background: linear-gradient(135deg, rgba(110, 92, 164, 0.8) 0%, rgba(156, 136, 217, 0.8) 50%, rgba(255, 192, 203, 0.8) 100%);
}

.register-form {
  width: 400px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.register-header {
  margin-bottom: 40px;
  text-align: center;
}

.register-header h1 {
  font-size: 24px;
  margin-bottom: 10px;
  color: #333;
}

.register-header p {
  font-size: 16px;
  color: #666;
}

.form-item {
  margin-bottom: 20px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.form-item input {
  width: 100%;
  padding: 10px;
  border: none;
  border-bottom: 1px solid #ddd;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-item input:focus {
  outline: none;
  border-color: #9c88d9;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.register-btn {
  flex: 1;
  padding: 10px;
  border: none;
  border-radius: 20px;
  background: linear-gradient(to right, #9c88d9, #ffc0cb);
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.register-btn:hover {
  opacity: 0.9;
}

.register-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.login-btn {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 20px;
  background: white;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.login-btn:hover {
  background-color: #f5f5f5;
}
</style>