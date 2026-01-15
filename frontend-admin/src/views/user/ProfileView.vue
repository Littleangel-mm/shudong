<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserDetail, updateUser } from '@/api/user'

const router = useRouter()
const user = ref(null)
const loading = ref(true)
const activeTab = ref('profile')
const isEditing = ref(false)
const avatarPreview = ref('')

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
    const response = await getUserDetail(user.value.id)
    if (response) {
      // 更新本地用户信息
      user.value = response
      localStorage.setItem('user', JSON.stringify(response))
      
      // 填充表单数据
      userForm.username = response.username || ''
      userForm.realName = response.realName || ''
      userForm.phone = response.phone || ''
      userForm.email = response.email || ''
      userForm.avatar = response.avatar || ''
      userForm.introduction = response.introduction || ''
      
      // 设置头像预览
      avatarPreview.value = response.avatar || ''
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
    
    const response = await updateUser(user.value.id, updateData)
    if (response) {
      // 更新本地用户信息
      user.value = response
      localStorage.setItem('user', JSON.stringify(response))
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
    await updateUser(user.value.id, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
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

// 返回首页
const goBack = () => {
  router.push('/')
}

// 预览头像
const handleAvatarPreview = () => {
  avatarPreview.value = userForm.avatar
}
</script>

<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <h3>个人信息</h3>
          <el-button @click="goBack" plain>返回</el-button>
        </div>
      </template>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>
      
      <div v-else>
        <el-tabs v-model="activeTab">
          <el-tab-pane label="个人资料" name="profile">
            <!-- 查看模式 -->
            <div v-if="!isEditing" class="profile-view">
              <div class="avatar-container">
                <el-avatar :size="100" :src="user?.avatar || ''">
                  {{ user?.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
              </div>
              
              <el-descriptions :column="1" border>
                <el-descriptions-item label="用户名">{{ user?.username }}</el-descriptions-item>
                <el-descriptions-item label="真实姓名">{{ user?.realName || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="电话">{{ user?.phone || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="邮箱">{{ user?.email || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="角色">{{ user?.role }}</el-descriptions-item>
                <el-descriptions-item label="个人简介">{{ user?.introduction || '未设置' }}</el-descriptions-item>
              </el-descriptions>
              
              <div class="action-buttons">
                <el-button type="primary" @click="startEditing">编辑资料</el-button>
              </div>
            </div>
            
            <!-- 编辑模式 -->
            <div v-else class="profile-edit">
              <div class="avatar-edit">
                <div class="avatar-preview">
                  <el-avatar :size="100" :src="avatarPreview || ''">
                    {{ user?.username?.charAt(0)?.toUpperCase() }}
                  </el-avatar>
                </div>
                <div class="avatar-input">
                  <el-input 
                    v-model="userForm.avatar" 
                    placeholder="请输入头像URL" 
                    @blur="handleAvatarPreview"
                  >
                    <template #append>
                      <el-button @click="handleAvatarPreview">预览</el-button>
                    </template>
                  </el-input>
                </div>
              </div>
              
              <el-form :model="userForm" label-width="100px" class="profile-form">
                <el-form-item label="用户名">
                  <el-input v-model="userForm.username" disabled />
                  <div class="form-hint">用户名不可修改</div>
                </el-form-item>
                
                <el-form-item label="真实姓名">
                  <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                
                <el-form-item label="电话">
                  <el-input v-model="userForm.phone" placeholder="请输入电话号码" />
                </el-form-item>
                
                <el-form-item label="邮箱">
                  <el-input v-model="userForm.email" placeholder="请输入邮箱地址" />
                </el-form-item>
                
                <el-form-item label="个人简介">
                  <el-input 
                    v-model="userForm.introduction" 
                    type="textarea" 
                    :rows="4" 
                    placeholder="请输入个人简介"
                  />
                </el-form-item>
                
                <el-form-item>
                  <el-button type="primary" @click="saveProfile">保存</el-button>
                  <el-button @click="cancelEditing">取消</el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-form :model="passwordForm" label-width="100px">
              <el-form-item label="原密码">
                <el-input 
                  v-model="passwordForm.oldPassword" 
                  type="password" 
                  placeholder="请输入原密码" 
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="新密码">
                <el-input 
                  v-model="passwordForm.newPassword" 
                  type="password" 
                  placeholder="请输入新密码" 
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="确认密码">
                <el-input 
                  v-model="passwordForm.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入新密码" 
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.loading-container {
  padding: 20px;
}

.profile-view {
  padding: 20px 0;
}

.avatar-container {
  text-align: center;
  margin-bottom: 20px;
}

.action-buttons {
  margin-top: 20px;
  text-align: center;
}

.profile-edit {
  padding: 20px 0;
}

.avatar-edit {
  margin-bottom: 20px;
}

.avatar-preview {
  text-align: center;
  margin-bottom: 15px;
}

.avatar-input {
  max-width: 500px;
  margin: 0 auto;
}

.profile-form {
  max-width: 500px;
  margin: 0 auto;
}

.form-hint {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}
</style>