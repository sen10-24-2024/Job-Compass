<template>
  <div>
    <h1 class="page-title">职位详情 #{{ route.params.jobId }}</h1>

    <el-card v-loading="loading">
      <template v-if="job">
        <p><strong>职位：</strong>{{ job.title || '-' }}</p>
        <p><strong>公司：</strong>{{ job.companyName || '-' }}</p>
        <p><strong>城市：</strong>{{ job.city || '-' }}</p>
        <p><strong>薪资：</strong>{{ job.salaryRange || '-' }}</p>
        <p><strong>来源：</strong>{{ job.sourcePlatform || '-' }}</p>
        <p><strong>抓取时间：</strong>{{ formatDateTime(job.fetchedAt) }}</p>
        <p><strong>技能标签：</strong>{{ (job.skillTags || []).join(' / ') || '-' }}</p>
        <p><strong>岗位要求：</strong>{{ job.requirementText || '暂无要求描述' }}</p>
        <el-space>
          <el-button type="primary" @click="goDiagnosis">作为目标岗位发起诊断</el-button>
          <el-button :type="isFavorited ? 'info' : 'success'" @click="toggleFavorite">
            {{ isFavorited ? '取消收藏' : '收藏职位' }}
          </el-button>
        </el-space>
      </template>
      <el-empty v-else description="暂无岗位详情数据" />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJobDetail } from '@/api/job'
import { addFavorite, getFavoriteList, removeFavorite } from '@/api/favorite'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const job = ref(null)
const isFavorited = ref(false)

const resolveErrorMessage = error => {
  const message = String(error?.message || '').toLowerCase()
  if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
    return '网络连接超时请检查网络后重试'
  }
  return error?.message || '请求失败，请稍后重试'
}

const formatDateTime = value => {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = num => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const fetchJobDetail = async () => {
  const jobId = route.params.jobId
  if (!jobId) {
    return
  }
  loading.value = true
  try {
    const response = await getJobDetail(jobId)
    job.value = response?.data || null
    isFavorited.value = Boolean(response?.data?.isFavorited)
    try {
      const favoriteResponse = await getFavoriteList({ pageNo: 1, pageSize: 100 })
      const favoriteList = Array.isArray(favoriteResponse?.data?.list) ? favoriteResponse.data.list : []
      const targetId = Number(job.value?.jobId || jobId)
      if (favoriteList.some(item => Number(item.jobId) === targetId)) {
        isFavorited.value = true
      }
    } catch (error) {
      // ignore favorite list load failure
    }
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
    job.value = null
  } finally {
    loading.value = false
  }
}

const goDiagnosis = () => {
  const jobId = job.value?.jobId || route.params.jobId
  router.push({ path: '/diagnosis/new', query: { jobId: String(jobId) } })
}

const toggleFavorite = async () => {
  const jobId = job.value?.jobId || route.params.jobId
  if (!jobId) {
    return
  }
  try {
    if (isFavorited.value) {
      await removeFavorite(jobId)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(jobId)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

onMounted(() => {
  fetchJobDetail()
})

watch(
  () => route.params.jobId,
  () => {
    fetchJobDetail()
  }
)
</script>
