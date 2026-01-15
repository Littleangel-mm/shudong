<template>
  <div class="consultation-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>咨询管理</span>
          <div>
            <el-button type="primary" @click="handleAdd">添加咨询</el-button>
           
          </div>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
          </el-form-item>
          <el-form-item label="咨询者">
            <el-input v-model="searchForm.studentName" placeholder="请输入咨询者" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="进行中" value="IN_PROGRESS"></el-option>
              <el-option label="已完成" value="COMPLETED"></el-option>
              <el-option label="已关闭" value="CLOSED"></el-option>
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
        <el-table-column prop="title" label="标题" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="studentName" label="咨询者" width="120"></el-table-column>
        <el-table-column prop="teacherName" label="咨询师" width="120"></el-table-column>
        <el-table-column prop="messageCount" label="消息数" width="100" sortable></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastActiveTime" label="最近活动" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.lastActiveTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <!-- 将 button-group 改为 button-row -->
        <el-table-column label="操作" width="320">  <!-- 将宽度从220px增加到320px -->
          <template #default="scope">
            <div class="button-row">
              <el-button size="small" @click="handleViewDetail(scope.row)">查看详情</el-button>
              <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button 
                size="small" 
                :type="scope.row.status === 'CLOSED' ? 'success' : 'warning'"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 'CLOSED' ? '重新开启' : '关闭咨询' }}
              </el-button>
              <el-button 
                size="small" 
                type="danger" 
                @click="handleDelete(scope.row)"
              >
                删除
              </el-button>
            </div>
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
    
    <!-- 咨询表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加咨询' : '编辑咨询'"
      width="600px"
    >
      <el-form :model="consultationForm" :rules="rules" ref="consultationFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="consultationForm.title"></el-input>
        </el-form-item>
        <el-form-item label="咨询者" prop="studentId">
          <el-select v-model="consultationForm.studentId" placeholder="请选择咨询者">
            <el-option 
              v-for="item in studentOptions" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="咨询师" prop="counselorId">
          <el-select v-model="consultationForm.counselorId" placeholder="请选择咨询师">
            <el-option 
              v-for="item in counselorOptions" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="consultationForm.description" type="textarea" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="consultationForm.status">
            <el-radio label="IN_PROGRESS">进行中</el-radio>
            <el-radio label="COMPLETED">已完成</el-radio>
            <el-radio label="CLOSED">已关闭</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConsultations, deleteConsultation, updateConsultationStatus, getAllTeachers, addConsultation, updateConsultation, getConsultationDetail } from '@/api/consultation'
import { formatDateTime } from '@/utils/dateUtils'

// 搜索表单
const searchForm = reactive({
  title: '',
  username: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 咨询师选项
const counselorOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const consultationForm = reactive({
  id: '',
  title: '',
  studentId: '', // 改为studentId
  counselorId: '',
  description: '',
  status: 'IN_PROGRESS'
})
const consultationFormRef = ref()

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入咨询标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入咨询者', trigger: 'blur' }
  ],
  counselorId: [
    { required: true, message: '请选择咨询师', trigger: 'change' }
  ],
  description: [
    { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 生命周期钩子
// 在import部分添加
import { getStudentUsers } from '@/api/user'

// 添加学生选项
const studentOptions = ref([])

// 在onMounted中添加
onMounted(() => {
  fetchConsultationList()
  fetchCounselorOptions()
  fetchStudentOptions() // 添加这一行
})

// 获取学生选项
const fetchStudentOptions = () => {
  // 调用API获取学生列表
  getStudentUsers()
    .then(response => {
      studentOptions.value = response.content.map(user => ({
        id: user.id,
        name: user.username
      })).filter(option => option.id)
    })
    .catch(error => {
      console.error('获取学生列表失败:', error)
    })
}

// 获取咨询列表
const fetchConsultationList = () => {
  loading.value = true
  
  // 构建查询参数
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    sortBy: 'createTime',
    direction: 'desc',
    // 添加搜索条件
    ...searchForm
  }
  
  // 调用API获取咨询列表
  getConsultations(params)
    .then(response => {
      // 处理响应数据
      const { content, totalElements } = response
      
      // 转换数据格式以适应前端表格
      tableData.value = content.map(item => ({
        id: item.id,
        title: item.title,
        studentName: item.studentName || '未知用户',
        teacherName: item.teacherName || '未知咨询师',
        counselorId: item.teacher?.id,
        // 这里可能需要从后端获取消息数量，或者在前端计算
        messageCount: 0, // 默认为0，实际项目中可能需要单独获取
        status: item.status === 'ONGOING' ? 'IN_PROGRESS' : item.status,
        // 最近活动时间可能需要从更新时间获取
        lastActiveTime: item.updateTime || item.createTime,
        createTime: item.createTime,
        // 描述字段在实体中可能不存在，需要根据实际情况调整
        description: ''
      }))
      
      total.value = totalElements
      loading.value = false
    })
    .catch(error => {
      console.error('获取咨询列表失败:', error)
      ElMessage.error('获取咨询列表失败')
      loading.value = false
    })
}

// 获取咨询师选项
const fetchCounselorOptions = () => {
  // 调用API获取心理医生列表
  getAllTeachers()
    .then(response => {
      counselorOptions.value = response.map(psychInfo => ({
        id: psychInfo.userId, // 使用关联的用户ID
        name: psychInfo.name  // 使用心理医生姓名
      })).filter(option => option.id) // 过滤掉没有关联用户ID的心理医生
    })
    .catch(error => {
      console.error('获取咨询师列表失败:', error)
      ElMessage.error('获取咨询师列表失败')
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

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchConsultationList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.title = ''
  searchForm.studentName = ''
  searchForm.status = ''
  handleSearch()
}

// 分页变化
const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchConsultationList()
}

// 每页条数变化
const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
  fetchConsultationList()
}

// 添加咨询
const handleAdd = () => {
  dialogType.value = 'add'
  consultationForm.id = ''
  consultationForm.title = ''
  consultationForm.username = ''
  consultationForm.counselorId = ''
  consultationForm.description = ''
  consultationForm.status = 'IN_PROGRESS'
  dialogVisible.value = true
}

// 编辑咨询
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  consultationForm.id = row.id
  consultationForm.title = row.title
  consultationForm.username = row.username
  consultationForm.counselorId = row.counselorId
  consultationForm.description = row.description || ''
  consultationForm.status = row.status
  dialogVisible.value = true
}

// 查看消息
const handleViewMessages = (row: any) => {
  // 跳转到消息列表页面，并传递咨询ID
  window.location.href = `#/consultation/messages?consultationId=${row.id}`
}

// 查看详情
const handleViewDetail = (row: any) => {
  // 获取咨询详情
  getConsultationDetail(row.id)
    .then(response => {
      // 显示详情对话框
      ElMessageBox.alert(
        `<div>
          <p><strong>标题：</strong>${response.title}</p>
          <p><strong>咨询者：</strong>${response.studentName || '未知'}</p>
          <p><strong>咨询师：</strong>${response.teacherName || '未知'}</p>
          <p><strong>状态：</strong>${getStatusText(response.status)}</p>
          <p><strong>创建时间：</strong>${response.createTime}</p>
          <p><strong>最后更新：</strong>${response.updateTime}</p>
          <p><strong>描述：</strong>${response.description || '无'}</p>
        </div>`,
        '咨询详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '关闭'
        }
      )
    })
    .catch(error => {
      console.error('获取咨询详情失败:', error)
      ElMessage.error('获取咨询详情失败')
    })
}

