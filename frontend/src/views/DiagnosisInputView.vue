<template>
  <div>
    <h1 class="page-title">AI 简历诊断</h1>

    <el-card>
      <el-form :model="form" label-position="top">
        <el-form-item label="目标职位ID（可选）">
          <el-input v-model="form.jobId" placeholder="例如：20001" />
        </el-form-item>
        <el-form-item label="目标 JD 文本（可选）">
          <el-input v-model="form.jdText" type="textarea" :rows="6" placeholder="若未选择平台职位，请粘贴目标 JD 文本" />
        </el-form-item>
        <el-form-item label="简历文本（必填）">
          <el-input v-model="form.resumeText" type="textarea" :rows="10" placeholder="请粘贴简历纯文本内容" />
        </el-form-item>
        <el-button type="primary" @click="submitDiagnosis">开始诊断</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createTask } from '@/api/diagnosis'

const route = useRoute()
const router = useRouter()

const form = reactive({
  jobId: '',
  jdText: '',
  resumeText: ''
})

const resolveErrorMessage = error => {
  const message = String(error?.message || '').toLowerCase()
  if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
    return '网络连接超时请检查网络后重试'
  }
  return error?.message || '请求失败，请稍后重试'
}

const submitDiagnosis = async () => {
  if (!form.resumeText || form.resumeText.length < 30) {
    ElMessage.warning('简历文本过短，请补充后再试')
    return
  }
  if (!form.jobId && !form.jdText) {
    ElMessage.warning('请至少提供目标职位ID或JD文本')
    return
  }

  try {
    const response = await createTask({
      jobId: form.jobId ? Number(form.jobId) : undefined,
      jdText: form.jdText || undefined,
      resumeText: form.resumeText,
      clientRequestId: `CLI_${Date.now()}`
    })
    const taskNo = response?.data?.taskNo
    if (!taskNo) {
      throw new Error('任务创建失败：未返回任务编号')
    }
    ElMessage.success('诊断任务已提交')
    router.push(`/diagnosis/${taskNo}/status`)
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

onMounted(() => {
  if (route.query.jobId) {
    form.jobId = String(route.query.jobId)
  }
})
</script>
