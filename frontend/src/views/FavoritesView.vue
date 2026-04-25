<template>
  <div>
    <h1 class="page-title">收藏职位</h1>
    <el-card>
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="title" label="职位" min-width="220" />
        <el-table-column prop="company" label="公司" min-width="140" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="createdAt" label="收藏时间" width="180" />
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
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getFavoriteList } from '@/api/favorite'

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
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = num => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const fetchFavorites = async () => {
  loading.value = true
  try {
    const response = await getFavoriteList({
      pageNo: pageNo.value,
      pageSize: pageSize.value
    })
    const data = response?.data || {}
    rows.value = (Array.isArray(data.list) ? data.list : []).map(item => ({
      title: item.title || '-',
      company: item.companyName || item.company || '-',
      city: item.city || item.location || '-',
      createdAt: formatDateTime(item.createdAt || item.favoritedAt)
    }))
    total.value = Number(data.total || 0)
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    loading.value = false
  }
}

const handlePageChange = newPage => {
  pageNo.value = newPage
  fetchFavorites()
}

onMounted(() => {
  fetchFavorites()
})
</script>
