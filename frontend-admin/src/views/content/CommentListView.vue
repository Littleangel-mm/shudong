<template>
  <div class="comment-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="内容">
            <el-input v-model="searchForm.content" placeholder="请输入评论内容" clearable></el-input>
          </el-form-item>
          <el-form-item label="来源类型">
            <el-select v-model="searchForm.sourceType" placeholder="请选择来源类型" clearable>
              <el-option label="文章" value="ARTICLE"></el-option>
              <el-option label="帖子" value="POST"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="正常" value="NORMAL"></el-option>
              <el-option label="已隐藏" value="HIDDEN"></el-option>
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
        <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="username" label="评论者" width="120"></el-table-column>
        <el-table-column prop="sourceType" label="来源类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.sourceType === 'ARTICLE' ? 'success' : 'warning'">
              {{ scope.row.sourceType === 'ARTICLE' ? '文章' : '帖子' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceTitle" label="来源标题" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="likeCount" label="点赞数" width="100" sortable></el-table-column>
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
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button 
              size="small" 
              :type="scope.row.status === 'NORMAL' ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 'NORMAL' ? '隐藏' : '显示' }}
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row)"
            >
              删除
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
    
    <!-- 评论详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="评论详情"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="评论ID">{{ currentComment.id }}</el-descriptions-item>
        <el-descriptions-item label="评论内容">{{ currentComment.content }}</el-descriptions-item>
        <el-descriptions-item label="评论者">{{ currentComment.username }}</el-descriptions-item>
        <el-descriptions-item label="来源类型">
          <el-tag :type="currentComment.sourceType === 'ARTICLE' ? 'success' : 'warning'">
            {{ currentComment.sourceType === 'ARTICLE' ? '文章' : '帖子' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="来源标题">
          <el-link type="primary" underline="never" @click="navigateToSource(currentComment)">
            {{ currentComment.sourceTitle }}
          </el-link>
        </el-descriptions-item>
        <el-descriptions-item label="点赞数">{{ currentComment.likeCount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentComment.status)">
            {{ getStatusText(currentComment.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentComment.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="设备信息">{{ currentComment.userAgent }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentComment.createTime) }}</el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button 
            :type="currentComment.status === 'NORMAL' ? 'warning' : 'success'"
            @click="handleToggleStatusInDialog"
          >
            {{ currentComment.status === 'NORMAL' ? '隐藏评论' : '显示评论' }}
          </el-button>
          <el-button 
            type="danger" 
            @click="handleDeleteInDialog"
          >
            删除评论
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { getComments, updateCommentStatus, deleteComment } from '@/api/comment'
import { formatDateTime } from '@/utils/dateUtils'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  content: '',
  sourceType: '',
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
const currentComment = reactive({
  id: '',
  content: '',
  userId: '',
  username: '',
  sourceId: '',
  sourceType: '',
  sourceTitle: '',
  likeCount: 0,
  status: '',
  ipAddress: '',
  userAgent: '',
  createTime: ''
})

// 生命周期钩子
onMounted(() => {
  fetchCommentList()
})

// 获取评论列表
const fetchCommentList = () => {
  loading.value = true
  
  const params = {
    page: currentPage.value - 1, // 后端分页从0开始
    size: pageSize.value,
    content: searchForm.content || undefined,
    sourceType: searchForm.sourceType || undefined,
    status: searchForm.status || undefined,
    sortBy: 'createTime',
    direction: 'desc'
  }
  
  getComments(params)
    .then(res => {
      // 处理返回的数据
      const { content, totalElements } = res
      
      // 转换数据格式
      tableData.value = content.map(item => {
        // 通过检查 article_id 和 post_id 字段来确定来源类型
        // 检查多种可能的字段名称
        const hasArticleId = item.article?.id || item.articleId || item.article_id;
        const hasPostId = item.post?.id || item.postId || item.post_id;
        
        // 确定来源类型和标题
        let sourceType = 'UNKNOWN';
        let sourceId = null;
        let sourceTitle = '未知';
        
        if (hasArticleId) {
          sourceType = 'ARTICLE';
          sourceId = hasArticleId;
          sourceTitle = item.article?.title || '文章-' + sourceId;
        } else if (hasPostId) {
          sourceType = 'POST';
          sourceId = hasPostId;
          sourceTitle = item.post?.title || '帖子-' + sourceId;
        }
        
        return {
          id: item.id,
          content: item.content,
          userId: item.user?.id,
          username: item.user?.username,
          sourceId: sourceId,
          sourceType: sourceType,
          sourceTitle: sourceTitle,
          likeCount: item.likeCount,
          status: item.isDeleted ? 'HIDDEN' : 'NORMAL',
          ipAddress: '未知', // 数据库中没有这个字段，设置默认值
          userAgent: '未知', // 数据库中没有这个字段，设置默认值
          createTime: item.createTime
        }
      })
      
      total.value = totalElements
    })
    .catch(error => {
      console.error('获取评论列表失败:', error)
      ElMessage.error('获取评论列表失败')
    })
    .finally(() => {
      loading.value = false
    })
}

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'NORMAL':
      return 'success'
    case 'HIDDEN':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'NORMAL':
      return '正常'
    case 'HIDDEN':
      return '已隐藏'
    default:
      return '未知'
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchCommentList()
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
  fetchCommentList()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchCommentList()
}

// 查看评论详情
const handleView = (row: any) => {
  Object.keys(currentComment).forEach(key => {
    if (key in row) {
      currentComment[key] = row[key]
    }
  })
  dialogVisible.value = true
}

// 切换评论状态
const handleToggleStatus = (row: any) => {
  const newStatus = row.status === 'NORMAL' ? 'HIDDEN' : 'NORMAL'
  const statusText = newStatus === 'NORMAL' ? '显示' : '隐藏'
  
  ElMessageBox.confirm(
    `确定要${statusText}该评论吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新评论状态
    updateCommentStatus(row.id, newStatus)
      .then(() => {
        ElMessage({
          type: 'success',
          message: `${statusText}成功`,
        })
        row.status = newStatus
      })
      .catch(error => {
        console.error(`${statusText}评论失败:`, error)
        ElMessage.error(`${statusText}失败`)
      })
  }).catch(() => {
    // 取消操作
  })
}

// 删除评论（物理删除）
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    '确定要删除该评论吗？这将从数据库中永久删除该评论！',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API物理删除评论
    deleteComment(row.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        // 刷新评论列表
        fetchCommentList()
      })
      .catch(error => {
        console.error('删除评论失败:', error)
        ElMessage.error('删除失败')
      })
  }).catch(() => {
    // 取消删除
  })
}

// 在对话框中切换状态
const handleToggleStatusInDialog = () => {
  const newStatus = currentComment.status === 'NORMAL' ? 'HIDDEN' : 'NORMAL'
  const statusText = newStatus === 'NORMAL' ? '显示' : '隐藏'
  
  ElMessageBox.confirm(
    `确定要${statusText}该评论吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API更新评论状态
    updateCommentStatus(currentComment.id, newStatus)
      .then(() => {
        ElMessage({
          type: 'success',
          message: `${statusText}成功`,
        })
        currentComment.status = newStatus
        
        // 更新表格中对应的数据
        const index = tableData.value.findIndex((item: any) => item.id === currentComment.id)
        if (index !== -1) {
          tableData.value[index].status = newStatus
        }
      })
      .catch(error => {
        console.error(`${statusText}评论失败:`, error)
        ElMessage.error(`${statusText}失败`)
      })
  }).catch(() => {
    // 取消操作
  })
}

// 在对话框中删除（物理删除）
const handleDeleteInDialog = () => {
  ElMessageBox.confirm(
    '确定要删除该评论吗？这将从数据库中永久删除该评论！',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用API物理删除评论
    deleteComment(currentComment.id)
      .then(() => {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
        
        // 关闭对话框
        dialogVisible.value = false
        
        // 刷新评论列表
        fetchCommentList()
      })
      .catch(error => {
        console.error('删除评论失败:', error)
        ElMessage.error('删除失败')
      })
  }).catch(() => {
    // 取消删除
  })
}

// 导航到评论来源
const navigateToSource = (comment: any) => {
  // 根据评论的来源类型和ID导航到对应的页面
  if (comment.sourceType === 'ARTICLE') {
    router.push(`/content/article/${comment.sourceId}`)
  } else {
    router.push(`/content/post/${comment.sourceId}`)
  }
}
</script>

<style scoped>
.comment-list-container {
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