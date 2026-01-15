<template>
  <div class="appointment-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="handleAdd">添加预约</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="学生姓名">
            <el-input v-model="searchForm.studentName" placeholder="请输入学生姓名" clearable />
          </el-form-item>
          <el-form-item label="咨询师姓名">
            <el-input v-model="searchForm.teacherName" placeholder="请输入咨询师姓名" clearable />
          </el-form-item>
          <el-form-item label="预约状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="待确认" value="PENDING" />
              <el-option label="已确认" value="CONFIRMED" />
              <el-option label="已完成" value="COMPLETED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
        row-key="id"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="学生" width="120">
          <template #default="{ row }">
            {{ row.studentName || row.student?.username || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="咨询师" width="120">
          <template #default="{ row }">
            {{ row.teacherName || row.teacher?.username || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="预约时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(分钟)" width="120" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <div class="button-row">
              <el-button type="primary" link @click="handleViewDetail(row)">
                查看详情
              </el-button>
              <el-button 
                v-if="row.status === 'PENDING'" 
                type="success" 
                link 
                @click="handleUpdateStatus(row, 'CONFIRMED')"
              >
                确认预约
              </el-button>
              <el-button 
                v-if="row.status === 'CONFIRMED'" 
                type="success" 
                link 
                @click="handleUpdateStatus(row, 'COMPLETED')"
              >
                完成预约
              </el-button>
              <el-button 
                v-if="row.status !== 'CANCELLED' && row.status !== 'COMPLETED'" 
                type="warning" 
                link 
                @click="handleCancel(row)"
              >
                取消预约
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑预约对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加预约' : '编辑预约'"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="appointmentFormRef"
        :model="appointmentForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="学生" prop="studentId">
          <el-select
            v-model="appointmentForm.studentId"
            filterable
            placeholder="请选择学生"
            style="width: 100%"
          >
            <el-option
              v-for="item in studentOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id.toString()"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="咨询师" prop="teacherId">
          <el-select
            v-model="appointmentForm.teacherId"
            filterable
            placeholder="请选择咨询师"
            style="width: 100%"
          >
            <el-option
              v-for="item in counselorOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id.toString()"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss"
            format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="时长(分钟)" prop="duration">
          <el-input-number
            v-model="appointmentForm.duration"
            :min="15"
            :max="240"
            :step="15"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="appointmentForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入预约描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="appointmentForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待确认" value="PENDING" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 取消预约对话框 -->
    <el-dialog
      v-model="cancelDialogVisible"
      title="取消预约"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="cancelFormRef"
        :model="cancelForm"
        :rules="cancelRules"
        label-width="100px"
      >
        <el-form-item label="取消原因" prop="cancelReason">
          <el-input
            v-model="cancelForm.cancelReason"
            type="textarea"
            :rows="3"
            placeholder="请输入取消原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCancelForm">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAppointments, getAppointmentDetail, addAppointment, updateAppointmentStatus, deleteAppointment } from '@/api/appointment'
import { getStudentUsers } from '@/api/user'
import { getAllTeachers } from '@/api/consultation'
import { formatDateTime } from '@/utils/dateUtils'

// 搜索表单
const searchForm = reactive({
  studentName: '',
  teacherName: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 学生和咨询师选项
const studentOptions = ref([])
const counselorOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const appointmentForm = reactive({
  id: '',
  studentId: '',
  teacherId: '',
  appointmentTime: '',
  duration: 60,
  description: '',
  status: 'PENDING'
})
const appointmentFormRef = ref()

// 取消预约对话框
const cancelDialogVisible = ref(false)
const cancelForm = reactive({
  id: '',
  cancelReason: ''
})
const cancelFormRef = ref()

// 表单验证规则
const rules = {
  studentId: [
    { required: true, message: '请选择学生', trigger: 'change' }
  ],
  teacherId: [
    { required: true, message: '请选择咨询师', trigger: 'change' }
  ],
  appointmentTime: [
    { required: true, message: '请选择预约时间', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请输入预约时长', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 取消表单验证规则
const cancelRules = {
  cancelReason: [
    { required: true, message: '请输入取消原因', trigger: 'blur' },
    { min: 2, max: 500, message: '长度在 2 到 500 个字符', trigger: 'blur' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchAppointmentList()
  fetchStudentOptions()
  fetchCounselorOptions()
})

// 获取预约列表
const fetchAppointmentList = () => {
  loading.value = true
  
  // 构建查询参数
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    sortBy: 'appointmentTime',
    direction: 'desc',
    // 添加搜索条件
    ...searchForm
  }
  
  // 调用API获取预约列表
  getAppointments(params)
    .then(response => {
      // 处理响应数据
      const { content, totalElements } = response
      
      tableData.value = content
      total.value = totalElements
      loading.value = false
    })
    .catch(error => {
      console.error('获取预约列表失败:', error)
      ElMessage.error('获取预约列表失败')
      loading.value = false
    })
}

// 获取学生选项
const fetchStudentOptions = () => {
  getStudentUsers()
    .then(response => {
      studentOptions.value = response.content.map(user => ({
        id: user.id,
        name: user.username
      })).filter(option => option.id)
    })
    .catch(error => {
      console.error('获取学生列表失败:', error)
      ElMessage.error('获取学生列表失败')
    })
}

// 获取咨询师选项
const fetchCounselorOptions = () => {
  getAllTeachers()
    .then(response => {
      counselorOptions.value = response.map(psychInfo => ({
        id: psychInfo.userId,
        name: psychInfo.name
      })).filter(option => option.id)
    })
    .catch(error => {
      console.error('获取咨询师列表失败:', error)
      ElMessage.error('获取咨询师列表失败')
    })
}

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'PENDING':
      return 'info'
    case 'CONFIRMED':
      return 'primary'
    case 'COMPLETED':
      return 'success'
    case 'CANCELLED':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'PENDING':
      return '待确认'
    case 'CONFIRMED':
      return '已确认'
    case 'COMPLETED':
      return '已完成'
    case 'CANCELLED':
      return '已取消'
    default:
      return '未知'
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchAppointmentList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.studentName = ''
  searchForm.teacherName = ''
  searchForm.status = ''
  handleSearch()
}

// 分页变化
const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchAppointmentList()
}

// 每页条数变化
const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
  fetchAppointmentList()
}

// 添加预约
const handleAdd = () => {
  dialogType.value = 'add'
  appointmentForm.id = ''
  appointmentForm.studentId = ''
  appointmentForm.teacherId = ''
  appointmentForm.appointmentTime = ''
  appointmentForm.duration = 60
  appointmentForm.description = ''
  appointmentForm.status = 'PENDING'
  dialogVisible.value = true
}

// 查看详情
const handleViewDetail = (row: any) => {
  getAppointmentDetail(row.id)
    .then(response => {
      ElMessageBox.alert(
        `<div>
          <p><strong>学生：</strong>${response.student?.username || '未知'}</p>
          <p><strong>咨询师：</strong>${response.teacher?.username || '未知'}</p>
          <p><strong>预约时间：</strong>${formatDateTime(response.appointmentTime)}</p>
          <p><strong>时长：</strong>${response.duration}分钟</p>
          <p><strong>状态：</strong>${getStatusText(response.status)}</p>
          <p><strong>描述：</strong>${response.description || '无'}</p>
          <p><strong>创建时间：</strong>${formatDateTime(response.createTime)}</p>
          <p><strong>更新时间：</strong>${formatDateTime(response.updateTime)}</p>
          ${response.cancelReason ? `<p><strong>取消原因：</strong>${response.cancelReason}</p>` : ''}
        </div>`,
        '预约详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '关闭'
        }
      )
    })
    .catch(error => {
      console.error('获取预约详情失败:', error)
      ElMessage.error('获取预约详情失败')
    })
}

// 更新预约状态
const handleUpdateStatus = (row: any, status: string) => {
  ElMessageBox.confirm(
    `确定要将预约状态更新为"${getStatusText(status)}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    updateAppointmentStatus(row.id, status)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '状态更新成功',
        })
        fetchAppointmentList()
      })
      .catch(error => {
        console.error('更新预约状态失败:', error)
        ElMessage.error('更新预约状态失败')
      })
  }).catch(() => {
    // 取消操作
  })
}

// 取消预约
const handleCancel = (row: any) => {
  cancelForm.id = row.id
  cancelForm.cancelReason = ''
  cancelDialogVisible.value = true
}

// 提交取消表单
const submitCancelForm = () => {
  cancelFormRef.value.validate((valid: boolean) => {
    if (valid) {
      updateAppointmentStatus(cancelForm.id, 'CANCELLED', cancelForm.cancelReason)
        .then(() => {
          ElMessage({
            type: 'success',
            message: '预约已取消'
          })
          cancelDialogVisible.value = false
          fetchAppointmentList()
        })
        .catch(error => {
          console.error('取消预约失败:', error)
          ElMessage.error('取消预约失败')
        })
    }
  })
}

// 删除预约
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除此预约吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    deleteAppointment(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchAppointmentList()
      })
      .catch(error => {
        console.error('删除预约失败:', error)
        ElMessage.error('删除预约失败')
      })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  appointmentFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 准备提交的数据
      const appointmentData = {
        appointmentTime: appointmentForm.appointmentTime,
        duration: appointmentForm.duration,
        description: appointmentForm.description,
        status: appointmentForm.status
      }
      
      if (dialogType.value === 'add') {
        // 添加预约
        addAppointment(appointmentData, parseInt(appointmentForm.studentId), parseInt(appointmentForm.teacherId))
          .then(() => {
            ElMessage({
              type: 'success',
              message: '添加成功'
            })
            dialogVisible.value = false
            fetchAppointmentList()
          })
          .catch(error => {
            console.error('添加预约失败:', error)
            ElMessage.error('添加预约失败: ' + (error.response?.data || error.message || '未知错误'))
          })
      }
    }
  })
}
</script>

<style scoped>
.appointment-list-container {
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

.button-row {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;
}

@media screen and (max-width: 768px) {
  .appointment-list-container .el-button {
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