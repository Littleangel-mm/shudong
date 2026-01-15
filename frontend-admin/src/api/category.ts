import request from './index'

// 分类列表接口参数类型
export interface CategoryListParams {
  page?: number
  size?: number
  name?: string
  status?: string
  sortBy?: string
  direction?: string
}

// 分类对象类型
export interface Category {
  id?: number
  name: string
  description?: string
  sort?: number
  enabled?: boolean
  status?: string // 前端状态表示，映射enabled字段
  createTime?: string
  updateTime?: string
}

// 获取分类列表（分页）
export function getCategories(params: CategoryListParams) {
  return request({
    url: '/api/admin/categories',
    method: 'get',
    params
  })
}

// 获取所有分类（不分页，用于下拉选择）
export function getAllCategories() {
  return request({
    url: '/api/admin/categories/all',
    method: 'get'
  })
}

// 获取分类详情
export function getCategoryDetail(id: number) {
  return request({
    url: `/api/admin/categories/${id}`,
    method: 'get'
  })
}

// 添加分类
export function addCategory(data: Category) {
  return request({
    url: '/api/admin/categories',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(id: number, data: Category) {
  return request({
    url: `/api/admin/categories/${id}`,
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id: number) {
  return request({
    url: `/api/admin/categories/${id}`,
    method: 'delete'
  })
}

// 更新分类状态（启用/禁用）
export function updateCategoryStatus(id: number, enabled: boolean) {
  return request({
    url: `/api/admin/categories/${id}/status`,
    method: 'put',
    params: { enabled }
  })
}

// 更新分类排序
export function updateCategorySort(id: number, sort: number) {
  return request({
    url: `/api/admin/categories/${id}/sort`,
    method: 'put',
    params: { sort }
  })
}

// 获取分类统计信息
export function getCategoryStatistics() {
  return request({
    url: '/api/admin/categories/statistics',
    method: 'get'
  })
}