import request from './index'

// 咨询列表接口参数类型
export interface ConsultationListParams {
  page?: number
  size?: number
  title?: string
  status?: string
  sortBy?: string
  direction?: string
}

// 咨询对象类型
export interface Consultation {
  id?: number
  title: string
  student?: {
    id: number
    username: string
  }
  teacher?: {
    id: number
    username: string
  }
  status?: string
  createTime?: string
  updateTime?: string
  closeTime?: string
}

// 获取咨询列表
export function getConsultations(params: ConsultationListParams) {
  return request({
    url: '/consultations',
    method: 'get',
    params
  })
}

// 获取咨询详情
export function getConsultationDetail(id: number) {
  return request({
    url: `/consultations/${id}`,
    method: 'get'
  })
}

// 添加咨询
export function addConsultation(data: Consultation, studentId: number, teacherId: number) {
  return request({
    url: '/consultations',
    method: 'post',
    data,
    params: {
      studentId,
      teacherId
    }
  })
}

// 更新咨询
export function updateConsultation(id: number, data: Consultation) {
  return request({
    url: `/consultations/${id}`,
    method: 'put',
    data
  })
}

// 删除咨询
export function deleteConsultation(id: number) {
  return request({
    url: `/consultations/${id}`,
    method: 'delete'
  })
}

// 关闭咨询
export function closeConsultation(id: number) {
  return request({
    url: `/consultations/${id}/close`,
    method: 'put'
  })
}

// 更新咨询状态
export function updateConsultationStatus(id: number, status: string) {
  return request({
    url: `/consultations/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 获取咨询消息列表
export function getConsultationMessages(consultationId: number) {
  return request({
    url: `/consultations/${consultationId}/messages`,
    method: 'get'
  })
}

// 获取咨询统计信息
export function getConsultationStatistics() {
  return request({
    url: '/consultations/statistics',
    method: 'get'
  })
}

// 获取所有咨询师（用于下拉选择）
export function getAllTeachers() {
  return request({
    url: '/psych-info/approved',
    method: 'get'
  })
}