// 删除咨询
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除咨询 "${row.title}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API删除咨询
    deleteConsultation(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchConsultationList()
      })
      .catch(error => {
        console.error('删除咨询失败:', error)
        ElMessage.error('删除咨询失败')
      })
  }).catch(() => {
    // 取消删除
  })
}

// 切换咨询状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'CLOSED' ? 'ONGOING' : 'CLOSED'
  const statusText = newStatus === 'ONGOING' ? '重新开启' : '关闭'
  
  ElMessageBox.confirm(
    `确定要${statusText}咨询 "${row.title}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新咨询状态
    updateConsultationStatus(row.id, newStatus)
      .then(() => {
        ElMessage({
          type: 'success',
          message: `${statusText}成功`,
        })
        // 更新本地状态
        row.status = newStatus === 'ONGOING' ? 'IN_PROGRESS' : newStatus
        // 或者重新获取列表
        // fetchConsultationList()
      })
      .catch(error => {
        console.error('更新咨询状态失败:', error)
        ElMessage.error(`${statusText}失败`)
      })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  consultationFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 准备提交的数据
      const consultationData = {
        title: consultationForm.title,
        status: consultationForm.status
      }
      
      if (dialogType.value === 'add') {
        // 添加咨询
        addConsultation(consultationData, parseInt(consultationForm.studentId), parseInt(consultationForm.counselorId))
          .then(() => {
            ElMessage({
              type: 'success',
              message: '添加成功'
            })
            dialogVisible.value = false
            fetchConsultationList()
          })
          .catch(error => {
            console.error('添加咨询失败:', error)
            ElMessage.error('添加咨询失败: ' + (error.response?.data || error.message || '未知错误'))
          })
      } else {
        // 更新咨询
        updateConsultation(parseInt(consultationForm.id), consultationData)
          .then(() => {
            ElMessage({
              type: 'success',
              message: '更新成功'
            })
            dialogVisible.value = false
            fetchConsultationList()
          })
          .catch(error => {
            console.error('更新咨询失败:', error)
            ElMessage.error('更新咨询失败: ' + (error.response?.data || error.message || '未知错误'))
          })
      }
    }
  })
}
</script>

<style scoped>
.consultation-list-container {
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

/* 按钮组样式 - 改为与其他页面一致的flex布局 */
.button-row {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;  /* 将间距从5px增加到10px */
}

/* 添加一些响应式样式 */
@media screen and (max-width: 768px) {
  .consultation-list-container .el-button {
    margin-bottom: 8px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .card-header .el-button {
    margin-top: 10px;
  }
  
  .button-row {
    flex-wrap: wrap;
  }
}
</style>