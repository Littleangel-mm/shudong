import axios from 'axios'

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
  description?: string
  student?: {
    id: number
    username: string
  }
  teacher?: {
    id: number
    username: string
  }
  studentName?: string
  teacherName?: string
  status?: string
  createTime?: string
  updateTime?: string
  closeTime?: string
}

// 咨询消息类型
export interface ConsultationMessage {
  id?: number
  content: string
  attachment?: string
  sender?: {
    id: number
    username: string
  }
  receiver?: {
    id: number
    username: string
  }
  senderName?: string
  receiverName?: string
  isRead?: boolean
  createTime?: string
}

// 获取学生的咨询列表
export function getStudentConsultations(studentId: number, params?: ConsultationListParams) {
  return axios.get(`/consultations/student/${studentId}`, { params })
}

// 获取咨询详情
export function getConsultationDetail(id: number) {
  return axios.get(`/consultations/${id}`)
}

// 创建新咨询
export function createConsultation(data: Consultation, studentId: number, teacherId: number) {
  return axios.post('/consultations', data, {
    params: {
      studentId,
      teacherId
    }
  })
}

// 获取咨询消息列表
export function getConsultationMessages(consultationId: number) {
  return axios.get(`/consultations/${consultationId}/messages`)
}

// 发送咨询消息
export function sendConsultationMessage(consultationId: number, message: ConsultationMessage, senderId: number) {
  return axios.post(`/consultations/${consultationId}/messages`, message, {
    params: {
      senderId
    }
  })
}

// 获取所有心理咨询师
export function getAllTeachers() {
  return axios.get('/psych-info/approved')
}