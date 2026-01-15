<template>
  <div class="psych-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>心理医生管理</span>
          <el-button type="primary" @click="handleAdd">添加心理医生</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="姓名">
            <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable></el-input>
          </el-form-item>
          <!-- 移除专业搜索 -->
          <!-- <el-form-item label="专业">
            <el-input v-model="searchForm.specialty" placeholder="请输入专业" clearable></el-input>
          </el-form-item> -->
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="在职" value="ACTIVE"></el-option>
              <el-option label="离职" value="INACTIVE"></el-option>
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
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="title" label="职称" width="120"></el-table-column>
        <!-- 移除专业列 -->
        <!-- <el-table-column prop="specialty" label="专业" width="150"></el-table-column> -->
        <el-table-column prop="content" label="简介" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ scope.row.status === 'ACTIVE' ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <div class="button-row">
              <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
              <el-button 
                size="small" 
                :type="scope.row.status === 'ACTIVE' ? 'warning' : 'success'"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 'ACTIVE' ? '设为离职' : '设为在职' }}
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
    
    <!-- 心理医生表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加心理医生' : '编辑心理医生'"
      width="600px"
    >
      <el-form :model="psychForm" :rules="rules" ref="psychFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="psychForm.name"></el-input>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-input v-model="psychForm.title"></el-input>
        </el-form-item>
        <el-form-item label="简介" prop="content">
          <el-input v-model="psychForm.content" type="textarea" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="图片链接" prop="coverImage">
          <el-input v-model="psychForm.coverImage" placeholder="请输入图片URL链接"></el-input>
          <div class="image-preview" v-if="psychForm.coverImage">
            <img :src="psychForm.coverImage" alt="预览图片" style="max-width: 100%; max-height: 200px; margin-top: 10px;">
          </div>
        </el-form-item>
        <el-form-item label="关联用户" prop="userId">
          <el-select v-model="psychForm.userId" filterable clearable placeholder="请选择关联用户">
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="user.username + (user.realName ? ` (${user.realName})` : '')"
              :value="user.id"
            ></el-option>
          </el-select>
          <div class="tip-text" style="font-size: 12px; color: #909399; margin-top: 5px;">
            关联用户后，该用户可以被此老师管理
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="psychForm.status">
            <el-radio :label="true">在职</el-radio>
            <el-radio :label="false">离职</el-radio>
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
import { getPsychList, getPsychDetail, addPsych, updatePsych, deletePsych, togglePsychStatus } from '../../api/psych'
import { getUsers } from '../../api/user' // 导入获取用户列表的API

// 搜索表单
const searchForm = reactive({
  name: '',
  // specialty: '', // 移除此字段
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
// 添加表单ref
const psychFormRef = ref(null)
// 用户选项
const userOptions = ref([])

// 初始化表单
const psychForm = reactive({
  id: '',
  userId: null,
  name: '',
  title: '',
  content: '',
  coverImage: '', // 添加图片链接字段
  status: true
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  title: [
    { required: true, message: '请输入职称', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入简介', trigger: 'blur' }
  ],
  coverImage: [
    { required: true, message: '请输入图片链接', trigger: 'blur' },
    { type: 'url', message: '请输入有效的URL链接', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchPsychList()
  fetchUsers() // 获取用户列表
})

// 获取用户列表
const fetchUsers = () => {
  getUsers({
    page: 0,
    size: 1000, // 获取足够多的用户
    enabled: true
  })
    .then(response => {
      userOptions.value = response.content || []
    })
    .catch(error => {
      ElMessage.error('获取用户列表失败：' + error.message)
    })
}

// 获取心理医生列表 - 添加这个函数
const fetchPsychList = () => {
  loading.value = true
  getPsychList({
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    name: searchForm.name || undefined,
    status: searchForm.status || undefined,
    sortBy: 'createTime',
    direction: 'desc'
  })
    .then(response => {
      tableData.value = response.content
      total.value = response.totalElements
    })
    .catch(error => {
      ElMessage.error('获取心理医生列表失败：' + error.message)
    })
    .finally(() => {
      loading.value = false
    })
}

// 搜索 - 添加这个函数
const handleSearch = () => {
  currentPage.value = 1
  fetchPsychList()
}

// 重置搜索 - 添加这个函数
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchPsychList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchPsychList()
}

// 添加心理医生
const handleAdd = () => {
  dialogType.value = 'add'
  psychForm.id = ''
  psychForm.userId = null
  psychForm.name = ''
  psychForm.title = ''
  psychForm.content = ''
  psychForm.coverImage = ''
  psychForm.status = true
  dialogVisible.value = true
}

// 编辑心理医生
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  psychForm.id = row.id
  psychForm.userId = row.userId
  psychForm.name = row.name
  psychForm.title = row.title
  psychForm.content = row.content
  psychForm.coverImage = row.coverImage
  psychForm.status = row.status
  dialogVisible.value = true
}

// 删除心理医生
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除心理医生 ${row.name} 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    deletePsych(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchPsychList()
      })
      .catch(error => {
        ElMessage.error('删除失败：' + error.message)
      })
  }).catch(() => {
    // 取消删除
  })
}

// 切换心理医生状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  const statusText = newStatus === 'ACTIVE' ? '在职' : '离职'
  
  ElMessageBox.confirm(
    `确定要将心理医生 ${row.name} 状态修改为${statusText}吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    togglePsychStatus(row.id, newStatus === 'ACTIVE')
      .then(() => {
        ElMessage({
          type: 'success',
          message: `状态已更新为${statusText}`,
        })
        row.status = newStatus
      })
      .catch(error => {
        ElMessage.error(`更新状态失败：${error.message}`)
      })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  psychFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (dialogType.value === 'add') {
        addPsych(psychForm)
          .then(() => {
            ElMessage({
              type: 'success',
              message: '添加成功',
            })
            dialogVisible.value = false
            fetchPsychList()
          })
          .catch(error => {
            ElMessage.error('添加失败：' + error.message)
          })
      } else {
        updatePsych(psychForm.id, psychForm)
          .then(() => {
            ElMessage({
              type: 'success',
              message: '更新成功',
            })
            dialogVisible.value = false
            fetchPsychList()
          })
          .catch(error => {
            ElMessage.error('更新失败：' + error.message)
          })
      }
    }
  })
}
</script>

<style scoped>
.psych-list-container {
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
  gap: 5px;
}
.image-preview {
  margin-top: 10px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  padding: 10px;
  text-align: center;
}
</style>