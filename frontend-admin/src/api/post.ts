import request from './index'

// 帖子列表接口参数类型
export interface PostListParams {
  page?: number
  size?: number
  title?: string
  zoneId?: number
  status?: string
  sortBy?: string
  direction?: string
}

// 帖子对象类型
export interface Post {
  id?: number
  title: string
  content: string
  zoneId?: number
  zone?: {
    id: number
    name: string
  }
  userId?: number
  user?: {
    id: number
    username: string
  }
  images?: string[]
  viewCount?: number
  likeCount?: number
  commentCount?: number
  isTop?: boolean
  isEssence?: boolean
  isAnonymous?: boolean
  status?: boolean | string
  createTime?: string
  updateTime?: string
}

// 获取帖子列表
export function getPosts(params: PostListParams) {
  return request({
    url: '/posts',
    method: 'get',
    params
  })
}

// 获取帖子详情
export function getPostDetail(id: number) {
  return request({
    url: `/posts/${id}`,
    method: 'get'
  })
}

// 添加帖子
export function addPost(data: Post, userId: number, zoneId: number) {
  return request({
    url: '/posts',
    method: 'post',
    data,
    params: {
      userId,
      zoneId
    }
  })
}

// 更新帖子
export function updatePost(id: number, data: Post) {
  return request({
    url: `/posts/${id}`,
    method: 'put',
    data
  })
}

// 删除帖子
export function deletePost(id: number) {
  return request({
    url: `/posts/${id}`,
    method: 'delete'
  })
}

// 设置帖子置顶状态
export function setPostTop(id: number, isTop: boolean) {
  return request({
    url: `/posts/${id}/top`,
    method: 'put',
    params: { isTop }
  })
}

// 设置帖子精华状态
export function setPostEssence(id: number, isEssence: boolean) {
  return request({
    url: `/posts/${id}/essence`,
    method: 'put',
    params: { isEssence }
  })
}

// 获取所有分区（用于下拉选择）
export function getAllZones() {
  return request({
    url: '/api/admin/zones/all',
    method: 'get'
  })
}

// 搜索帖子
export function searchPosts(keyword: string, params: PostListParams) {
  return request({
    url: '/posts/search',
    method: 'get',
    params: {
      ...params,
      keyword
    }
  })
}