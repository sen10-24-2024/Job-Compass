<template>
  <div>
    <h1 class="page-title">职位数据中心</h1>

    <el-card>
      <el-form :inline="true" :model="filters">
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="Java / 后端 / 微服务" />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="filters.city" placeholder="请选择城市" style="width: 160px;">
            <el-option label="上海" value="上海" />
            <el-option label="杭州" value="杭州" />
            <el-option label="北京" value="北京" />
          </el-select>
        </el-form-item>
        <el-form-item label="经验">
          <el-select v-model="filters.experience" placeholder="经验要求" style="width: 160px;">
            <el-option label="0-1年" value="0-1年" />
            <el-option label="1-3年" value="1-3年" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px;">
      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="title" label="职位" min-width="180" />
        <el-table-column prop="company" label="公司" min-width="140" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="salary" label="薪资" width="140" />
        <el-table-column prop="updatedAt" label="更新时间" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row.id)">查看详情</el-button>
            <el-button
              link
              :type="row.isFavorited ? 'info' : 'success'"
              @click="toggleFavorite(row)"
            >
              {{ row.isFavorited ? '已收藏' : '收藏' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display: flex; justify-content: flex-end; margin-top: 16px;">
        <el-pagination
          layout="prev, pager, next, total"
          :total="total"
          :current-page="pageNo"
          :page-size="pageSize"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJobList } from '@/api/job'
import { addFavorite, getFavoriteList, removeFavorite } from '@/api/favorite'

const router = useRouter()

const filters = reactive({
  keyword: '',
  city: '',
  experience: ''
})

const rows = ref([])
const loading = ref(false)
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(20)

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
  if (Number.isNaN(date.getTime())) {
    return String(value)
  }
  const pad = num => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const fetchJobs = async () => {
  loading.value = true
  try {
    const response = await getJobList({
      keyword: filters.keyword || undefined,
      city: filters.city || undefined,
      experienceLevel: filters.experience || undefined,
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      sortBy: 'updatedAt',
      sortOrder: 'desc'
    })
    const data = response?.data || {}
    const list = Array.isArray(data.list) ? data.list : []
    rows.value = list.map(item => ({
      id: item.jobId ?? item.id,
      title: item.title || '',
      company: item.companyName || item.company || '',
      city: item.city || item.location || '',
      salary: item.salaryRange || item.salaryDesc || '',
      updatedAt: formatDateTime(item.updatedAt),
      isFavorited: Boolean(item.isFavorited)
    }))
    try {
      const favoriteResponse = await getFavoriteList({ pageNo: 1, pageSize: 200 })
      const favoriteIds = new Set(
        (Array.isArray(favoriteResponse?.data?.list) ? favoriteResponse.data.list : []).map(item => Number(item.jobId))
      )
      rows.value.forEach(item => {
        if (favoriteIds.has(Number(item.id))) {
          item.isFavorited = true
        }
      })
    } catch (error) {
      // ignore favorite list sync errors
    }
    total.value = Number(data.total || 0)
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pageNo.value = 1
  fetchJobs()
}

const handlePageChange = newPage => {
  pageNo.value = newPage
  fetchJobs()
}

const goDetail = jobId => {
  router.push(`/jobs/${jobId}`)
}

const toggleFavorite = async row => {
  if (!row?.id) {
    return
  }
  try {
    if (row.isFavorited) {
      await removeFavorite(row.id)
      row.isFavorited = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(row.id)
      row.isFavorited = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

onMounted(() => {
  fetchJobs()
})
</script>
