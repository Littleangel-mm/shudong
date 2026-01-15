<template>
  <div class="post-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>帖子管理</span>
          <el-button type="primary" @click="handleAdd">添加帖子</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
          </el-form-item>
          <el-form-item label="分区">
            <el-select v-model="searchForm.zoneId" placeholder="请选择分区" clearable>
              <el-option 
                v-for="item in zoneOptions" 
                :key="item.id" 
                :label="item.name" 
                :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="已发布" value="PUBLISHED"></el-option>
              <el-option label="待审核" value="PENDING"></el-option>
              <el-option label="已拒绝" value="REJECTED"></el-option>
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
        <el-table-column prop="zoneName" label="分区" width="120"></el-table-column>
        <el-table-column prop="username" label="发布者" width="120"></el-table-column>
        <el-table-column prop="content" label="内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" sortable></el-table-column>
        <el-table-column prop="commentCount" label="评论数" width="100" sortable></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button 
              size="small" 
              type="warning"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 'PUBLISHED' ? '下架' : '发布' }}
            </el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="handleReject(scope.row)"
            >
              拒绝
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
    
    <!-- 帖子表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加帖子' : '编辑帖子'"
      width="800px"
    >
      <el-form :model="postForm" :rules="rules" ref="postFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title"></el-input>
        </el-form-item>
        <el-form-item label="分区" prop="zoneId">
          <el-select v-model="postForm.zoneId" placeholder="请选择分区">
            <el-option 
              v-for="item in zoneOptions" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="postForm.content" type="textarea" :rows="10"></el-input>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            class="upload-demo"
            action="/api/upload"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            multiple
            :limit="5"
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
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="postForm.status">
            <el-radio label="PUBLISHED">发布</el-radio>
            <el-radio label="PENDING">待审核</el-radio>
            <el-radio label="REJECTED">拒绝</el-radio>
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

    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="图片预览">
      <img :src="previewUrl" alt="Preview Image" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPosts, getAllZones, deletePost, updatePost, addPost, setPostTop, setPostEssence } from '@/api/post'
import { formatDateTime } from '@/utils/dateUtils'

// 搜索表单
const searchForm = reactive({
  title: '',
  zoneId: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 分区选项
const zoneOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const postForm = reactive({
  id: '',
  title: '',
  zoneId: '',
  content: '',
  images: [],
  status: 'PENDING'
})
const postFormRef = ref()

// 图片预览
const previewVisible = ref(false)
const previewUrl = ref('')

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  zoneId: [
    { required: true, message: '请选择分区', trigger: 'change' }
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
  fetchPostList()
  fetchZoneOptions()
})

// 获取帖子列表
const fetchPostList = () => {
  loading.value = true
  // 构建查询参数
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    sortBy: 'createTime',
    direction: 'desc'
  }
  
  // 添加搜索条件
  if (searchForm.title) {
    params.title = searchForm.title
  }
  if (searchForm.zoneId) {
    params.zoneId = searchForm.zoneId
  }
  if (searchForm.status) {
    params.status = searchForm.status
  }
  
  // 调用API获取帖子列表
  getPosts(params).then(res => {
    // 处理返回的数据
    const { content, totalElements } = res
    tableData.value = content.map(item => {
      return {
        id: item.id,
        title: item.title,
        zoneId: item.zone?.id,
        zoneName: item.zone?.name,
        userId: item.user?.id,
        username: item.user?.username,
        content: item.content,
        images: item.images || [],
        viewCount: item.viewCount,
        commentCount: item.commentCount,
        status: item.status ? 'PUBLISHED' : 'REJECTED', // 根据后端返回的布尔值转换状态
        createTime: item.createTime
      }
    })
    total.value = totalElements
    loading.value = false
  }).catch(error => {
    console.error('获取帖子列表失败:', error)
    ElMessage.error('获取帖子列表失败')
    loading.value = false
  })
}

// 获取分区选项
const fetchZoneOptions = () => {
  // 调用API获取分区列表
  getAllZones().then(res => {
    zoneOptions.value = res.map(item => ({
      id: item.id,
      name: item.name
    }))
  }).catch(error => {
    console.error('获取分区列表失败:', error)
    ElMessage.error('获取分区列表失败')
  })
}

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'PUBLISHED':
      return 'success'
    case 'PENDING':
      return 'warning'
    case 'REJECTED':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'PUBLISHED':
      return '已发布'
    case 'PENDING':
      return '待审核'
    case 'REJECTED':
      return '已拒绝'
    default:
      return '未知'
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchPostList()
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
  fetchPostList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchPostList()
}

