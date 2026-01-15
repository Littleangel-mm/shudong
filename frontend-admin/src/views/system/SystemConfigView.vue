<template>
  <div class="system-config-container">
    <!-- 系统信息卡片 -->
    <el-card class="box-card system-info-card" v-loading="systemInfoLoading">
      <template #header>
        <div class="card-header">
          <span>系统信息</span>
          <el-button type="primary" @click="fetchSystemInfo" size="small">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>
      </template>
      
      <el-descriptions :column="3" border>
        <el-descriptions-item label="Java版本">{{ systemInfo.javaVersion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ systemInfo.osName || '-' }} {{ systemInfo.osVersion || '' }}</el-descriptions-item>
        <el-descriptions-item label="服务器时间">{{ systemInfo.serverTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总内存">{{ systemInfo.totalMemory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="已用内存">{{ systemInfo.usedMemory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="最大可用内存">{{ systemInfo.maxMemory || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="statistics-cards">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="stat-header">总配置数</div>
          </template>
          <div class="stat-value">{{ statistics.totalConfigs || 0 }}</div>
        </el-card>
        
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="stat-header">已启用配置</div>
          </template>
          <div class="stat-value success">{{ statistics.enabledConfigs || 0 }}</div>
        </el-card>
        
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="stat-header">已禁用配置</div>
          </template>
          <div class="stat-value warning">{{ statistics.disabledConfigs || 0 }}</div>
        </el-card>
      </div>
    </el-card>
    
    <!-- 系统配置列表卡片 -->
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>系统配置管理</span>
          <el-button type="primary" @click="handleAdd">添加配置</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="配置键">
            <el-input v-model="searchForm.configKey" placeholder="请输入配置键" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.enabled" placeholder="请选择状态" clearable>
              <el-option :label="'启用'" :value="true"></el-option>
              <el-option :label="'禁用'" :value="false"></el-option>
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
        <el-table-column prop="configKey" label="配置键" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="configValue" label="配置值" show-overflow-tooltip>
          <template #default="scope">
            <div class="config-value-cell">
              <span>{{ scope.row.configValue }}</span>
              <el-button 
                link 
                type="primary" 
                size="small" 
                @click="copyConfigValue(scope.row.configValue)"
              >
                <el-icon><CopyDocument /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="enabled" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button 
              size="small" 
              :type="scope.row.enabled ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.enabled ? '禁用' : '启用' }}
            </el-button>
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
    
    <!-- 配置表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加配置' : '编辑配置'"
      width="500px"
    >
      <el-form :model="configForm" :rules="rules" ref="configFormRef" label-width="100px">
        <el-form-item label="配置键" prop="configKey">
          <el-input v-model="configForm.configKey" :disabled="dialogType === 'edit'"></el-input>
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input v-model="configForm.configValue" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="configForm.description" type="textarea" :rows="2"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="enabled">
          <el-radio-group v-model="configForm.enabled">
            <el-radio :label="true">启用</el-radio>
            <el-radio :label="false">禁用</el-radio>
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
import { CopyDocument, Refresh } from '@element-plus/icons-vue'

// 搜索表单
const searchForm = reactive({
  configKey: '',
  enabled: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 系统信息
const systemInfo = ref({})
const systemInfoLoading = ref(false)
const statistics = ref({
  totalConfigs: 0,
  enabledConfigs: 0,
  disabledConfigs: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const configForm = reactive({
  id: '',
  configKey: '',
  configValue: '',
  description: '',
  enabled: true
})
const configFormRef = ref()

// 表单验证规则
const rules = {
  configKey: [
    { required: true, message: '请输入配置键', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  configValue: [
    { required: true, message: '请输入配置值', trigger: 'blur' },
    { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' }
  ],
  enabled: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchConfigList()
  fetchSystemInfo()
  fetchStatistics()
})

// 获取配置列表
const fetchConfigList = () => {
  loading.value = true
  // 这里应该调用API获取配置列表
  // 模拟API调用
  setTimeout(() => {
    tableData.value = [
      {
        id: 1,
        configKey: 'site.name',
        configValue: '天空树洞',
        description: '网站名称',
        enabled: true,
        createTime: '2023-05-10 14:30:00',
        updateTime: '2023-05-10 14:30:00'
      },
      {
        id: 2,
        configKey: 'site.description',
        configValue: '一个安全、温暖的树洞社区',
        description: '网站描述',
        enabled: true,
        createTime: '2023-05-10 14:31:00',
        updateTime: '2023-05-10 14:31:00'
      },
      {
        id: 3,
        configKey: 'site.keywords',
        configValue: '树洞,心理,社区,倾诉,交流',
        description: '网站关键词',
        enabled: true,
        createTime: '2023-05-10 14:32:00',
        updateTime: '2023-05-10 14:32:00'
      },
      {
        id: 4,
        configKey: 'site.icp',
        configValue: '京ICP备12345678号',
        description: 'ICP备案号',
        enabled: true,
        createTime: '2023-05-10 14:33:00',
        updateTime: '2023-05-10 14:33:00'
      },
      {
        id: 5,
        configKey: 'upload.max_size',
        configValue: '5242880',
        description: '上传文件最大大小（字节）',
        enabled: true,
        createTime: '2023-05-10 14:34:00',
        updateTime: '2023-05-10 14:34:00'
      },
      {
        id: 6,
        configKey: 'upload.allowed_types',
        configValue: 'jpg,jpeg,png,gif,doc,docx,pdf',
        description: '允许上传的文件类型',
        enabled: true,
        createTime: '2023-05-10 14:35:00',
        updateTime: '2023-05-10 14:35:00'
      },
      {
        id: 7,
        configKey: 'mail.smtp_host',
        configValue: 'smtp.example.com',
        description: '邮件SMTP服务器地址',
        enabled: false,
        createTime: '2023-05-10 14:36:00',
        updateTime: '2023-05-10 14:36:00'
      },
      {
        id: 8,
        configKey: 'mail.smtp_port',
        configValue: '465',
        description: '邮件SMTP服务器端口',
        enabled: false,
        createTime: '2023-05-10 14:37:00',
        updateTime: '2023-05-10 14:37:00'
      }
    ]
    total.value = 8
    loading.value = false
  }, 500)
}

// 获取系统信息
const fetchSystemInfo = () => {
  systemInfoLoading.value = true
  // 这里应该调用API获取系统信息
  // 模拟API调用
  setTimeout(() => {
    systemInfo.value = {
      javaVersion: '17.0.6',
      osName: 'Windows',
      osVersion: '10',
      serverTime: '2023-05-20 15:30:45',
      totalMemory: '512MB',
      freeMemory: '128MB',
      usedMemory: '384MB',
      maxMemory: '1024MB'
    }
    systemInfoLoading.value = false
  }, 500)
}

// 获取统计信息
const fetchStatistics = () => {
  // 这里应该调用API获取统计信息
  // 模拟API调用
  setTimeout(() => {
    statistics.value = {
      totalConfigs: 8,
      enabledConfigs: 6,
      disabledConfigs: 2
    }
  }, 500)
}

// 复制配置值
const copyConfigValue = (value: string) => {
  navigator.clipboard.writeText(value).then(() => {
    ElMessage({
      message: '复制成功',
      type: 'success',
      duration: 1500
    })
  }).catch(() => {
    ElMessage({
      message: '复制失败，请手动复制',
      type: 'error'
    })
  })
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchConfigList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.configKey = ''
  searchForm.enabled = null
  handleSearch()
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchConfigList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchConfigList()
}

// 添加配置
const handleAdd = () => {
  dialogType.value = 'add'
  configForm.id = ''
  configForm.configKey = ''
  configForm.configValue = ''
  configForm.description = ''
  configForm.enabled = true
  dialogVisible.value = true
}

// 编辑配置
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  configForm.id = row.id
  configForm.configKey = row.configKey
  configForm.configValue = row.configValue
  configForm.description = row.description
  configForm.enabled = row.enabled
  dialogVisible.value = true
}

// 删除配置
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除配置 "${row.configKey}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 这里应该调用API删除配置
    ElMessage({
      type: 'success',
      message: '删除成功',
    })
    fetchConfigList()
    fetchStatistics()
  }).catch(() => {
    // 取消删除
  })
}

// 切换配置状态
const handleToggleStatus = (row: any) => {
  const newStatus = !row.enabled
  const statusText = newStatus ? '启用' : '禁用'
  
  ElMessageBox.confirm(
    `确定要${statusText}配置 "${row.configKey}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 这里应该调用API更新配置状态
    ElMessage({
      type: 'success',
      message: `${statusText}成功`,
    })
    row.enabled = newStatus
    fetchStatistics()
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  configFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 这里应该调用API保存配置
      ElMessage({
        type: 'success',
        message: dialogType.value === 'add' ? '添加成功' : '更新成功',
      })
      dialogVisible.value = false
      fetchConfigList()
      fetchStatistics()
    }
  })
}
</script>

<style scoped>
.system-config-container {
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

.system-info-card {
  margin-bottom: 20px;
}

.statistics-cards {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.stat-card {
  flex: 1;
  margin: 0 10px;
}

.stat-card:first-child {
  margin-left: 0;
}

.stat-card:last-child {
  margin-right: 0;
}

.stat-header {
  font-size: 14px;
  color: #606266;
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  text-align: center;
  padding: 10px 0;
}

.stat-value.success {
  color: #67c23a;
}

.stat-value.warning {
  color: #e6a23c;
}

.config-value-cell {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>