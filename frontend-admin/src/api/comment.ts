import request from './index'

// 评论列表接口参数类型
export interface CommentListParams {
  page?: number
  size?: number
  content?: string
  sourceType?: string
  status?: string
  sortBy?: string
  direction?: string
}

// 评论对象类型
export interface Comment {
  id?: number
  content: string
  userId?: number
  user?: {
    id: number
    username: string
  }
  articleId?: number
  article?: {
    id: number
    title: string
  }
  postId?: number
  post?: {
    id: number
    title: string
  }
  parentId?: number
  likeCount?: number
  isDeleted?: boolean
  createTime?: string
  updateTime?: string
}

// 获取评论列表
export function getComments(params: CommentListParams) {
  return request({
    url: '/api/admin/comments',  // 修改这里，移除/api前缀
    method: 'get',
    params
  })
}

// 获取评论详情
export function getCommentDetail(id: number) {
  return request({
    url: `/comments/${id}`,  // 修改这里
    method: 'get'
  })
}

// 删除评论（物理删除）
export function deleteComment(id: number) {
  return request({
    url: `/api/admin/comments/${id}`,  // 修改这里
    method: 'delete'
  })
}

// 逻辑删除评论（设置为已删除状态）
export function setCommentDeleted(id: number) {
  return request({
    url: `/api/admin/comments/${id}/status`,  // 修改这里，添加/api前缀
    method: 'put',
    params: { status: 'DELETED' }
  })
}

// 更新评论状态（显示/隐藏）
export function updateCommentStatus(id: number, status: string) {
  return request({
    url: `/api/admin/comments/${id}/status`,  // 修改这里，添加/api前缀
    method: 'put',
    params: { status }
  })
}

// 搜索评论
export function searchComments(params: CommentListParams) {
  return request({
    url: '/admin/comments/search',  // 修改这里
    method: 'get',
    params
  })
}