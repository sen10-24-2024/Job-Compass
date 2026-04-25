<template>
  <div>
    <h1 class="page-title">个人中心</h1>
    <el-card v-loading="loading">
      <el-form :model="form" label-width="120px">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="职业阶段">
          <el-select v-model="form.careerStage" style="width: 220px;">
            <el-option label="应届/0-1年" :value="1" />
            <el-option label="1-3年" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前城市">
          <el-input v-model="form.currentCity" />
        </el-form-item>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile } from '@/api/user'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()
const loading = ref(false)
const form = reactive({
  nickname: '',
  careerStage: 0,
  currentCity: ''
})

const resolveErrorMessage = error => {
  const message = String(error?.message || '').toLowerCase()
  if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
    return '网络连接超时请检查网络后重试'
  }
  return error?.message || '请求失败，请稍后重试'
}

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

const handleSave = async () => {
  loading.value = true
  try {
    const response = await updateProfile({
      nickname: form.nickname || undefined,
      careerStage: form.careerStage,
      currentCity: form.currentCity || undefined
    })
    const data = response?.data || {}
    form.nickname = data.nickname || ''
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
    loading.value = false
  }
}

onMounted(() => {
  fetchProfile()
})
</script>
