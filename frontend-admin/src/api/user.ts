// 如果文件不存在，创建这个文件
import request from './index'

// 用户列表接口参数类型
export interface UserListParams {
  page?: number
  size?: number
  username?: string
  role?: string
  enabled?: boolean
  sortBy?: string
  direction?: string
}

// 获取用户列表
export function getUsers(params: UserListParams) {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserDetail(id: number) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'get'
  })
}

// 添加用户
export function addUser(data: User) {
  return request({
    url: '/api/admin/users',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id: number, data: User) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id: number) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'delete'
  })
}

// 启用/禁用用户
export function toggleUserStatus(id: number, enabled: boolean) {
  return request({
    url: `/api/admin/users/${id}/status`,
    method: 'put',
    params: { enabled }
  })
}

// 获取学生用户列表
export function getStudentUsers() {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params: {
      role: 'STUDENT',
      enabled: true
    }
  })
}

export function logout() {
  return request({
    url: '/users/logout',
    method: 'post'
  })
}

// 修改密码
export function updatePassword(userId: number, oldPassword: string, newPassword: string) {
  return request({
    url: `/users/${userId}/password`,
    method: 'put',
    params: {
      oldPassword,
      newPassword
    }
  })
}