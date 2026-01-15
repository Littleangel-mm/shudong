<template>
  <div class="banner-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>轮播图管理</span>
          <el-button type="primary" @click="handleAdd">添加轮播图</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.enabled" placeholder="请选择状态" clearable>
              <el-option label="启用" :value="true"></el-option>
              <el-option label="禁用" :value="false"></el-option>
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
        <el-table-column prop="title" label="标题" width="150"></el-table-column>
        <el-table-column prop="imageUrl" label="图片" width="120">
          <template #default="scope">
            <el-image 
              style="width: 100px; height: 50px" 
              :src="scope.row.imageUrl" 
              fit="cover"
              :preview-src-list="[scope.row.imageUrl]"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="linkUrl" label="链接" show-overflow-tooltip></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="sort" label="排序" width="80" sortable></el-table-column>
        <el-table-column prop="enabled" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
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
    
    <!-- 添加/编辑轮播图对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加轮播图' : '编辑轮播图'" 
      v-model="dialogVisible"
      width="500px"
    >
      <el-form :model="bannerForm" :rules="rules" ref="bannerFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="bannerForm.title" placeholder="请输入轮播图标题"></el-input>
        </el-form-item>
        <el-form-item label="图片" prop="imageUrl">
          <el-input v-model="bannerForm.imageUrl" placeholder="请输入图片链接地址"></el-input>
          <div class="el-upload__tip">请输入完整的图片URL地址，例如：https://example.com/image.jpg</div>
        </el-form-item>
        <!-- 移除链接输入框 -->
        <el-form-item label="描述" prop="description">
          <el-input v-model="bannerForm.description" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="bannerForm.sort" :min="0" :max="999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="enabled">
          <el-switch v-model="bannerForm.enabled"></el-switch>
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
import { getBanners, addBanner, updateBanner, deleteBanner, updateBannerStatus } from '@/api/banner'
import { formatDateTime } from '@/utils/dateUtils'

// 搜索表单
const searchForm = reactive({
  title: '',
  enabled: ''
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
const bannerForm = reactive({
  id: '',
  title: '',
  imageUrl: '',
  linkUrl: '',
  description: '',
  sort: 0,
  enabled: true
})
const bannerFormRef = ref()

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入轮播图标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  imageUrl: [
    { required: true, message: '请输入图片链接', trigger: 'blur' },
    { type: 'url', message: '请输入有效的URL地址', trigger: 'blur' }
  ],
  // 保留linkUrl的验证规则，但不在表单中显示
  linkUrl: [
    { max: 200, message: '链接长度不能超过 200 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述长度不能超过 200 个字符', trigger: 'blur' }
  ],
  sort: [
    { required: true, message: '请输入排序值', trigger: 'blur' }
  ]
}

// 生命周期钩子
onMounted(() => {
  fetchBannerList()
})

// 获取轮播图列表
const fetchBannerList = () => {
  loading.value = true
  // 调用真实API获取轮播图列表
  getBanners({
    page: currentPage.value - 1, // Spring Boot分页从0开始
    size: pageSize.value,
    title: searchForm.title || undefined,
    enabled: searchForm.enabled === '' ? undefined : searchForm.enabled,
    sortBy: 'sort',
    direction: 'asc'
  }).then(res => {
    tableData.value = res.content || []
    total.value = res.totalElements || 0
  }).catch(error => {
    console.error('获取轮播图列表失败:', error)
    ElMessage.error('获取轮播图列表失败')
  }).finally(() => {
    loading.value = false
  })
}

// 图片上传相关
// 以下两个函数可以删除，因为我们不再需要上传功能
// const handleImageSuccess = (response: any) => {
//   // 实际项目中，这里应该处理上传成功后的响应，获取图片URL
//   bannerForm.imageUrl = response.data.url || 'https://via.placeholder.com/800x400?text=New+Banner'
// }

// const beforeImageUpload = (file: File) => {
//   const isJPG = file.type === 'image/jpeg'
//   const isPNG = file.type === 'image/png'
//   const isLt2M = file.size / 1024 / 1024 < 2

//   if (!isJPG && !isPNG) {
//     ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
//     return false
//   }
//   if (!isLt2M) {
//     ElMessage.error('上传图片大小不能超过 2MB!')
//     return false
//   }
//   return true
// }

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchBannerList()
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
  fetchBannerList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchBannerList()
}

// 添加轮播图
const handleAdd = () => {
  dialogType.value = 'add'
  bannerForm.id = ''
  bannerForm.title = ''
  bannerForm.imageUrl = ''
  bannerForm.linkUrl = ''
  bannerForm.description = ''
  bannerForm.sort = 0
  bannerForm.enabled = true
  dialogVisible.value = true
}

// 编辑轮播图
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  bannerForm.id = row.id
  bannerForm.title = row.title
  bannerForm.imageUrl = row.imageUrl
  bannerForm.linkUrl = row.linkUrl
  bannerForm.description = row.description
  bannerForm.sort = row.sort
  bannerForm.enabled = row.enabled
  dialogVisible.value = true
}

// 删除轮播图
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除轮播图 "${row.title}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API删除轮播图
    deleteBanner(row.id).then(() => {
      ElMessage({
        type: 'success',
        message: '删除成功',
      })
      fetchBannerList()
    }).catch(error => {
      console.error('删除轮播图失败:', error)
      ElMessage.error('删除轮播图失败')
    })
  }).catch(() => {
    // 取消删除
  })
}

// 切换轮播图状态
const handleToggleStatus = (row: any) => {
  const newStatus = !row.enabled
  const statusText = newStatus ? '启用' : '禁用'
  
  ElMessageBox.confirm(
    `确定要${statusText}轮播图 "${row.title}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新轮播图状态
    updateBannerStatus(row.id, newStatus).then(() => {
      ElMessage({
        type: 'success',
        message: `${statusText}成功`,
      })
      row.enabled = newStatus
    }).catch(error => {
      console.error('更新轮播图状态失败:', error)
      ElMessage.error(`${statusText}失败`)
    })
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  bannerFormRef.value.validate((valid: boolean) => {
    if (valid) {
      const formData = {
        title: bannerForm.title,
        imageUrl: bannerForm.imageUrl,
        linkUrl: bannerForm.linkUrl,
        description: bannerForm.description,
        sort: bannerForm.sort,
        enabled: bannerForm.enabled
      }
      
      if (dialogType.value === 'add') {
        // 添加轮播图
        addBanner(formData).then(() => {
          ElMessage({
            type: 'success',
            message: '添加成功',
          })
          dialogVisible.value = false
          fetchBannerList()
        }).catch(error => {
          console.error('添加轮播图失败:', error)
          ElMessage.error('添加轮播图失败')
        })
      } else {
        // 更新轮播图
        updateBanner(bannerForm.id, formData).then(() => {
          ElMessage({
            type: 'success',
            message: '更新成功',
          })
          dialogVisible.value = false
          fetchBannerList()
        }).catch(error => {
          console.error('更新轮播图失败:', error)
          ElMessage.error('更新轮播图失败')
        })
      }
    }
  })
}
</script>

<style scoped>
.banner-list-container {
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

.banner-uploader {
  width: 300px;
}

.banner-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.banner-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.banner-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 300px;
  height: 150px;
  text-align: center;
  line-height: 150px;
}

.banner-image {
  width: 300px;
  height: 150px;
  display: block;
  object-fit: cover;
}
</style>