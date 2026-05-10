<template>
  <div>
    <h1 class="page-title">诊断历史</h1>
    <el-card>
      <el-form :inline="true">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px;">
      <!-- 错误态 -->
      <div v-if="loadError" style="padding: 40px 0; text-align: center;">
        <p style="color: #f56c6c; font-size: 15px; margin: 0 0 6px;">加载失败：{{ loadError.message }}</p>
        <p v-if="loadError.requestId" style="color: #999; font-size: 12px; margin: 0 0 16px;">
          请求ID：{{ loadError.requestId }}
        </p>
        <el-button type="primary" @click="handleRetry">重新加载</el-button>
      </div>

      <!-- 正常态（含空数据） -->
      <template v-else>
        <el-table v-loading="loading" :data="rows">
          <el-table-column prop="reportId" label="报告ID" width="120" />
          <el-table-column prop="taskNo" label="任务号" min-width="200" />
          <el-table-column prop="overallScore" label="综合分" width="100" />
          <el-table-column prop="createdAt" label="时间" width="180" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button link type="primary" @click="goReport(row)">查看</el-button>
              <el-popconfirm
                title="确认删除该报告？删除后不可恢复。"
                confirm-button-text="确认删除"
                cancel-button-text="取消"
                @confirm="handleDelete(row)"
              >
                <template #reference>
                  <el-button link type="danger">删除</el-button>
                </template>
              </el-popconfirm>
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
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getReportList, deleteReport } from '@/api/diagnosis'

const router = useRouter()
const rows = ref([])
const loading = ref(false)
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(20)
const dateRange = ref([])
const loadError = ref(null)

const resolveError = error => ({
  message: error?.message || '请求失败，请稍后重试',
  requestId: error?.requestId || null
})

const formatDateTime = value => {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = num => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const fetchReports = async () => {
  loading.value = true
  loadError.value = null
  try {
    const [startDate, endDate] = Array.isArray(dateRange.value) ? dateRange.value : []
    const response = await getReportList({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      startDate: startDate || undefined,
      endDate: endDate || undefined
    })
    const data = response?.data || {}
    rows.value = (Array.isArray(data.list) ? data.list : []).map(item => ({
      reportId: item.reportId ?? item.id,
      taskNo: item.taskNo || '-',
      overallScore: item.overallScore ?? '-',
      createdAt: formatDateTime(item.createdAt || item.generatedAt)
    }))
    total.value = Number(data.total || 0)
  } catch (error) {
    loadError.value = resolveError(error)
    rows.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pageNo.value = 1
  fetchReports()
}

const handleRetry = () => {
  fetchReports()
}

const handlePageChange = newPage => {
  pageNo.value = newPage
  fetchReports()
}

const goReport = row => {
  if (!row?.reportId) return
  router.push(`/reports/${row.reportId}`)
}

const handleDelete = async row => {
  try {
    await deleteReport(row.reportId)
    ElMessage.success('报告已删除')
    // 若当前页删完了且不是第一页，回退一页
    if (rows.value.length === 1 && pageNo.value > 1) {
      pageNo.value -= 1
    }
    fetchReports()
  } catch (error) {
    ElMessage.error(error?.message || '删除失败，请稍后重试')
  }
}

onMounted(() => {
  fetchReports()
})
</script>

