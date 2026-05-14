import request from '@/utils/request'

// ============ 企业端 API ============

// 企业登录
export function companyLogin(data) {
  return request.post('/company/auth/login', data)
}

// 企业注册
export function companyRegister(data) {
  return request.post('/company/auth/register', data)
}

// 获取企业信息
export function getCompanyInfo() {
  return request.get('/company/auth/info')
}

// 获取企业发布的岗位列表
export function getCompanyJobs(params) {
  return request.get('/company/job/list', { params })
}

// 发布岗位
export function publishJob(data) {
  return request.post('/company/job/publish', data)
}

// 编辑岗位
export function updateJob(data) {
  return request.put('/company/job/update', data)
}

// 关闭岗位
export function closeJob(id) {
  return request.put(`/company/job/close/${id}`)
}

// 查看岗位申请列表
export function getJobApplications(jobId, params) {
  return request.get(`/company/job/applications/${jobId}`, { params })
}

// 处理申请
export function handleApplication(id, data) {
  return request.put(`/company/job/applications/handle/${id}`, data)
}

// 查看求职者简历
export function viewResume(personId) {
  return request.get(`/company/job/resume/${personId}`)
}
