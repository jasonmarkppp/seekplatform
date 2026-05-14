import request from '@/utils/request'

// 人员列表
export function getPersonList(params) {
  return request.get('/person/list', { params })
}

// 人员详情
export function getPersonDetail(id) {
  return request.get(`/person/${id}`)
}

// 新增人员
export function addPerson(data) {
  return request.post('/person', data)
}

// 修改人员
export function updatePerson(data) {
  return request.put('/person', data)
}

// 删除人员
export function deletePerson(id) {
  return request.delete(`/person/${id}`)
}

// 批量删除
export function batchDeletePerson(ids) {
  return request.delete('/person/batch', { data: ids })
}

// 更新就业状态
export function updatePersonStatus(id, status) {
  return request.put(`/person/status/${id}`, null, { params: { employmentStatus: status } })
}

// 就业记录列表
export function getEmploymentRecords(params) {
  return request.get('/employment/record/list', { params })
}

// 新增就业记录
export function addEmploymentRecord(data) {
  return request.post('/employment/record', data)
}

// 跟踪记录列表
export function getFollowRecords(params) {
  return request.get('/employment/follow/list', { params })
}

// 新增跟踪记录
export function addFollowRecord(data) {
  return request.post('/employment/follow', data)
}

// 岗位列表
export function getJobList(params) {
  return request.get('/job/list', { params })
}

// 新增岗位
export function addJob(data) {
  return request.post('/job', data)
}

// 修改岗位
export function updateJob(data) {
  return request.put('/job', data)
}

// 删除岗位
export function deleteJob(id) {
  return request.delete(`/job/${id}`)
}

// 岗位推荐列表
export function getRecommendList(params) {
  return request.get('/job/recommend/list', { params })
}

// 新增推荐
export function addRecommend(data) {
  return request.post('/job/recommend', data)
}

// 统计-概况
export function getOverview() {
  return request.get('/statistics/overview')
}

// 统计-学历分布
export function getEducationStats() {
  return request.get('/statistics/education')
}

// 统计-专业分布
export function getMajorStats() {
  return request.get('/statistics/major')
}

// 统计-状态分布
export function getStatusStats() {
  return request.get('/statistics/status')
}

// 统计-就业趋势
export function getTrendStats() {
  return request.get('/statistics/trend')
}
