import request from './index'

// 文章列表接口参数类型
export interface ArticleListParams {
  page?: number
  size?: number
  title?: string
  categoryId?: number
  status?: string
  sortBy?: string
  direction?: string
}

// 文章对象类型
export interface Article {
  id?: number
  title: string
  content: string
  summary?: string
  categoryId?: number
  category?: {
    id: number
    name: string
  }
  authorId?: number
  author?: {
    id: number
    username: string
  }
  coverImage?: string
  viewCount?: number
  likeCount?: number
  commentCount?: number
  status?: boolean | string
  createTime?: string
  updateTime?: string
  publishTime?: string
}

// 获取文章列表
export function getArticles(params: ArticleListParams) {
  return request({
    url: '/articles',
    method: 'get',
    params
  })
}

// 获取文章详情
export function getArticleDetail(id: number) {
  return request({
    url: `/articles/${id}`,
    method: 'get'
  })
}

// 添加文章
export function addArticle(data: Article, authorId: number, categoryId: number) {
  return request({
    url: '/articles',
    method: 'post',
    data,
    params: {
      authorId,
      categoryId
    }
  })
}

// 更新文章
export function updateArticle(id: number, data: Article) {
  return request({
    url: `/articles/${id}`,
    method: 'put',
    data
  })
}

// 删除文章
export function deleteArticle(id: number) {
  return request({
    url: `/articles/${id}`,
    method: 'delete'
  })
}

// 获取所有分类（用于下拉选择）
export function getAllCategories() {
  return request({
    url: '/api/admin/categories/all',
    method: 'get'
  })
}

// 搜索文章
export function searchArticles(keyword: string, params: ArticleListParams) {
  return request({
    url: '/articles/search',
    method: 'get',
    params: {
      ...params,
      keyword
    }
  })
}