<template>
  <div class="profile-page">
    <el-card>
      <template #header><span>个人资料</span></template>

      <el-alert v-if="!profileComplete" title="请完善您的个人资料，方便企业查看您的简历" type="warning" show-icon style="margin-bottom: 20px;" />

      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" required>
              <el-input v-model="form.name" placeholder="真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.sex">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最高学历">
              <el-select v-model="form.highestEducation" placeholder="选择学历">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业院校"><el-input v-model="form.graduateSchool" /></el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业"><el-input v-model="form.major" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业时间"><el-date-picker v-model="form.graduateTime" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="专业技能">
          <el-input v-model="form.skills" type="textarea" :rows="3" placeholder="描述你的技能特长" />
        </el-form-item>

        <el-form-item label="证书资质">
          <el-input v-model="form.certificates" type="textarea" :rows="2" placeholder="如：CET-6、计算机二级等" />
        </el-form-item>

        <el-divider>求职意向</el-divider>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="期望岗位"><el-input v-model="form.expectedPosition" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="期望薪资"><el-input v-model="form.expectedSalary" placeholder="如：8000-12000" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="期望城市"><el-input v-model="form.expectedCity" /></el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="家庭住址">
          <el-input v-model="form.address" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saving">保存资料</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSeekerInfo, updateProfile } from '@/api/seeker'

const saving = ref(false)
const profileComplete = ref(true)

const form = reactive({
  name: '', sex: 1, phone: '', email: '', highestEducation: '', graduateSchool: '',
  major: '', graduateTime: '', skills: '', certificates: '',
  expectedPosition: '', expectedSalary: '', expectedCity: '', address: ''
})

onMounted(async () => {
  try {
    const res = await getSeekerInfo()
    const info = res.data
    if (info.person) {
      Object.assign(form, info.person)
      profileComplete.value = true
    } else {
      profileComplete.value = false
      form.phone = info.phone || ''
      form.email = info.email || ''
    }
  } catch (e) { /* ignore */ }
})

async function handleSave() {
  if (!form.name) {
    ElMessage.warning('请输入姓名')
    return
  }
  saving.value = true
  try {
    await updateProfile(form)
    ElMessage.success('保存成功')
    profileComplete.value = true
    // 更新本地用户信息
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    userInfo.name = form.name
    userInfo.profileComplete = true
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
  } catch (e) {
    ElMessage.error('保存失败')
  } finally { saving.value = false }
}
</script>
