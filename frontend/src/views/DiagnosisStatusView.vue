<template>
  <div>
    <h1 class="page-title">诊断任务状态</h1>

    <el-card v-loading="loading">
      <p><strong>任务号：</strong>{{ route.params.taskNo }}</p>
      <p><strong>当前阶段：</strong>{{ stageText }}</p>
      <el-progress :percentage="progressPercent" />
      <el-alert
        v-if="canRetry && errorMessage"
        style="margin-top: 16px;"
        type="error"
        :title="errorMessage"
        show-icon
        :closable="false"
      />
      <el-alert
        v-if="isCanceled"
        style="margin-top: 16px;"
        type="warning"
        title="诊断任务已取消"
        show-icon
        :closable="false"
      />
      <div style="margin-top: 16px;">
        <el-space>
          <el-button type="primary" :disabled="!canViewReport" @click="goReport">查看诊断报告</el-button>
          <el-button v-if="isRunning" type="danger" plain @click="handleCancel">取消任务</el-button>
          <el-button v-if="canRetry" type="warning" @click="handleRetry">重试任务</el-button>
          <el-button v-if="isCanceled" @click="goToDiagnosisInput">重新诊断</el-button>
        </el-space>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { cancelTask, getTaskStatus, retryTask } from '@/api/diagnosis'

const route = useRoute()
const router = useRouter()
const status = ref('')
const progressPercent = ref(0)
const currentStage = ref('')
const errorMessage = ref('')
const reportId = ref(null)
const loading = ref(true)
const timer = ref(null)

const resolveErrorMessage = error => {
  const message = String(error?.message || '').toLowerCase()
  if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
    return '网络连接超时请检查网络后重试'
  }
  return error?.message || '请求失败，请稍后重试'
}

const isRunning = computed(() => ['PENDING', 'RUNNING', 'PROCESSING'].includes(status.value))
const canRetry = computed(() => ['FAILED', 'TIMEOUT'].includes(status.value))
const isCanceled = computed(() => ['CANCELED', 'CANCELLED'].includes(status.value))
const canViewReport = computed(() => status.value === 'SUCCESS' && Boolean(reportId.value))

const stageText = computed(() => {
  const mapping = {
    RESUME_PARSING: '正在解析您的简历文本...',
    JOB_ANALYSIS: '正在分析目标岗位的核心能力要求...',
    SKILL_MATCHING: '正在进行技能匹配度计算...',
    REPORT_GENERATING: '正在生成您的个性化诊断报告...',
    PROFILE_EXTRACT: '正在分析目标岗位的核心能力要求...',
    RESUME_SCORE: '正在进行技能匹配度计算...',
    REPORT_GEN: '正在生成您的个性化诊断报告...'
  }
  if (mapping[currentStage.value]) {
    return mapping[currentStage.value]
  }
  if (status.value === 'SUCCESS') return '诊断已完成'
  if (canRetry.value) return '诊断执行失败'
  if (isCanceled.value) return '任务已取消'
  return '处理中...'
})

const stopPolling = () => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
}

const pollStatus = async () => {
  const taskNo = route.params.taskNo
  if (!taskNo) return

  try {
    const response = await getTaskStatus(taskNo)
    const data = response?.data || {}

    status.value = data.status || ''
    currentStage.value = data.currentStage || ''
    progressPercent.value = Number(data.progressPercent ?? 0)
    errorMessage.value = data.errorMessage || ''
    reportId.value = data.reportId ?? null
    loading.value = false

    if (status.value === 'SUCCESS') {
      stopPolling()
      if (reportId.value) {
        router.replace(`/reports/${reportId.value}`)
      }
      return
    }

    if (canRetry.value || isCanceled.value) {
      stopPolling()
    }
  } catch (error) {
    stopPolling()
    loading.value = false
    ElMessage.error(resolveErrorMessage(error))
  }
}

const startPolling = async () => {
  stopPolling()
  loading.value = true
  await pollStatus()
  if (isRunning.value) {
    timer.value = setInterval(pollStatus, 2500)
  }
}

const handleCancel = async () => {
  try {
    await cancelTask(route.params.taskNo)
    ElMessage.info('已取消诊断任务')
    await pollStatus()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

const handleRetry = async () => {
  try {
    const response = await retryTask(route.params.taskNo)
    const newTaskNo = response?.data?.taskNo
    ElMessage.success('任务已重新提交')
    if (newTaskNo && newTaskNo !== route.params.taskNo) {
      await router.replace(`/diagnosis/${newTaskNo}/status`)
      return
    }
    status.value = 'PENDING'
    progressPercent.value = 0
    currentStage.value = ''
    errorMessage.value = ''
    reportId.value = null
    await startPolling()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

const goReport = () => {
  if (!reportId.value) {
    return
  }
  router.push(`/reports/${reportId.value}`)
}

const goToDiagnosisInput = () => {
  router.push('/diagnosis/new')
}

onMounted(() => {
  startPolling()
})

onBeforeUnmount(() => {
  stopPolling()
})

watch(
  () => route.params.taskNo,
  () => {
    status.value = ''
    progressPercent.value = 0
    currentStage.value = ''
    errorMessage.value = ''
    reportId.value = null
    startPolling()
  }
)
</script>
