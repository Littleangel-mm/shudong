import axios from 'axios'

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

// 创建预约
export function createAppointment(data: Appointment, studentId: number, teacherId: number) {
  return axios.post('/appointments', data, {
    params: {
      studentId,
      teacherId
    }
  })
}

// 获取学生的预约列表
export function getStudentAppointments(studentId: number, params?: AppointmentListParams) {
  return axios.get(`/appointments/student/${studentId}`, { params })
}

// 获取预约详情
export function getAppointmentDetail(id: number) {
  return axios.get(`/appointments/${id}`)
}

// 取消预约
export function cancelAppointment(id: number, reason: string) {
  return axios.put(`/appointments/${id}/cancel`, null, {
    params: { reason }
  })
}