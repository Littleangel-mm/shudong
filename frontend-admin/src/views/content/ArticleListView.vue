<template>
  <div class="article-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>文章管理</span>
          <el-button type="primary" @click="handleAdd">添加文章</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
              <el-option 
                v-for="item in categoryOptions" 
                :key="item.id" 
                :label="item.name" 
                :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="已发布" value="PUBLISHED"></el-option>
              <el-option label="草稿" value="DRAFT"></el-option>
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
        <el-table-column prop="title" label="标题" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120"></el-table-column>
        <el-table-column prop="authorName" label="作者" width="120"></el-table-column>
        <el-table-column prop="summary" label="摘要" show-overflow-tooltip></el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" sortable></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'PUBLISHED' ? 'success' : 'info'">
              {{ scope.row.status === 'PUBLISHED' ? '已发布' : '草稿' }}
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
              :type="scope.row.status === 'PUBLISHED' ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 'PUBLISHED' ? '下架' : '发布' }}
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
    
    <!-- 文章表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加文章' : '编辑文章'"
      width="800px"
    >
      <el-form :model="articleForm" :rules="rules" ref="articleFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="articleForm.title"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="articleForm.categoryId" placeholder="请选择分类">
            <el-option 
              v-for="item in categoryOptions" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="articleForm.summary" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="articleForm.content" type="textarea" :rows="10"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="articleForm.coverImage" placeholder="请输入图片链接地址"></el-input>
          <div v-if="articleForm.coverImage" style="margin-top: 10px;">
            <img :src="articleForm.coverImage" style="max-width: 200px; max-height: 200px;" />
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="articleForm.status">
            <el-radio value="PUBLISHED">发布</el-radio>
            <el-radio value="DRAFT">草稿</el-radio>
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
import { getArticles, getArticleDetail, addArticle, updateArticle, deleteArticle, getAllCategories } from '@/api/article'
import { formatDateTime } from '@/utils/dateUtils' // 导入日期格式化函数

// 搜索表单
const searchForm = reactive({
  title: '',
  categoryId: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 分类选项
const categoryOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const articleForm = reactive({
  id: '',
  title: '',
  categoryId: '',
  summary: '',
  content: '',
  coverImage: '',
  status: 'DRAFT'
})
const articleFormRef = ref()

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  summary: [
    { required: true, message: '请输入摘要', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchArticleList()
  fetchCategoryOptions()
})

// 获取文章列表
const fetchArticleList = () => {
  loading.value = true
  // 调用真实API获取文章列表
  getArticles({
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    title: searchForm.title || undefined,
    categoryId: searchForm.categoryId || undefined,
    status: searchForm.status || undefined
  }).then(res => {
    // 处理返回的数据
    const { content, totalElements } = res
    tableData.value = content.map(item => ({
      id: item.id,
      title: item.title,
      categoryId: item.category?.id,
      categoryName: item.category?.name,
      authorId: item.author?.id,
      authorName: item.author?.username,
      summary: item.summary || item.content.substring(0, 50) + '...',
      content: item.content,
      coverImage: item.coverImage,
      viewCount: item.viewCount,
      status: item.status ? 'PUBLISHED' : 'DRAFT',
      createTime: item.createTime
    }))
    total.value = totalElements
  }).catch(error => {
    console.error('获取文章列表失败:', error)
    ElMessage.error('获取文章列表失败')
  }).finally(() => {
    loading.value = false
  })
}

// 获取分类选项
const fetchCategoryOptions = () => {
  // 调用真实API获取分类列表
  getAllCategories().then(res => {
    categoryOptions.value = res
  }).catch(error => {
    console.error('获取分类列表失败:', error)
    ElMessage.error('获取分类列表失败')
  })
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchArticleList()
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
  fetchArticleList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchArticleList()
}

// 添加文章
const handleAdd = () => {
  dialogType.value = 'add'
  articleForm.id = ''
  articleForm.title = ''
  articleForm.categoryId = ''
  articleForm.summary = ''
  articleForm.content = ''
  articleForm.coverImage = ''
  articleForm.status = 'DRAFT'
  dialogVisible.value = true
}

// 编辑文章
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  articleForm.id = row.id
  articleForm.title = row.title
  articleForm.categoryId = row.categoryId
  articleForm.summary = row.summary
  articleForm.content = row.content
  articleForm.coverImage = row.coverImage
  articleForm.status = row.status
  dialogVisible.value = true
}

// 删除文章
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除文章 "${row.title}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用真实API删除文章
    deleteArticle(row.id).then(() => {
      ElMessage({
        type: 'success',
        message: '删除成功',
      })
      fetchArticleList()
    }).catch(error => {
      console.error('删除文章失败:', error)
      ElMessage.error('删除文章失败')
    })
  }).catch(() => {
    // 取消删除
  })
}

// 切换文章状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'PUBLISHED' ? 'DRAFT' : 'PUBLISHED'
  const statusText = newStatus === 'PUBLISHED' ? '发布' : '下架'
  
  ElMessageBox.confirm(
    `确定要${statusText}文章 "${row.title}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用真实API更新文章状态
    updateArticle(row.id, {
      ...row,
      status: newStatus === 'PUBLISHED'
    }).then(() => {
      ElMessage({
        type: 'success',
        message: `${statusText}成功`,
      })
      row.status = newStatus
    }).catch(error => {
      console.error(`${statusText}文章失败:`, error)
      ElMessage.error(`${statusText}文章失败`)
    })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  articleFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 准备提交的数据
      const formData = {
        title: articleForm.title,
        content: articleForm.content,
        summary: articleForm.summary,
        coverImage: articleForm.coverImage,
        status: articleForm.status === 'PUBLISHED'
      }
      
      if (dialogType.value === 'add') {
        // 添加文章 - 这里需要提供作者ID，可以从localStorage获取或者使用固定值
        const authorId = localStorage.getItem('userId') || 1
        addArticle(formData, Number(authorId), Number(articleForm.categoryId))
          .then(() => {
            ElMessage({
              type: 'success',
              message: '添加成功',
            })
            dialogVisible.value = false
            fetchArticleList()
          })
          .catch(error => {
            console.error('添加文章失败:', error)
            ElMessage.error('添加文章失败')
          })
      } else {
        // 更新文章
        updateArticle(Number(articleForm.id), {
          ...formData,
          category: {
            id: Number(articleForm.categoryId)
          }
        })
          .then(() => {
            ElMessage({
              type: 'success',
              message: '更新成功',
            })
            dialogVisible.value = false
            fetchArticleList()
          })
          .catch(error => {
            console.error('更新文章失败:', error)
            ElMessage.error('更新文章失败')
          })
      }
    }
  })
}

// 删除以下两个函数，不再需要
// 上传封面图片成功回调
// const handleCoverSuccess = (res: any, file: any) => {
//   articleForm.coverImage = res.data // 假设后端返回的数据格式为 {data: '图片URL'}
// }

// 上传前检查
// const beforeCoverUpload = (file: any) => {
//   const isJPG = file.type === 'image/jpeg'
//   const isPNG = file.type === 'image/png'
//   const isLt2M = file.size / 1024 / 1024 < 2

//   if (!isJPG && !isPNG) {
//     ElMessage.error('上传头像图片只能是 JPG 或 PNG 格式!')
//   }
//   if (!isLt2M) {
//     ElMessage.error('上传头像图片大小不能超过 2MB!')
//   }
//   return (isJPG || isPNG) && isLt2M
// }
</script>

<style scoped>
.article-list-container {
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