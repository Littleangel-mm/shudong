<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import logoSvg from '@/assets/logo.svg'
import { getStudentConsultations, createConsultation, getAllTeachers } from '../api/consultation'
import { createAppointment, getStudentAppointments, cancelAppointment as cancelAppointmentApi } from '../api/appointment'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '../utils/dateUtils'

const router = useRouter()
const user = ref(null)
const loading = ref(true)
const activeTab = ref('services')

// 数据存储
const counselingServices = ref([])
const consultations = ref([])
const teachers = ref([])
const appointments = ref([])

// 表单数据
const counselingForm = ref({
  name: '',
  studentId: '',
  contact: '',
  serviceType: '',
  preferredTime: '',
  description: ''
})

// 初始化
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    await Promise.all([
      fetchCounselingServices(),
      fetchConsultations(),
      fetchTeachers(),
      fetchAppointments()
    ])
  } else {
    router.push('/login')
  }
})

// 获取心理咨询服务列表
const fetchCounselingServices = async () => {
  try {
    loading.value = true
    const response = await axios.get('/psych-info')
    counselingServices.value = response.data.content || []
    loading.value = false
  } catch (error) {
    console.error('获取心理咨询服务失败', error)
    loading.value = false
  }
}

// 获取用户的咨询列表
const fetchConsultations = async () => {
  if (!user.value?.id) return
  
  try {
    const response = await getStudentConsultations(user.value.id, {
      page: 0,
      size: 10,
      sortBy: 'createTime',
      direction: 'desc'
    })
    consultations.value = response.data.content || []
  } catch (error) {
    console.error('获取咨询列表失败', error)
  }
}

// 获取所有心理咨询师
const fetchTeachers = async () => {
  try {
    const response = await getAllTeachers()
    teachers.value = response.data || []
  } catch (error) {
    console.error('获取心理咨询师列表失败', error)
  }
}

// 获取用户的预约列表
const fetchAppointments = async () => {
  if (!user.value?.id) return
  
  try {
    const response = await getStudentAppointments(user.value.id, {
      page: 0,
      size: 10,
      sortBy: 'appointmentTime',
      direction: 'desc'
    })
    appointments.value = response.data.content || []
  } catch (error) {
    console.error('获取预约列表失败', error)
  }
}

