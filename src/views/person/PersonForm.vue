<template>
  <div class="page-container">
    <div class="card-container">
      <h3 style="margin-bottom: 20px;">{{ isEdit ? '编辑人员信息' : '新增人员信息' }}</h3>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 800px;">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="sex">
              <el-radio-group v-model="form.sex">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="家庭住址">
          <el-input v-model="form.address" placeholder="请输入家庭住址" />
        </el-form-item>

        <el-divider content-position="left">教育背景</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最高学历" prop="highestEducation">
              <el-select v-model="form.highestEducation" placeholder="请选择" style="width:100%">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业院校">
              <el-input v-model="form.graduateSchool" placeholder="请输入毕业院校" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="form.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业时间">
              <el-date-picker v-model="form.graduateTime" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">技能与就业意向</el-divider>
        <el-form-item label="专业技能">
          <el-input v-model="form.skills" type="textarea" :rows="3" placeholder="请输入专业技能" />
        </el-form-item>
        <el-form-item label="语言能力">
          <el-input v-model="form.languageAbility" placeholder="如：英语CET-6、日语N2" />
        </el-form-item>
        <el-form-item label="证书资质">
          <el-input v-model="form.certificates" placeholder="如：教师资格证、软件工程师" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望岗位">
              <el-input v-model="form.expectedPosition" placeholder="请输入期望岗位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪资">
              <el-input v-model="form.expectedSalary" placeholder="如：5000-8000" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望城市">
              <el-input v-model="form.expectedCity" placeholder="请输入期望工作城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到岗时间">
              <el-date-picker v-model="form.availableDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPersonDetail, addPerson, updatePerson } from '@/api/business'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '', sex: 1, idCard: '', birthDate: '', phone: '', email: '', address: '',
  highestEducation: '', graduateSchool: '', major: '', graduateTime: '',
  skills: '', languageAbility: '', certificates: '',
  expectedPosition: '', expectedSalary: '', expectedCity: '', availableDate: '',
  remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  sex: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  highestEducation: [{ required: true, message: '请选择学历', trigger: 'change' }]
}

onMounted(async () => {
  if (isEdit.value) {
    const res = await getPersonDetail(route.params.id)
    Object.assign(form, res.data)
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePerson(form)
      ElMessage.success('修改成功')
    } else {
      await addPerson(form)
      ElMessage.success('新增成功')
    }
    router.push('/person/list')
  } finally {
    submitting.value = false
  }
}
</script>
