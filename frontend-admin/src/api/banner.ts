import request from './index'

// 轮播图列表接口参数类型
export interface BannerListParams {
  page?: number
  size?: number
  title?: string
  enabled?: boolean
  sortBy?: string
  direction?: string
}

// 轮播图对象类型
export interface Banner {
  id?: number
  title: string
  imageUrl: string
  linkUrl?: string
  description?: string
  sort?: number
  enabled?: boolean
  createTime?: string
  updateTime?: string
}

// 获取轮播图列表（分页）
export function getBanners(params: BannerListParams) {
  return request({
    url: '/api/admin/banners',
    method: 'get',
    params
  })
}

// 获取轮播图详情
export function getBannerDetail(id: number) {
  return request({
    url: `/api/admin/banners/${id}`,
    method: 'get'
  })
}

// 添加轮播图
export function addBanner(data: Banner) {
  return request({
    url: '/api/admin/banners',
    method: 'post',
    data
  })
}

// 更新轮播图
export function updateBanner(id: number, data: Banner) {
  return request({
    url: `/api/admin/banners/${id}`,
    method: 'put',
    data
  })
}

// 删除轮播图
export function deleteBanner(id: number) {
  return request({
    url: `/api/admin/banners/${id}`,
    method: 'delete'
  })
}

// 更新轮播图状态（启用/禁用）
export function updateBannerStatus(id: number, enabled: boolean) {
  return request({
    url: `/api/admin/banners/${id}/status`,
    method: 'put',
    params: { enabled }
  })
}

// 更新轮播图排序
export function updateBannerSort(id: number, sort: number) {
  return request({
    url: `/api/admin/banners/${id}/sort`,
    method: 'put',
    params: { sort }
  })
}

// 获取轮播图统计信息
export function getBannerStatistics() {
  return request({
    url: '/api/admin/banners/statistics',
    method: 'get'
  })
}