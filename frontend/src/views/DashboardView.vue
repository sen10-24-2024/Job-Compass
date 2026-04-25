<template>
  <div>
    <h1 class="page-title">就业市场洞察</h1>

    <div class="card-grid">
      <el-card>
        <template #header>数据更新时间</template>
        <div>{{ updatedAt }}</div>
      </el-card>
      <el-card>
        <template #header>本周岗位总量</template>
        <div>{{ weeklyJobTotal }}</div>
      </el-card>
      <el-card>
        <template #header>热门技能 Top1</template>
        <div>{{ topSkill }}</div>
      </el-card>
    </div>

    <el-card style="margin-top: 16px;" v-loading="loading">
      <template #header>技能热度图</template>
      <div ref="chartRef" class="chart"></div>
    </el-card>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getJobTrend, getSalaryDistribution, getSkillsHeat } from '@/api/insight'

const chartRef = ref(null)
const updatedAt = ref('-')
const weeklyJobTotal = ref(0)
const topSkill = ref('-')
const loading = ref(false)
let chartInstance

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

const setChartOption = (xData = [], yData = []) => {
  if (!chartInstance) {
    return
  }
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: xData
    },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: yData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        }
      }
    ]
  })
}

const fetchInsights = async () => {
  loading.value = true
  try {
    const [skillsResponse, salaryResponse, trendResponse] = await Promise.all([
      getSkillsHeat({}),
      getSalaryDistribution({}),
      getJobTrend({ granularity: 'week' })
    ])
    const skillsData = skillsResponse?.data || {}
    const skillItems = Array.isArray(skillsData.items) ? skillsData.items : []
    const trendData = trendResponse?.data || {}
    const trendPoints = Array.isArray(trendData.points) ? trendData.points : []
    const salaryData = salaryResponse?.data || {}
    const salaryBuckets = Array.isArray(salaryData.buckets) ? salaryData.buckets : []

    updatedAt.value = formatDateTime(skillsData.updatedAt)
    topSkill.value = skillItems[0]?.skillName || '-'
    weeklyJobTotal.value = trendPoints.length
      ? Number(trendPoints[trendPoints.length - 1]?.count || 0)
      : Number(salaryBuckets.reduce((sum, item) => sum + Number(item?.count || 0), 0))

    setChartOption(
      skillItems.map(item => item.skillName || '-'),
      skillItems.map(item => Number(item.heatValue ?? item.count ?? 0))
    )
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
    setChartOption([], [])
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  chartInstance = echarts.init(chartRef.value)
  setChartOption()
  fetchInsights()
})

onBeforeUnmount(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<style scoped>
.chart {
  width: 100%;
  height: 320px;
}
</style>
