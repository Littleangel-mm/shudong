import request from './index'

// 预约列表接口参数类型
export interface AppointmentListParams {
  page?: number
  size?: number
  status?: string
  sortBy?: string
  direction?: string
}

// 预约对象类型
export interface Appointment {
  id?: number
  student?: {
    id: number
    username: string
  }
  teacher?: {
    id: number
    username: string
  }
  appointmentTime: string
  duration: number
  description?: string
  status?: string
  cancelReason?: string
  createTime?: string
  updateTime?: string
}

// 获取预约列表
export function getAppointments(params: AppointmentListParams) {
  return request({
    url: '/api/admin/appointments',
    method: 'get',
    params
  })
}

// 获取预约详情
export function getAppointmentDetail(id: number) {
  return request({
    url: `/api/admin/appointments/${id}`,
    method: 'get'
  })
}

// 添加预约
export function addAppointment(data: Appointment, studentId: number, teacherId: number) {
  return request({
    url: '/api/admin/appointments',
    method: 'post',
    data,
    params: {
      studentId,
      teacherId
    }
  })
}

// 更新预约状态
export function updateAppointmentStatus(id: number, status: string, cancelReason?: string) {
  return request({
    url: `/api/admin/appointments/${id}/status`,
    method: 'put',
    params: { status, cancelReason }
  })
}

// 删除预约
export function deleteAppointment(id: number) {
  return request({
    url: `/api/admin/appointments/${id}`,
    method: 'delete'
  })
}

// 获取教师在指定时间范围内的预约
export function getTeacherSchedule(teacherId: number, start: string, end: string) {
  return request({
    url: `/api/admin/appointments/teacher/${teacherId}/schedule`,
    method: 'get',
    params: { start, end }
  })
}

// 获取预约统计信息
export function getAppointmentStatistics() {
  return request({
    url: '/api/admin/appointments/statistics',
    method: 'get'
  })
}