import request from './index'

// 心理医生列表接口参数类型
export interface PsychListParams {
  page?: number
  size?: number
  name?: string
  specialty?: string
  status?: string
  sortBy?: string
  direction?: string
}

// 心理医生对象类型
export interface PsychInfo {
  id: number
  userId?: number // 可选字段
  name: string
  title: string
  content: string
  coverImage: string // 添加图片链接字段
  status: boolean
  createTime?: string
  updateTime?: string
}

// 获取心理医生列表
export function getPsychList(params: PsychListParams) {
  return request({
    url: '/api/admin/teachers',
    method: 'get',
    params
  })
}

// 获取心理医生详情
export function getPsychDetail(id: number) {
  return request({
    url: `/api/admin/teachers/${id}`,
    method: 'get'
  })
}

// 添加心理医生
export function addPsych(data: PsychInfo) {
  return request({
    url: '/api/admin/teachers',
    method: 'post',
    data
  })
}

// 更新心理医生
export function updatePsych(id: number, data: PsychInfo) {
  return request({
    url: `/api/admin/teachers/${id}`,
    method: 'put',
    data
  })
}

// 删除心理医生
export function deletePsych(id: number) {
  return request({
    url: `/api/admin/teachers/${id}`,
    method: 'delete'
  })
}

// 切换心理医生状态（在职/离职）
export function togglePsychStatus(id: number, enabled: boolean) {
  return request({
    url: `/api/admin/teachers/${id}/status`,
    method: 'put',
    params: { enabled }
  })
}

// 获取可关联的用户列表（角色为teacher的用户）
export function getTeacherUsers() {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params: {
      role: 'TEACHER',
      enabled: true
    }
  })
}

