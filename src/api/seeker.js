import request from '@/utils/request'

// ============ 求职者端 API ============

// 求职者登录
export function seekerLogin(data) {
  return request.post('/seeker/auth/login', data)
}

// 求职者注册
export function seekerRegister(data) {
  return request.post('/seeker/auth/register', data)
}

// 获取当前用户信息
export function getSeekerInfo() {
  return request.get('/seeker/auth/info')
}

// 完善个人资料
export function updateProfile(data) {
  return request.post('/seeker/auth/profile', data)
}

// 浏览岗位列表
export function getJobList(params) {
  return request.get('/seeker/job/list', { params })
}

// 岗位详情
export function getJobDetail(id) {
  return request.get(`/seeker/job/detail/${id}`)
}

// 投递岗位
export function applyJob(data) {
  return request.post('/seeker/job/apply', data)
}

// 我的投递记录
export function getMyApplications(params) {
  return request.get('/seeker/job/my-applications', { params })
}

// 我的面试邀约
export function getMyInterviews() {
  return request.get('/seeker/job/my-interviews')
}

// 回应面试邀约
export function respondInterview(id, data) {
  return request.put(`/seeker/job/interview/respond/${id}`, data)
}
