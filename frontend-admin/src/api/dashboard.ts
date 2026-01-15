import request from './index'

// 获取用户统计信息
export function getUserStatistics() {
  return request({
    url: '/api/admin/users/statistics',
    method: 'get'
  })
}

// 获取文章统计信息
export function getArticleStatistics() {
  return request({
    url: '/api/admin/articles/statistics',
    method: 'get'
  })
}

// 获取帖子统计信息
export function getPostStatistics() {
  return request({
    url: '/api/admin/posts/statistics',
    method: 'get'
  })
}

// 获取评论统计信息
export function getCommentStatistics() {
  return request({
    url: '/api/admin/comments/statistics',
    method: 'get'
  })
}

// 获取咨询统计信息
export function getConsultationStatistics() {
  return request({
    url: '/api/admin/consultations/statistics',
    method: 'get'
  })
}

// 获取咨询师统计信息
export function getTeacherStatistics() {
  return request({
    url: '/api/admin/teachers/statistics',
    method: 'get'
  })
}

// 获取分类统计信息
export function getCategoryStatistics() {
  return request({
    url: '/api/admin/categories/statistics',
    method: 'get'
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

// 获取轮播图统计信息
export function getBannerStatistics() {
  return request({
    url: '/api/admin/banners/statistics',
    method: 'get'
  })
}

// 获取系统配置统计信息
export function getConfigStatistics() {
  return request({
    url: '/api/admin/system/configs/statistics',
    method: 'get'
  })
}

// 获取用户增长趋势数据
export function getUserGrowthTrend(period: string = 'month') {
  return request({
    url: '/api/admin/users/growth-trend',
    method: 'get',
    params: { period }
  })
}

// 获取内容分布数据
export function getContentDistribution() {
  return request({
    url: '/api/admin/dashboard/content-distribution',
    method: 'get'
  })
}

// 获取最近活动数据
export function getRecentActivities(limit: number = 5) {
  return request({
    url: '/api/admin/dashboard/recent-activities',
    method: 'get',
    params: { limit }
  })
}

// 获取仪表盘汇总数据
export function getDashboardSummary() {
  return request({
    url: '/api/admin/dashboard/summary',
    method: 'get'
  })
}