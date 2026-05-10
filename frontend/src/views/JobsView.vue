<template>
  <div>
    <h1 class="page-title">职位数据中心</h1>

    <el-card>
      <el-form :inline="true" :model="filters">
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="Java / 后端 / 微服务" style="width: 180px;" />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="filters.city" placeholder="全部城市" clearable style="width: 140px;">
            <el-option v-for="c in metaCities" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位类型">
          <el-select v-model="filters.jobType" placeholder="全部类型" clearable style="width: 140px;">
            <el-option v-for="t in metaJobTypes" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="经验">
          <el-select v-model="filters.experience" placeholder="全部经验" clearable style="width: 130px;">
            <el-option v-for="e in metaExperienceLevels" :key="e" :label="e" :value="e" />
          </el-select>
        </el-form-item>
        <el-form-item label="薪资（K）">
          <el-input-number v-model="filters.salaryMin" :min="0" :max="999" placeholder="最低" controls-position="right" style="width: 100px;" />
          <span style="margin: 0 4px; color: #999;">—</span>
          <el-input-number v-model="filters.salaryMax" :min="0" :max="999" placeholder="最高" controls-position="right" style="width: 100px;" />
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="filters.sortBy" style="width: 130px;">
            <el-option label="更新时间" value="updatedAt" />
            <el-option label="薪资" value="salary" />
          </el-select>
          <el-select v-model="filters.sortOrder" style="width: 90px; margin-left: 4px;">
            <el-option label="降序" value="desc" />
            <el-option label="升序" value="asc" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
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
import { getJobList, getMetaEnums } from '@/api/job'
import { addFavorite, getFavoriteList, removeFavorite } from '@/api/favorite'

const router = useRouter()

const defaultFilters = () => ({
  keyword: '',
  city: '',
  jobType: '',
  experience: '',
  salaryMin: undefined,
  salaryMax: undefined,
  sortBy: 'updatedAt',
  sortOrder: 'desc'
})

const filters = reactive(defaultFilters())

const metaCities = ref([])
const metaJobTypes = ref([])
const metaExperienceLevels = ref([])

const rows = ref([])
const loading = ref(false)
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(20)

const resolveErrorMessage = error => error?.message || '请求失败，请稍后重试'

const formatDateTime = value => {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return String(value)
  }
  const pad = num => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const fetchMetaEnums = async () => {
  try {
    const response = await getMetaEnums()
    const data = response?.data || {}
    metaCities.value = Array.isArray(data.cities) ? data.cities : []
    metaJobTypes.value = Array.isArray(data.jobTypes) ? data.jobTypes : []
    metaExperienceLevels.value = Array.isArray(data.experienceLevels) ? data.experienceLevels : []
  } catch (error) {
    // 枚举加载失败不阻断主流程，选项为空时用户仍可手动输入关键词查询
  }
}

const fetchJobs = async () => {
  loading.value = true
  try {
    const salaryMinVal = filters.salaryMin != null ? filters.salaryMin * 1000 : undefined
    const salaryMaxVal = filters.salaryMax != null ? filters.salaryMax * 1000 : undefined
    const response = await getJobList({
      keyword: filters.keyword || undefined,
      city: filters.city || undefined,
      jobType: filters.jobType || undefined,
      experienceLevel: filters.experience || undefined,
      salaryMin: salaryMinVal,
      salaryMax: salaryMaxVal,
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      sortBy: filters.sortBy,
      sortOrder: filters.sortOrder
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
      const token = localStorage.getItem('job_compass_token')
      if (token) {
        const favoriteResponse = await getFavoriteList({ pageNo: 1, pageSize: 200 })
        const favoriteIds = new Set(
          (Array.isArray(favoriteResponse?.data?.list) ? favoriteResponse.data.list : []).map(item => Number(item.jobId))
        )
        rows.value.forEach(item => {
          if (favoriteIds.has(Number(item.id))) {
            item.isFavorited = true
          }
        })
      }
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

const handleReset = () => {
  Object.assign(filters, defaultFilters())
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
  fetchMetaEnums()
  fetchJobs()
})
</script>