// 提交预约申请
const submitForm = async () => {
  if (!user.value?.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  // 验证表单
  if (!counselingForm.value.name || !counselingForm.value.serviceType || 
      !counselingForm.value.description || !counselingForm.value.preferredTime) {
    ElMessage.warning('请填写必要的信息')
    return
  }
  
  // 找到对应的心理咨询师
  const selectedTeacher = teachers.value.find(t => t.title === counselingForm.value.serviceType)
  if (!selectedTeacher) {
    ElMessage.warning('未找到对应的心理咨询师')
    return
  }
  
  try {
    // 创建预约
    const appointmentTime = new Date(counselingForm.value.preferredTime)
    if (isNaN(appointmentTime.getTime())) {
      ElMessage.warning('请输入有效的预约时间')
      return
    }
    
    await createAppointment({
      appointmentTime: appointmentTime.toISOString(),
      duration: 60, // 默认60分钟
      description: counselingForm.value.description
    }, user.value.id, selectedTeacher.userId)
    
    ElMessage.success('预约申请已提交，我们会尽快与您联系！')
    resetForm()
    fetchAppointments()
  } catch (error) {
    console.error('提交预约申请失败', error)
    ElMessage.error('提交失败，请稍后再试')
  }
}

// 重置表单
const resetForm = () => {
  counselingForm.value = {
    name: '',
    studentId: '',
    contact: '',
    serviceType: '',
    preferredTime: '',
    description: ''
  }
}

// 取消预约
const cancelAppointment = async (id) => {
  if (!confirm('确定要取消预约吗？')) return
  
  const reason = prompt('请输入取消原因')
  if (!reason) return
  
  try {
    await cancelAppointmentApi(id, reason)
    ElMessage.success('预约已取消')
    fetchAppointments()
  } catch (error) {
    console.error('取消预约失败', error)
    ElMessage.error('取消失败，请稍后再试')
  }
}

// 返回首页
const goBack = () => {
  router.push('/')
}

// 格式化状态显示
const formatStatus = (status) => {
  const statusMap = {
    'PENDING': '待确认',
    'CONFIRMED': '已确认',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'ONGOING': '进行中',
    'CLOSED': '已关闭'
  }
  return statusMap[status] || status
}
</script>

<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="logo">天空树洞</div>
      <div class="user-info" v-if="user">
        <span>{{ user.username }}</span>
        <button class="logout-btn" @click="goBack">返回首页</button>
      </div>
    </header>
    
    <!-- 主导航菜单 -->
    <nav class="main-nav">
      <div 
        class="nav-item" 
        :class="{ active: activeTab === 'services' }" 
        @click="activeTab = 'services'"
      >咨询服务</div>
      <div 
        class="nav-item" 
        :class="{ active: activeTab === 'apply' }" 
        @click="activeTab = 'apply'"
      >预约申请</div>
      <div 
        class="nav-item" 
        :class="{ active: activeTab === 'my-appointments' }" 
        @click="activeTab = 'my-appointments'"
      >我的预约</div>
      <div 
        class="nav-item" 
        :class="{ active: activeTab === 'my-consultations' }" 
        @click="activeTab = 'my-consultations'"
      >我的咨询</div>
    </nav>
    
    <!-- 内容区域 -->
    <div class="content">
      <h2 class="section-title">心理咨询服务</h2>
      
      <!-- 咨询服务列表 -->
      <section class="section" v-if="activeTab === 'services'">
        <div v-if="loading" class="loading-tip">加载中...</div>
        
        <div v-else-if="counselingServices.length > 0" class="card-grid">
          <div 
            v-for="service in counselingServices" 
            :key="service.id" 
            class="card service-card"
          >
            <div class="card-image">
              <img :src="service.coverImage || logoSvg" :alt="service.title" />
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ service.title }}</h3>
              <p class="service-description">{{ service.content }}</p>
              <div class="service-details">
                <div class="detail-item">
                  <span class="detail-label">咨询师：</span>
                  <span class="detail-value">{{ service.name }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">职称：</span>
                  <span class="detail-value">{{ service.title }}</span>
                </div>
              </div>
              <button class="primary-btn" @click="activeTab = 'apply'; counselingForm.serviceType = service.title">立即预约</button>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-tip">暂无咨询服务信息</div>
      </section>
      
      <!-- 预约申请表单 -->
      <section class="section" v-if="activeTab === 'apply'">
        <div class="form-container">
          <h3 class="form-title">咨询预约申请</h3>
          <form @submit.prevent="submitForm" class="counseling-form">
            <div class="form-group">
              <label for="name">姓名</label>
              <input 
                type="text" 
                id="name" 
                v-model="counselingForm.name" 
                required 
                placeholder="请输入您的姓名"
              />
            </div>
            
            <div class="form-group">
              <label for="studentId">学号</label>
              <input 
                type="text" 
                id="studentId" 
                v-model="counselingForm.studentId" 
                required 
                placeholder="请输入您的学号"
              />
            </div>
            
            <div class="form-group">
              <label for="contact">联系方式</label>
              <input 
                type="text" 
                id="contact" 
                v-model="counselingForm.contact" 
                required 
                placeholder="请输入您的联系电话或邮箱"
              />
            </div>
            
            <div class="form-group">
              <label for="serviceType">咨询类型</label>
              <select 
                id="serviceType" 
                v-model="counselingForm.serviceType" 
                required
              >
                <option value="">请选择咨询类型</option>
                <option v-for="service in counselingServices" :key="service.id" :value="service.title">
                  {{ service.title }}
                </option>
              </select>
            </div>
            
            <div class="form-group">
              <label for="preferredTime">期望时间</label>
              <input 
                type="datetime-local" 
                id="preferredTime" 
                v-model="counselingForm.preferredTime" 
                required
                placeholder="请选择您期望的咨询时间"
              />
            </div>
            
            <div class="form-group">
              <label for="description">问题描述</label>
              <textarea 
                id="description" 
                v-model="counselingForm.description" 
                rows="4" 
                required
                placeholder="请简要描述您的问题或困扰"
              ></textarea>
            </div>
            
            <div class="form-actions">
              <button type="submit" class="primary-btn">提交申请</button>
              <button type="button" class="secondary-btn" @click="activeTab = 'services'">取消</button>
            </div>
          </form>
        </div>
      </section>
      
      <!-- 我的预约列表 -->
      <section class="section" v-if="activeTab === 'my-appointments'">
        <div v-if="appointments.length === 0" class="empty-tip">暂无预约记录</div>
        
        <div v-else class="appointment-list">
          <div v-for="appointment in appointments" :key="appointment.id" class="list-item appointment-item">
            <div class="list-header">
              <h3 class="list-title">预约咨询</h3>
              <span class="list-status" :class="appointment.status.toLowerCase()">
                {{ formatStatus(appointment.status) }}
              </span>
            </div>
            <div class="list-info">
              <p><strong>咨询师：</strong>{{ appointment.teacher?.username }}</p>
              <p><strong>预约时间：</strong>{{ formatDateTime(appointment.appointmentTime) }}</p>
              <p><strong>时长：</strong>{{ appointment.duration }}分钟</p>
              <p v-if="appointment.description"><strong>描述：</strong>{{ appointment.description }}</p>
              <p v-if="appointment.cancelReason"><strong>取消原因：</strong>{{ appointment.cancelReason }}</p>
            </div>
            <div class="list-actions">
              <button 
                v-if="appointment.status === 'PENDING'" 
                class="danger-btn" 
                @click="cancelAppointment(appointment.id)"
              >
                取消预约
              </button>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 我的咨询列表 -->
      <section class="section" v-if="activeTab === 'my-consultations'">
        <div v-if="consultations.length === 0" class="empty-tip">暂无咨询记录</div>
        
        <div v-else class="consultation-list">
          <div v-for="consultation in consultations" :key="consultation.id" class="list-item consultation-item">
            <div class="list-header">
              <h3 class="list-title">{{ consultation.title }}</h3>
              <span class="list-status" :class="consultation.status.toLowerCase()">
                {{ formatStatus(consultation.status) }}
              </span>
            </div>
            <div class="list-info">
              <p><strong>咨询师：</strong>{{ consultation.teacherName }}</p>
              <p><strong>创建时间：</strong>{{ formatDateTime(consultation.createTime) }}</p>
              <p v-if="consultation.description"><strong>描述：</strong>{{ consultation.description }}</p>
            </div>
            <div class="list-actions">
              <button class="primary-btn" @click="router.push(`/consultation/${consultation.id}`)">
                查看详情
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
/* 基础样式 */
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 头部样式 */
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

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logout-btn {
  padding: 5px 10px;
  border: none;
  background-color: #f5f5f5;
  color: #333;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-btn:hover {
  background-color: #e0e0e0;
}

/* 导航样式 */
.main-nav {
  display: flex;
  justify-content: center;
  padding: 10px 0;
  background-color: #e8e6f3;
  margin: 0 30px 20px;
  border-radius: 4px;
}

.nav-item {
  padding: 8px 20px;
  margin: 0 5px;
  color: #333;
  text-decoration: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.nav-item:hover, .nav-item.active {
  background-color: #9c88d9;
  color: #fff;
}

/* 内容区域样式 */
.content {
  padding: 0 30px 30px;
}

.section-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
  text-align: center;
  position: relative;
  padding-bottom: 10px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 3px;
  background-color: #9c88d9;
}

.section {
  margin-bottom: 30px;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

/* 卡片网格样式 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 15px;
}

/* 卡片样式 */
.card {
  border-radius: 8px;
  background-color: #f9f9f9;
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  border: 1px solid #eee;
}

.card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.card-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-content {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 18px;
  margin-bottom: 10px;
  color: #333;
}

.service-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.service-details {
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  margin-bottom: 5px;
  font-size: 14px;
}

.detail-label {
  color: #999;
  width: 70px;
}

.detail-value {
  color: #333;
  flex: 1;
}

/* 按钮样式 */
.primary-btn {
  padding: 10px;
  background: linear-gradient(to right, #9c88d9, #6e5ca4);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: opacity 0.3s;
  text-align: center;
  font-size: 14px;
}

.primary-btn:hover {
  opacity: 0.9;
}

.secondary-btn {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.secondary-btn:hover {
  background-color: #f5f5f5;
}

.danger-btn {
  padding: 8px 12px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: opacity 0.3s;
  font-size: 14px;
}

.danger-btn:hover {
  opacity: 0.9;
}

/* 表单样式 */
.form-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.form-title {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
  font-size: 18px;
  position: relative;
  padding-bottom: 10px;
}

.form-title::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 3px;
  background-color: #9c88d9;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  color: #666;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #9c88d9;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  gap: 10px;
}

.form-actions button {
  flex: 1;
}

/* 列表样式 */
.appointment-list,
.consultation-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.list-item {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  transition: box-shadow 0.3s;
  background-color: #fff;
}

.list-item:hover {
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.list-title {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.list-status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.pending {
  background-color: #ffefd5;
  color: #ff8c00;
}

.confirmed {
  background-color: #e6f7ff;
  color: #1890ff;
}

.completed {
  background-color: #f6ffed;
  color: #52c41a;
}

.cancelled {
  background-color: #fff1f0;
  color: #f5222d;
}

.ongoing {
  background-color: #e6f7ff;
  color: #1890ff;
}

.closed {
  background-color: #f5f5f5;
  color: #999;
}

.list-info {
  margin-bottom: 15px;
  font-size: 14px;
  line-height: 1.6;
}

.list-actions {
  display: flex;
  justify-content: flex-end;
}

/* 提示样式 */
.loading-tip, .empty-tip {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 16px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .card-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
  
  .form-container {
    padding: 15px;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .content {
    padding: 0 15px 15px;
  }
  
  .main-nav {
    margin: 0 15px 15px;
    flex-wrap: wrap;
  }
  
  .nav-item {
    margin-bottom: 5px;
  }
  
  .header {
    padding: 15px;
  }
}
</style>