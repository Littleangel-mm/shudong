import request from './index'

// 分区列表接口参数类型
export interface ZoneListParams {
  page?: number
  size?: number
  name?: string
  status?: string
  sortBy?: string
  direction?: string
}

// 分区对象类型
export interface Zone {
  id?: number
  name: string
  description?: string
  icon?: string
  coverImage?: string
  rules?: string
  needApproval?: boolean
  sort?: number
  enabled?: boolean
  status?: string // 前端状态表示，映射enabled字段
  createTime?: string
  updateTime?: string
}

// 获取分区列表（分页）
export function getZones(params: ZoneListParams) {
  return request({
    url: '/api/admin/zones',
    method: 'get',
    params
  })
}

// 获取所有分区（不分页，用于下拉选择）
export function getAllZones() {
  return request({
    url: '/api/admin/zones/all',
    method: 'get'
  })
}

// 获取分区详情
export function getZoneDetail(id: number) {
  return request({
    url: `/api/admin/zones/${id}`,
    method: 'get'
  })
}

// 添加分区
export function addZone(data: Zone) {
  return request({
    url: '/api/admin/zones',
    method: 'post',
    data
  })
}

// 更新分区
export function updateZone(id: number, data: Zone) {
  return request({
    url: `/api/admin/zones/${id}`,
    method: 'put',
    data
  })
}

// 删除分区
export function deleteZone(id: number) {
  return request({
    url: `/api/admin/zones/${id}`,
    method: 'delete'
  })
}

// 更新分区状态（启用/禁用）
export function updateZoneStatus(id: number, enabled: boolean) {
  return request({
    url: `/api/admin/zones/${id}/status`,
    method: 'put',
    params: { enabled }
  })
}

// 更新分区排序
export function updateZoneSort(id: number, sort: number) {
  return request({
    url: `/api/admin/zones/${id}/sort`,
    method: 'put',
    params: { sort }
  })
}

// 获取分区统计信息
export function getZoneStatistics() {
  return request({
    url: '/api/admin/zones/statistics',
    method: 'get'
  })
}

// 获取分区帖子统计
export function getZonePostStatistics() {
  return request({
    url: '/api/admin/zones/post-statistics',
    method: 'get'
  })
}