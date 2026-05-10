<template>
  <div>
    <h1 class="page-title">个人中心</h1>

    <el-card v-loading="loading" style="margin-bottom: 16px;">
      <template #header><span>基本资料</span></template>
      <el-form :model="form" label-width="120px">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" style="width: 280px;" />
        </el-form-item>
        <el-form-item label="职业阶段">
          <el-select v-model="form.careerStage" style="width: 220px;">
            <el-option label="未知" :value="0" />
            <el-option label="应届/0-1年" :value="1" />
            <el-option label="1-3年" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前城市">
          <el-input v-model="form.currentCity" style="width: 280px;" />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSaveProfile">保存资料</el-button>
      </el-form>
    </el-card>

    <el-card v-loading="prefLoading">
      <template #header><span>求职偏好</span></template>
      <el-form :model="pref" label-width="120px">
        <el-form-item label="偏好城市">
          <el-select
            v-model="pref.preferredCities"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入城市后回车添加"
            style="width: 360px;"
          />
        </el-form-item>
        <el-form-item label="偏好岗位类型">
          <el-select v-model="pref.preferredJobTypes" multiple style="width: 360px;">
            <el-option label="后端开发" value="BACKEND" />
            <el-option label="前端开发" value="FRONTEND" />
            <el-option label="算法/AI" value="ALGORITHM" />
            <el-option label="测试" value="TEST" />
            <el-option label="设计" value="DESIGN" />
            <el-option label="产品" value="PRODUCT" />
            <el-option label="运营" value="OPERATION" />
            <el-option label="数据" value="DATA" />
            <el-option label="其他" value="GENERAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="期望薪资（K）">
          <el-input-number v-model="pref.expectedSalaryMin" :min="0" :max="999" placeholder="最低" style="width: 130px;" />
          <span style="margin: 0 8px; color: #999;">—</span>
          <el-input-number v-model="pref.expectedSalaryMax" :min="0" :max="999" placeholder="最高" style="width: 130px;" />
        </el-form-item>
        <el-form-item label="偏好技能">
          <el-select
            v-model="pref.preferredSkills"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入技能后回车添加"
            style="width: 360px;"
          />
        </el-form-item>
        <el-button type="primary" :loading="prefSaving" @click="handleSavePref">保存偏好</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, getPreferences, updatePreferences } from '@/api/user'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const prefLoading = ref(false)
const prefSaving = ref(false)

const form = reactive({
  nickname: '',
  careerStage: 0,
  currentCity: ''
})

const pref = reactive({
  preferredCities: [],
  preferredJobTypes: [],
  expectedSalaryMin: undefined,
  expectedSalaryMax: undefined,
  preferredSkills: []
})

const resolveErrorMessage = error => error?.message || '请求失败，请稍后重试'

const fetchProfile = async () => {
  loading.value = true
  try {
    const response = await getProfile()
    const data = response?.data || {}
    form.nickname = data.nickname || ''
    form.careerStage = data.careerStage ?? 0
    form.currentCity = data.currentCity || ''
    userStore.setProfile({
      ...(userStore.profile || {}),
      nickname: data.nickname || userStore.profile?.nickname || '',
      userId: data.userId ?? userStore.profile?.userId
    })
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    loading.value = false
  }
}

const fetchPreferences = async () => {
  prefLoading.value = true
  try {
    const response = await getPreferences()
    const data = response?.data || {}
    pref.preferredCities = Array.isArray(data.preferredCities) ? data.preferredCities : []
    pref.preferredJobTypes = Array.isArray(data.preferredJobTypes) ? data.preferredJobTypes : []
    pref.expectedSalaryMin = data.expectedSalaryMin ?? undefined
    pref.expectedSalaryMax = data.expectedSalaryMax ?? undefined
    pref.preferredSkills = Array.isArray(data.preferredSkills) ? data.preferredSkills : []
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    prefLoading.value = false
  }
}

const handleSaveProfile = async () => {
  saving.value = true
  try {
    const response = await updateProfile({
      nickname: form.nickname || undefined,
      careerStage: form.careerStage,
      currentCity: form.currentCity || undefined
    })
    const data = response?.data || {}
    form.careerStage = data.careerStage ?? 0
    form.currentCity = data.currentCity || ''
    userStore.setProfile({
      ...(userStore.profile || {}),
      nickname: data.nickname || '',
      userId: data.userId ?? userStore.profile?.userId
    })
    ElMessage.success('资料更新成功')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    saving.value = false
  }
}

const handleSavePref = async () => {
  if (
    pref.expectedSalaryMin != null &&
    pref.expectedSalaryMax != null &&
    pref.expectedSalaryMin > pref.expectedSalaryMax
  ) {
    ElMessage.warning('最低薪资不能大于最高薪资')
    return
  }
  prefSaving.value = true
  try {
    const response = await updatePreferences({
      preferredCities: pref.preferredCities,
      preferredJobTypes: pref.preferredJobTypes,
      expectedSalaryMin: pref.expectedSalaryMin ?? null,
      expectedSalaryMax: pref.expectedSalaryMax ?? null,
      preferredSkills: pref.preferredSkills
    })
    const data = response?.data || {}
    pref.preferredCities = Array.isArray(data.preferredCities) ? data.preferredCities : []
    pref.preferredJobTypes = Array.isArray(data.preferredJobTypes) ? data.preferredJobTypes : []
    pref.expectedSalaryMin = data.expectedSalaryMin ?? undefined
    pref.expectedSalaryMax = data.expectedSalaryMax ?? undefined
    pref.preferredSkills = Array.isArray(data.preferredSkills) ? data.preferredSkills : []
    ElMessage.success('偏好更新成功')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    prefSaving.value = false
  }
}

onMounted(() => {
  fetchProfile()
  fetchPreferences()
})
</script>

