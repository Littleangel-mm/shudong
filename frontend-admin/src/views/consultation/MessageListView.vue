<template>
  <div class="message-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>消息管理</span>
          <div>
            <el-button type="primary" @click="handleAdd">添加消息</el-button>
            <el-button v-if="consultationId" @click="backToConsultationList">返回咨询列表</el-button>
            <el-button type="success" @click="handleBatchMarkAsRead">批量标记已读</el-button>
          </div>
        </div>
      </template>
      
      <div class="consultation-info" v-if="consultationId && consultationInfo">
        <h3>咨询信息</h3>
        <p><strong>标题：</strong>{{ consultationInfo.title }}</p>
        <p><strong>咨询者：</strong>{{ consultationInfo.username }}</p>
        <p><strong>咨询师：</strong>{{ consultationInfo.counselorName }}</p>
        <p><strong>状态：</strong>
          <el-tag :type="getStatusType(consultationInfo.status)">
            {{ getStatusText(consultationInfo.status) }}
          </el-tag>
        </p>
        <p><strong>创建时间：</strong>{{ formatDateTime(consultationInfo.createTime) }}</p>
        <p><strong>描述：</strong>{{ consultationInfo.description }}</p>
        <el-divider></el-divider>
      </div>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="内容">
            <el-input v-model="searchForm.content" placeholder="请输入消息内容" clearable></el-input>
          </el-form-item>
          <el-form-item label="发送者">
            <el-input v-model="searchForm.sender" placeholder="请输入发送者" clearable></el-input>
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.type" placeholder="请选择消息类型" clearable>
              <el-option label="文本" value="TEXT"></el-option>
              <el-option label="图片" value="IMAGE"></el-option>
              <el-option label="文件" value="FILE"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="consultationTitle" label="所属咨询" width="150" show-overflow-tooltip v-if="!consultationId"></el-table-column>
        <el-table-column prop="sender" label="发送者" width="120"></el-table-column>
        <el-table-column prop="receiver" label="接收者" width="120"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="getMessageTypeTag(scope.row.type)">
              {{ getMessageTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" show-overflow-tooltip>
          <template #default="scope">
            <div v-if="scope.row.type === 'TEXT'">
              {{ scope.row.content }}
            </div>
            <div v-else-if="scope.row.type === 'IMAGE'">
              <el-button size="small" type="primary" @click="previewImage(scope.row.content)">查看图片</el-button>
            </div>
            <div v-else-if="scope.row.type === 'FILE'">
              <el-button size="small" type="primary" @click="downloadFile(scope.row.content)">下载文件</el-button>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="isRead" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isRead ? 'info' : 'danger'">
              {{ scope.row.isRead ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发送时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button 
              v-if="!scope.row.isRead" 
              size="small" 
              type="success" 
              @click="handleMarkAsRead(scope.row)"
            >标记已读</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        >
        </el-pagination>
      </div>
    </el-card>
    
    <!-- 消息表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加消息' : '编辑消息'"
      width="600px"
    >
      <el-form :model="messageForm" :rules="rules" ref="messageFormRef" label-width="100px">
        <el-form-item label="所属咨询" prop="consultationId" v-if="!consultationId">
          <el-select v-model="messageForm.consultationId" placeholder="请选择咨询">
            <el-option 
              v-for="item in consultationOptions" 
              :key="item.id" 
              :label="item.title" 
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="接收者" prop="receiver">
          <el-input v-model="messageForm.receiver" placeholder="请输入接收者名称"></el-input>
        </el-form-item>
        <el-form-item label="消息类型" prop="type">
          <el-radio-group v-model="messageForm.type">
            <el-radio value="TEXT">文本</el-radio>
            <el-radio value="IMAGE">图片</el-radio>
            <el-radio value="FILE">文件</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="内容" prop="content" v-if="messageForm.type === 'TEXT'">
          <el-input v-model="messageForm.content" type="textarea" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="图片" prop="imageUrl" v-if="messageForm.type === 'IMAGE'">
          <el-upload
            class="upload-demo"
            action="/api/upload"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            :limit="1"
            list-type="picture"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                只能上传jpg/png文件，且不超过2MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="文件" prop="fileUrl" v-if="messageForm.type === 'FILE'">
          <el-upload
            class="upload-demo"
            action="/api/upload"
            :on-remove="handleRemove"
            :on-success="handleFileSuccess"
            :before-upload="beforeFileUpload"
            :limit="1"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                文件大小不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="已读状态" prop="isRead">
          <el-switch v-model="messageForm.isRead" active-text="已读" inactive-text="未读"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="图片预览">
      <img :src="previewUrl" alt="Preview Image" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { getConsultationDetail, getConsultations, getConsultationMessages } from '@/api/consultation'
import request from '@/api'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

// 获取路由参数中的咨询ID
const consultationId = computed(() => route.query.consultationId as string)

// 咨询信息
const consultationInfo = ref(null)

// 搜索表单
const searchForm = reactive({
  content: '',
  sender: '',
  type: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 咨询选项
const consultationOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const messageForm = reactive({
  id: '',
  consultationId: '',
  sender: '',
  receiver: '', // 直接使用receiver字段存储接收者名称
  type: 'TEXT',
  content: '',
  imageUrl: '',
  fileUrl: '',
  isRead: false
})
const messageFormRef = ref()

// 图片预览
const previewVisible = ref(false)
const previewUrl = ref('')

// 表单验证规则
const rules = {
  consultationId: [
    { required: true, message: '请选择所属咨询', trigger: 'change' }
  ],
  receiver: [
    { required: true, message: '请输入接收者', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择消息类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入消息内容', trigger: 'blur' }
  ]
}

// 格式化日期时间
// 导入日期格式化函数
import { formatDateTime } from '@/utils/dateUtils'

// 删除原来的 formatDateTime 函数定义
// const formatDateTime = (dateTime: string | null) => {
//   if (!dateTime) return ''
//   return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
// }

// 生命周期钩子
// 添加用户选项
const userOptions = ref([])

// 获取用户选项
const fetchUserOptions = () => {
  request({
    url: '/api/admin/users',
    method: 'get',
    params: {
      page: 0,
      size: 100
    }
  })
    .then(response => {
      if (response.content) {
        userOptions.value = response.content.map((item: any) => ({
          id: item.id,
          username: item.username
        }))
      }
    })
    .catch(error => {
      console.error('获取用户选项失败:', error)
      ElMessage.error('获取用户选项失败')
    })
}

// 在onMounted中调用
onMounted(() => {
  if (consultationId.value) {
    fetchConsultationInfo()
  } else {
    fetchConsultationOptions()
  }
  fetchUserOptions()
  fetchMessageList()
})

// 获取咨询信息
const fetchConsultationInfo = () => {
  if (!consultationId.value) return
  
  getConsultationDetail(parseInt(consultationId.value))
    .then(response => {
      consultationInfo.value = response
    })
    .catch(error => {
      console.error('获取咨询信息失败:', error)
      ElMessage.error('获取咨询信息失败')
    })
}

// 获取咨询选项
const fetchConsultationOptions = () => {
  getConsultations({
    page: 0,
    size: 100,
    sortBy: 'createTime',
    direction: 'desc'
  })
    .then(response => {
      if (response.content) {
        consultationOptions.value = response.content.map((item: any) => ({
          id: item.id,
          title: item.title
        }))
      }
    })
    .catch(error => {
      console.error('获取咨询选项失败:', error)
      ElMessage.error('获取咨询选项失败')
    })
}

// 获取消息列表
const fetchMessageList = () => {
  loading.value = true
  
  if (consultationId.value) {
    console.log('正在获取咨询ID为', consultationId.value, '的消息')
    // 获取特定咨询的消息
    getConsultationMessages(parseInt(consultationId.value))
      .then(response => {
        console.log('获取到的原始消息数据:', response)
        
        // 检查响应是否为数组
        if (!Array.isArray(response)) {
          console.error('API返回的不是数组格式:', response)
          ElMessage.error('获取消息列表失败: 数据格式不正确')
          loading.value = false
          return
        }
        
        if (response.length === 0) {
          console.log('没有找到消息数据')
          tableData.value = []
          total.value = 0
          loading.value = false
          return
        }
        
        try {
          // 在处理消息数据时使用实际的发送者名字和接收者名字字段
          const messages = response.map((msg: any) => {
            console.log('处理消息:', msg)
            // 确保有合理的默认值
            const senderName = msg.senderName || (msg.sender ? msg.sender.username : '未知发送者')
            const receiverName = msg.receiverName || (msg.receiver ? msg.receiver.username : '未知接收者')
            
            return {
              id: msg.id,
              consultationId: msg.consultation?.id,
              consultationTitle: consultationInfo.value?.title || '',
              sender: senderName,
              receiver: receiverName,
              type: msg.attachment ? 
                    (msg.attachment.toLowerCase().endsWith('.jpg') || 
                     msg.attachment.toLowerCase().endsWith('.png') || 
                     msg.attachment.toLowerCase().endsWith('.jpeg') ? 'IMAGE' : 'FILE') : 'TEXT',
              content: msg.attachment || msg.content || '',
              isRead: msg.isRead,
              createTime: msg.createTime
            }
          })
          
          console.log('处理后的消息数据:', messages)
          
          // 应用搜索过滤
          tableData.value = filterMessages(messages)
          total.value = tableData.value.length
        } catch (error) {
          console.error('处理消息数据时出错:', error)
          ElMessage.error('处理消息数据失败')
        }
        
        loading.value = false
      })
      .catch(error => {
        console.error('获取消息列表失败:', error)
        ElMessage.error('获取消息列表失败: ' + (error.message || '未知错误'))
        loading.value = false
      })
  } else {
    // 获取所有咨询的消息（管理员视图）
    console.log('正在获取所有咨询的消息')
    getConsultations({
      page: 0,
      size: 100,
      sortBy: 'createTime',
      direction: 'desc'
    })
      .then(async (response) => {
        console.log('获取到的咨询列表:', response)
        
        if (response.content && Array.isArray(response.content)) {
          const allMessages: any[] = []
          
          // 获取每个咨询的消息
          for (const consultation of response.content) {
            try {
              console.log('正在获取咨询ID为', consultation.id, '的消息')
              const messages = await getConsultationMessages(consultation.id)
              console.log('获取到的原始消息数据:', messages)
              
              if (Array.isArray(messages) && messages.length > 0) {
                const formattedMessages = messages.map((msg: any) => {
                  // 确保有合理的默认值
                  const senderName = msg.senderName || (msg.sender ? msg.sender.username : '未知发送者')
                  const receiverName = msg.receiverName || (msg.receiver ? msg.receiver.username : '未知接收者')
                  
                  return {
                    id: msg.id,
                    consultationId: msg.consultation?.id,
                    consultationTitle: consultation.title || '',
                    sender: senderName,
                    receiver: receiverName,
                    type: msg.attachment ? 
                          (msg.attachment.toLowerCase().endsWith('.jpg') || 
                           msg.attachment.toLowerCase().endsWith('.png') || 
                           msg.attachment.toLowerCase().endsWith('.jpeg') ? 'IMAGE' : 'FILE') : 'TEXT',
                    content: msg.attachment || msg.content || '',
                    isRead: msg.isRead,
                    createTime: msg.createTime
                  }
                })
                allMessages.push(...formattedMessages)
              }
            } catch (error) {
              console.error(`获取咨询 ${consultation.id} 的消息失败:`, error)
            }
          }
          
          console.log('所有处理后的消息数据:', allMessages)
          
          // 应用搜索过滤
          tableData.value = filterMessages(allMessages)
          total.value = tableData.value.length
        } else {
          console.error('获取咨询列表失败: 响应格式不正确', response)
          ElMessage.error('获取咨询列表失败: 响应格式不正确')
        }
        
        loading.value = false
      })
      .catch(error => {
        console.error('获取咨询列表失败:', error)
        ElMessage.error('获取咨询列表失败: ' + (error.message || '未知错误'))
        loading.value = false
      })
  }
}

// 过滤消息（应用搜索条件）
const filterMessages = (messages: any[]) => {
  return messages.filter(msg => {
    const contentMatch = !searchForm.content || 
                        (msg.content && msg.content.toLowerCase().includes(searchForm.content.toLowerCase()))
    const senderMatch = !searchForm.sender || 
                       (msg.sender && msg.sender.toLowerCase().includes(searchForm.sender.toLowerCase()))
    const typeMatch = !searchForm.type || msg.type === searchForm.type
    
    return contentMatch && senderMatch && typeMatch
  })
}

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'IN_PROGRESS':
      return 'primary'
    case 'COMPLETED':
      return 'success'
    case 'CLOSED':
      return 'info'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'IN_PROGRESS':
      return '进行中'
    case 'COMPLETED':
      return '已完成'
    case 'CLOSED':
      return '已关闭'
    default:
      return '未知'
  }
}

// 获取消息类型标签
const getMessageTypeTag = (type: string) => {
  switch (type) {
    case 'TEXT':
      return ''
    case 'IMAGE':
      return 'success'
    case 'FILE':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取消息类型文本
const getMessageTypeText = (type: string) => {
  switch (type) {
    case 'TEXT':
      return '文本'
    case 'IMAGE':
      return '图片'
    case 'FILE':
      return '文件'
    default:
      return '未知'
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchMessageList()
}

// 重置搜索
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchMessageList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchMessageList()
}

// 返回咨询列表
const backToConsultationList = () => {
  router.push({ name: 'ConsultationList' })
}

// 添加消息
const handleAdd = () => {
  dialogType.value = 'add'
  messageForm.id = ''
  messageForm.consultationId = consultationId.value || ''
  messageForm.receiver = ''
  messageForm.type = 'TEXT'
  messageForm.content = ''
  messageForm.imageUrl = ''
  messageForm.fileUrl = ''
  messageForm.isRead = false
  dialogVisible.value = true
}

// 编辑消息
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  messageForm.id = row.id
  messageForm.consultationId = row.consultationId
  messageForm.receiver = row.receiver
  messageForm.type = row.type
  messageForm.content = row.type === 'TEXT' ? row.content : ''
  messageForm.imageUrl = row.type === 'IMAGE' ? row.content : ''
  messageForm.fileUrl = row.type === 'FILE' ? row.content : ''
  messageForm.isRead = row.isRead
  // 不要修改 createTime 字段
  dialogVisible.value = true
}

// 删除消息
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除这条消息吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用删除消息API
    request({
      url: `/consultations/messages/${row.id}`,
      method: 'delete'
    })
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchMessageList()
      })
      .catch(error => {
        console.error('删除消息失败:', error)
        ElMessage.error('删除消息失败')
      })
  }).catch(() => {
    // 取消删除
  })
}

// 标记消息为已读
const handleMarkAsRead = (row: any) => {
  ElMessageBox.confirm(
    `确定要将此消息标记为已读吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(() => {
    // 调用标记消息为已读API
    request({
      url: `/consultations/messages/${row.id}/read`,
      method: 'put'
    })
      .then(() => {
        ElMessage({
          type: 'success',
          message: '标记已读成功',
        })
        // 更新本地消息状态
        row.isRead = true
      })
      .catch(error => {
        console.error('标记已读失败:', error)
        ElMessage.error('标记已读失败: ' + (error.message || '未知错误'))
      })
  }).catch(() => {
    // 取消操作
  })
}

// 批量标记为已读函数
const handleBatchMarkAsRead = () => {
  // 获取表格中所有未读消息的ID
  const unreadMessageIds = tableData.value
    .filter((row: any) => !row.isRead)
    .map((row: any) => row.id)
  
  if (unreadMessageIds.length === 0) {
    ElMessage({
      type: 'info',
      message: '没有未读消息需要标记',
    })
    return
  }
  
  ElMessageBox.confirm(
    `确定要将选中的 ${unreadMessageIds.length} 条消息标记为已读吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(() => {
    // 调用批量标记消息为已读API
    request({
      url: `/consultations/messages/batch-read`,
      method: 'put',
      data: unreadMessageIds
    })
      .then(() => {
        ElMessage({
          type: 'success',
          message: `成功标记 ${unreadMessageIds.length} 条消息为已读`,
        })
        // 更新本地消息状态
        tableData.value.forEach((row: any) => {
          if (!row.isRead) {
            row.isRead = true
          }
        })
      })
      .catch(error => {
        console.error('批量标记已读失败:', error)
        ElMessage.error('批量标记已读失败: ' + (error.message || '未知错误'))
      })
  }).catch(() => {
    // 取消操作
  })
}

// 图片预览
const previewImage = (url: string) => {
  previewUrl.value = url
  previewVisible.value = true
}

// 下载文件
const downloadFile = (url: string) => {
  window.open(url, '_blank')
}

// 上传相关方法
const handleRemove = (file: any) => {
  console.log(file)
}

const handlePreview = (file: any) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

const handleImageSuccess = (response: any) => {
  messageForm.imageUrl = response.url
}

const handleFileSuccess = (response: any) => {
  messageForm.fileUrl = response.url
}

const beforeImageUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

const beforeFileUpload = (file: any) => {
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isLt10M) {
    ElMessage.error('上传文件大小不能超过 10MB!')
    return false
  }
  return true
}

// 提交表单
// 提交表单
const submitForm = () => {
  messageFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 根据消息类型设置content和attachment
      let content = ''
      let attachment = ''
      
      if (messageForm.type === 'TEXT') {
        content = messageForm.content
      } else if (messageForm.type === 'IMAGE') {
        attachment = messageForm.imageUrl
      } else if (messageForm.type === 'FILE') {
        attachment = messageForm.fileUrl
      }
      
      // 准备请求数据
      const consultationIdValue = messageForm.consultationId || consultationId.value
      const senderId = localStorage.getItem('userId') // 使用当前登录用户作为发送者
      
      if (!senderId) {
        ElMessage.error('未找到用户信息，请重新登录')
        return
      }
      
      // 直接使用接收者名称
      const receiverName = messageForm.receiver || ''
      
      // 构建请求数据
      const requestData = {
        content,
        attachment: attachment || null,
        receiverName: receiverName,
        isRead: messageForm.isRead // 添加isRead字段到请求数据
        // 不包含 createTime 字段
      }
      
      // 调用API保存消息
      const apiUrl = `/consultations/${consultationIdValue}/messages`
      const method = dialogType.value === 'add' ? 'post' : 'put'
      const messageId = dialogType.value === 'edit' ? `/${messageForm.id}` : ''
      
      request({
        url: dialogType.value === 'add' ? apiUrl : `${apiUrl}${messageId}`,
        method,
        data: requestData,
        params: {
          senderId
        }
      })
        .then(() => {
          ElMessage({
            type: 'success',
            message: dialogType.value === 'add' ? '添加成功' : '更新成功',
          })
          dialogVisible.value = false
          fetchMessageList()
        })
        .catch(error => {
          console.error('保存消息失败:', error)
          ElMessage.error('保存消息失败: ' + (error.message || '未知错误'))
        })
    }
  })
}
</script>

<style scoped>
.message-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.consultation-info {
  background-color: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.consultation-info h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #303133;
}

.consultation-info p {
  margin: 8px 0;
}
</style>