// 添加帖子
const handleAdd = () => {
  dialogType.value = 'add'
  postForm.id = ''
  postForm.title = ''
  postForm.zoneId = ''
  postForm.content = ''
  postForm.images = []
  postForm.status = 'PENDING'
  dialogVisible.value = true
}

// 编辑帖子
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  postForm.id = row.id
  postForm.title = row.title
  postForm.zoneId = row.zoneId
  postForm.content = row.content
  postForm.images = row.images || []
  postForm.status = row.status
  dialogVisible.value = true
}

// 删除帖子
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除帖子 "${row.title}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API删除帖子
    deletePost(row.id).then(() => {
      ElMessage({
        type: 'success',
        message: '删除成功',
      })
      fetchPostList()
    }).catch(error => {
      console.error('删除帖子失败:', error)
      ElMessage.error('删除帖子失败')
    })
  }).catch(() => {
    // 取消删除
  })
}

// 切换帖子状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'PUBLISHED' ? 'REJECTED' : 'PUBLISHED'
  const statusText = newStatus === 'PUBLISHED' ? '发布' : '下架'
  const newStatusBool = newStatus === 'PUBLISHED' // 转换为布尔值
  
  ElMessageBox.confirm(
    `确定要${statusText}帖子 "${row.title}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新帖子状态
    updatePost(row.id, { status: newStatusBool }).then(() => {
      ElMessage({
        type: 'success',
        message: `${statusText}成功`,
      })
      row.status = newStatus
    }).catch(error => {
      console.error('更新帖子状态失败:', error)
      ElMessage.error(`${statusText}失败`)
    })
  }).catch(() => {
    // 取消操作
  })
}

// 审核通过
const handleApprove = (row: any) => {
  ElMessageBox.confirm(
    `确定要通过帖子 "${row.title}" 的审核吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(() => {
    // 调用API更新帖子状态
    updatePost(row.id, { status: true }).then(() => {
      ElMessage({
        type: 'success',
        message: '审核通过成功',
      })
      row.status = 'PUBLISHED'
    }).catch(error => {
      console.error('审核通过失败:', error)
      ElMessage.error('审核通过失败')
    })
  }).catch(() => {
    // 取消操作
  })
}

// 审核拒绝
const handleReject = (row: any) => {
  ElMessageBox.confirm(
    `确定要拒绝帖子 "${row.title}" 的审核吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新帖子状态
    updatePost(row.id, { status: false }).then(() => {
      ElMessage({
        type: 'success',
        message: '审核拒绝成功',
      })
      row.status = 'REJECTED'
    }).catch(error => {
      console.error('审核拒绝失败:', error)
      ElMessage.error('审核拒绝失败')
    })
  }).catch(() => {
    // 取消操作
  })
}

// 图片上传相关
const handleRemove = (file: any, fileList: any) => {
  const index = postForm.images.indexOf(file.url)
  if (index !== -1) {
    postForm.images.splice(index, 1)
  }
}

const handlePreview = (file: any) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

const handleImageSuccess = (res: any, file: any) => {
  // 假设后端返回的数据格式为 {data: '图片URL'}
  postForm.images.push(res.data)
}

const beforeImageUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
  }
  return (isJPG || isPNG) && isLt2M
}

// 提交表单
const submitForm = () => {
  postFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // 准备提交的数据
      const postData = {
        title: postForm.title,
        content: postForm.content,
        images: postForm.images,
        status: postForm.status === 'PUBLISHED' // 转换为布尔值
      }
      
      if (dialogType.value === 'add') {
        // 添加帖子
        // 注意：这里需要提供userId和zoneId，可能需要从登录信息或其他地方获取
        const userId = localStorage.getItem('userId') || 1 // 默认用户ID
        addPost(postData, Number(userId), Number(postForm.zoneId)).then(() => {
          ElMessage({
            type: 'success',
            message: '添加成功',
          })
          dialogVisible.value = false
          fetchPostList()
        }).catch(error => {
          console.error('添加帖子失败:', error)
          ElMessage.error('添加帖子失败')
        })
      } else {
        // 更新帖子
        updatePost(Number(postForm.id), postData).then(() => {
          ElMessage({
            type: 'success',
            message: '更新成功',
          })
          dialogVisible.value = false
          fetchPostList()
        }).catch(error => {
          console.error('更新帖子失败:', error)
          ElMessage.error('更新帖子失败')
        })
      }
    }
  })
}
</script>

<style scoped>
.post-list-container {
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

.upload-demo {
  width: 100%;
}

/* 添加一些响应式样式 */
@media screen and (max-width: 768px) {
  .post-list-container .el-button {
    margin-bottom: 8px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .card-header .el-button {
    margin-top: 10px;
  }
}
</style>