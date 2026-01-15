<template>
  <div class="category-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleAdd">添加分类</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="分类名称">
            <el-input v-model="searchForm.name" placeholder="请输入分类名称" clearable></el-input>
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
        <el-table-column prop="name" label="分类名称" width="150"></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="articleCount" label="文章数量" width="100" sortable></el-table-column>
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
    
    <!-- 分类表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加分类' : '编辑分类'"
      width="500px"
    >
      <el-form :model="categoryForm" :rules="rules" ref="categoryFormRef" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="categoryForm.description" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="categoryForm.sort" :min="0" :max="999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="categoryForm.status">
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
import { getCategories, addCategory, updateCategory, deleteCategory, updateCategoryStatus } from '@/api/category'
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

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const categoryForm = reactive({
  id: '',
  name: '',
  description: '',
  sort: 0,
  status: 'ENABLED'
})
const categoryFormRef = ref()

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' }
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
  fetchCategoryList()
})

// 获取分类列表
const fetchCategoryList = () => {
  loading.value = true
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    name: searchForm.name || undefined,
    status: searchForm.status || undefined,
    sortBy: 'sort',
    direction: 'asc'
  }

  getCategories(params)
    .then(res => {
      // 处理后端返回的分页数据
      tableData.value = res.content.map((item: any) => ({
        ...item,
        status: item.enabled ? 'ENABLED' : 'DISABLED',
        articleCount: item.articleCount || 0 // 如果后端没有返回文章数量，默认为0
      }))
      total.value = res.totalElements
    })
    .catch(error => {
      console.error('获取分类列表失败:', error)
      ElMessage.error('获取分类列表失败')
    })
    .finally(() => {
      loading.value = false
    })
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchCategoryList()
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
  fetchCategoryList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchCategoryList()
}

// 添加分类
const handleAdd = () => {
  dialogType.value = 'add'
  categoryForm.id = ''
  categoryForm.name = ''
  categoryForm.description = ''
  categoryForm.sort = 0
  categoryForm.status = 'ENABLED'
  dialogVisible.value = true
}

// 编辑分类
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  categoryForm.id = row.id
  categoryForm.name = row.name
  categoryForm.description = row.description
  categoryForm.sort = row.sort
  categoryForm.status = row.status
  dialogVisible.value = true
}

// 删除分类
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除分类 "${row.name}" 吗？删除后关联的文章将失去分类标签。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    deleteCategory(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        fetchCategoryList()
      })
      .catch(error => {
        console.error('删除分类失败:', error)
        ElMessage.error(error.response?.data || '删除分类失败')
      })
  }).catch(() => {
    // 取消删除
  })
}

// 切换分类状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  const enabled = newStatus === 'ENABLED'
  const statusText = enabled ? '启用' : '禁用'
  
  ElMessageBox.confirm(
    `确定要${statusText}分类 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    updateCategoryStatus(row.id, enabled)
      .then(res => {
        ElMessage({
          type: 'success',
          message: `${statusText}成功`,
        })
        // 更新本地数据状态
        row.status = newStatus
        row.enabled = enabled
      })
      .catch(error => {
        console.error(`${statusText}分类失败:`, error)
        ElMessage.error(error.response?.data || `${statusText}分类失败`)
      })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  categoryFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 转换状态为enabled字段
      const categoryData = {
        ...categoryForm,
        enabled: categoryForm.status === 'ENABLED'
      }
      
      const savePromise = dialogType.value === 'add'
        ? addCategory(categoryData)
        : updateCategory(categoryForm.id, categoryData)
      
      savePromise
        .then(() => {
          ElMessage({
            type: 'success',
            message: dialogType.value === 'add' ? '添加成功' : '更新成功',
          })
          dialogVisible.value = false
          fetchCategoryList()
        })
        .catch(error => {
          console.error(dialogType.value === 'add' ? '添加分类失败:' : '更新分类失败:', error)
          ElMessage.error(error.response?.data || (dialogType.value === 'add' ? '添加分类失败' : '更新分类失败'))
        })
    }
  })
}
</script>

<style scoped>
.category-list-container {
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
</style>