<template>
  <div class="zone-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>专区管理</span>
          <el-button type="primary" @click="handleAdd">添加专区</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="专区名称">
            <el-input v-model="searchForm.name" placeholder="请输入专区名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="启用" value="ENABLED"></el-option>
              <el-option label="禁用" value="DISABLED"></el-option>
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
        <el-table-column prop="name" label="专区名称" width="150"></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="postCount" label="帖子数量" width="100" sortable></el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="scope">
            <el-icon v-if="scope.row.icon">
              <component :is="scope.row.icon"></component>
            </el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" sortable></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ENABLED' ? 'success' : 'info'">
              {{ scope.row.status === 'ENABLED' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button 
              size="small" 
              :type="scope.row.status === 'ENABLED' ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 'ENABLED' ? '禁用' : '启用' }}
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
    
    <!-- 专区表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加专区' : '编辑专区'"
      width="600px"
    >
      <el-form :model="zoneForm" :rules="rules" ref="zoneFormRef" label-width="100px">
        <el-form-item label="专区名称" prop="name">
          <el-input v-model="zoneForm.name"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="zoneForm.description" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-select v-model="zoneForm.icon" placeholder="请选择图标">
            <el-option 
              v-for="item in iconOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value">
              <el-icon>
                <component :is="item.value"></component>
              </el-icon>
              <span style="margin-left: 10px">{{ item.label }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
            :before-upload="beforeCoverUpload"
          >
            <img v-if="zoneForm.coverImage" :src="zoneForm.coverImage" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="专区规则" prop="rules">
          <el-input v-model="zoneForm.rules" type="textarea" :rows="5" placeholder="请输入专区发帖规则"></el-input>
        </el-form-item>
        <el-form-item label="是否需要审核" prop="needApproval">
          <el-switch v-model="zoneForm.needApproval"></el-switch>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="zoneForm.sort" :min="0" :max="999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="zoneForm.status">
            <el-radio label="ENABLED">启用</el-radio>
            <el-radio label="DISABLED">禁用</el-radio>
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
import { Plus } from '@element-plus/icons-vue'
import { getZones, getZoneDetail, addZone, updateZone, deleteZone, updateZoneStatus } from '@/api/zone'
import { formatDateTime } from '@/utils/dateUtils'

// 搜索表单
const searchForm = reactive({
  name: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 图标选项
const iconOptions = [
  { value: 'ChatDotRound', label: '聊天' },
  { value: 'Document', label: '文档' },
  { value: 'Location', label: '位置' },
  { value: 'Star', label: '星星' },
  { value: 'User', label: '用户' },
  { value: 'Setting', label: '设置' },
  { value: 'Edit', label: '编辑' },
  { value: 'Message', label: '消息' },
  { value: 'Search', label: '搜索' },
  { value: 'Bell', label: '通知' }
]

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const zoneForm = reactive({
  id: '',
  name: '',
  description: '',
  icon: '',
  coverImage: '',
  rules: '',
  needApproval: false,
  sort: 0,
  status: 'ENABLED'
})
const zoneFormRef = ref()

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入专区名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' }
  ],
  rules: [
    { max: 1000, message: '长度不能超过 1000 个字符', trigger: 'blur' }
  ],
  sort: [
    { required: true, message: '请输入排序值', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchZoneList()
})

// 获取专区列表
const fetchZoneList = () => {
  loading.value = true
  
  // 构建请求参数
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    name: searchForm.name || undefined,
    sortBy: 'sort',
    direction: 'asc'
  }
  
  // 处理状态筛选
  if (searchForm.status) {
    params.status = searchForm.status === 'ENABLED' ? 'true' : 'false'
  }
  
  getZones(params)
    .then(res => {
      // 处理返回的数据
      const { content, totalElements } = res
      
      // 转换后端数据格式为前端所需格式
      tableData.value = content.map(item => ({
        ...item,
        // 将enabled布尔值转换为前端状态字符串
        status: item.enabled ? 'ENABLED' : 'DISABLED',
        postCount: item.postCount || 0
      }))
      
      total.value = totalElements
    })
    .catch(error => {
      console.error('获取专区列表失败:', error)
      ElMessage.error('获取专区列表失败')
    })
    .finally(() => {
      loading.value = false
    })
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchZoneList()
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
  fetchZoneList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchZoneList()
}

// 上传封面图片成功回调
const handleCoverSuccess = (res: any, file: any) => {
  zoneForm.coverImage = res.data // 假设后端返回的数据格式为 {data: '图片URL'}
}

// 上传前检查
const beforeCoverUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('上传封面图片只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传封面图片大小不能超过 2MB!')
  }
  return (isJPG || isPNG) && isLt2M
}

// 添加专区
const handleAdd = () => {
  dialogType.value = 'add'
  zoneForm.id = ''
  zoneForm.name = ''
  zoneForm.description = ''
  zoneForm.icon = ''
  zoneForm.coverImage = ''
  zoneForm.rules = ''
  zoneForm.needApproval = false
  zoneForm.sort = 0
  zoneForm.status = 'ENABLED'
  dialogVisible.value = true
}

// 编辑专区
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  
  // 获取最新的专区详情
  loading.value = true
  getZoneDetail(row.id)
    .then(res => {
      zoneForm.id = res.id
      zoneForm.name = res.name
      zoneForm.description = res.description || ''
      zoneForm.icon = res.icon || ''
      zoneForm.coverImage = res.coverImage || ''
      zoneForm.rules = res.rules || ''
      zoneForm.needApproval = res.needApproval || false
      zoneForm.sort = res.sort || 0
      zoneForm.status = res.enabled ? 'ENABLED' : 'DISABLED'
      
      dialogVisible.value = true
    })
    .catch(error => {
      console.error('获取专区详情失败:', error)
      ElMessage.error('获取专区详情失败')
    })
    .finally(() => {
      loading.value = false
    })
}

// 删除专区
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除专区 "${row.name}" 吗？删除后该专区下的所有帖子将无法访问。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    deleteZone(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchZoneList()
      })
      .catch(error => {
        console.error('删除专区失败:', error)
        ElMessage.error('删除专区失败: ' + (error.response?.data || error.message))
      })
  }).catch(() => {
    // 取消删除
  })
}

// 切换专区状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  const statusText = newStatus === 'ENABLED' ? '启用' : '禁用'
  const enabled = newStatus === 'ENABLED'
  
  ElMessageBox.confirm(
    `确定要${statusText}专区 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    updateZoneStatus(row.id, enabled)
      .then(() => {
        ElMessage({
          type: 'success',
          message: `${statusText}成功`,
        })
        row.status = newStatus
      })
      .catch(error => {
        console.error(`${statusText}专区失败:`, error)
        ElMessage.error(`${statusText}专区失败: ` + (error.response?.data || error.message))
      })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  zoneFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 转换表单数据为API所需格式
      const zoneData = {
        ...zoneForm,
        enabled: zoneForm.status === 'ENABLED'
      }
      
      // 根据对话框类型决定是新增还是更新
      const request = dialogType.value === 'add' 
        ? addZone(zoneData)
        : updateZone(zoneForm.id, zoneData)
      
      request
        .then(() => {
          ElMessage({
            type: 'success',
            message: dialogType.value === 'add' ? '添加成功' : '更新成功',
          })
          dialogVisible.value = false
          fetchZoneList()
        })
        .catch(error => {
          console.error(dialogType.value === 'add' ? '添加专区失败:' : '更新专区失败:', error)
          ElMessage.error((dialogType.value === 'add' ? '添加' : '更新') + '专区失败: ' + 
            (error.response?.data || error.message))
        })
    }
  })
}
</script>

<style scoped>
.zone-list-container {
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

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>