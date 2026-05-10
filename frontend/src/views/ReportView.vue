<template>
  <div v-loading="loading">
    <h1 class="page-title">诊断报告 #{{ route.params.reportId }}</h1>

    <div class="card-grid">
      <el-card><template #header>综合匹配分</template><div>{{ scoreValue('overall') }}</div></el-card>
      <el-card><template #header>技能匹配分</template><div>{{ scoreValue('skill') }}</div></el-card>
      <el-card><template #header>经验匹配分</template><div>{{ scoreValue('experience') }}</div></el-card>
      <el-card><template #header>学历匹配分</template><div>{{ scoreValue('education') }}</div></el-card>
      <el-card><template #header>项目匹配分</template><div>{{ scoreValue('project') }}</div></el-card>
    </div>

    <el-card style="margin-top: 16px;">
      <template #header>证据链（JD 要求 - 简历证据 - 缺口说明）</template>
      <el-table :data="parsedEvidenceChain">
        <el-table-column prop="jdRequirement" label="JD 要求" min-width="220" />
        <el-table-column prop="resumeEvidence" label="简历证据" min-width="220" />
        <el-table-column prop="gapExplain" label="缺口说明" min-width="260" />
      </el-table>
    </el-card>

    <el-card style="margin-top: 16px;">
      <template #header>技能差距项</template>
      <el-space wrap>
        <el-tag
          v-for="(item, index) in parsedGapItems"
          :key="`${item.skillName || item.gapTitle || 'gap'}-${index}`"
          :type="gapTagType(item)"
        >
          {{ item.skillName || item.gapTitle || '待补齐项' }}
        </el-tag>
      </el-space>
    </el-card>

    <el-card style="margin-top: 16px;">
      <template #header>优化建议</template>
      <ol v-if="parsedRecommendations.length" style="margin: 0; padding-left: 18px;">
        <li v-for="(item, index) in parsedRecommendations" :key="`rec-${index}`" style="margin-bottom: 8px;">
          {{ recommendationText(item) }}
        </li>
      </ol>
      <div v-else>暂无优化建议</div>
    </el-card>

    <el-card style="margin-top: 16px;">
      <template #header>7 天行动计划</template>
      <el-table :data="actionPlan">
        <el-table-column prop="dayNo" label="天数" width="80" />
        <el-table-column prop="taskTitle" label="行动项" min-width="240" />
        <el-table-column label="优先级" width="120">
          <template #default="{ row }">
            {{ priorityText(row.priorityLevel) }}
          </template>
        </el-table-column>
        <el-table-column label="建议投入" width="140">
          <template #default="{ row }">
            {{ row.estimatedMinutes ? `${row.estimatedMinutes} 分钟` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="acceptanceCriteria" label="验收标准" min-width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="Number(row.status) === 2 ? 'success' : 'info'">
              {{ Number(row.status) === 2 ? '已完成' : '待完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="完成" width="100">
          <template #default="{ row }">
            <el-checkbox
              :model-value="Number(row.status) === 2"
              @change="checked => handleActionStatusChange(row, checked)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-card style="margin-top: 16px;">
      <template #header>面试反馈（可选）</template>
      <el-form :model="feedback" label-width="140px" style="max-width: 520px;">
        <el-form-item label="诊断前邀约数">
          <el-input-number v-model="feedback.beforeInviteCount" :min="0" :max="999" style="width: 160px;" />
        </el-form-item>
        <el-form-item label="诊断后邀约数">
          <el-input-number v-model="feedback.afterInviteCount" :min="0" :max="999" style="width: 160px;" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="feedback.feedbackNote"
            type="textarea"
            :rows="3"
            placeholder="可填写面试感受、改进效果等（选填）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="feedbackSubmitting" @click="handleSubmitFeedback">提交反馈</el-button>
          <span v-if="feedbackSubmitted" style="margin-left: 12px; color: #67c23a; font-size: 13px;">已提交</span>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActionPlan, getReportDetail, submitInterviewFeedback, updateActionItemStatus } from '@/api/diagnosis'

const route = useRoute()
const loading = ref(false)
const report = ref(null)
const actionPlan = ref([])

const resolveErrorMessage = error => error?.message || '请求失败，请稍后重试'

const feedback = reactive({
  beforeInviteCount: 0,
  afterInviteCount: 0,
  feedbackNote: ''
})
const feedbackSubmitting = ref(false)
const feedbackSubmitted = ref(false)

const normalizeList = value => {
  if (Array.isArray(value)) {
    return value
  }
  if (typeof value === 'string' && value.trim()) {
    try {
      const parsed = JSON.parse(value)
      return Array.isArray(parsed) ? parsed : []
    } catch (error) {
      return []
    }
  }
  return []
}

const parsedEvidenceChain = computed(() =>
  normalizeList(report.value?.evidenceChain ?? report.value?.evidenceChainJson).map(item => ({
    jdRequirement: item.jdRequirement || item.jd || '-',
    resumeEvidence: item.resumeEvidence || item.evidence || '-',
    gapExplain: item.gapExplain || item.gapDescription || '-'
  }))
)

const parsedGapItems = computed(() => normalizeList(report.value?.gapItems ?? report.value?.gapItemsJson))

const parsedRecommendations = computed(() =>
  normalizeList(report.value?.recommendations ?? report.value?.recommendationJson).length
    ? normalizeList(report.value?.recommendations ?? report.value?.recommendationJson)
    : normalizeList(report.value?.recommendationJson)
)

const scoreValue = key => {
  const value = report.value?.scores?.[key]
  if (value === undefined || value === null || value === '') {
    const legacyMap = {
      overall: 'overallScore',
      skill: 'skillScore',
      experience: 'experienceScore',
      education: 'educationScore',
      project: 'projectScore'
    }
    const fallback = report.value?.[legacyMap[key]]
    return fallback === undefined || fallback === null || fallback === '' ? '-' : fallback
  }
  return value
}

const priorityText = level => {
  const num = Number(level)
  if (num === 1) return '高'
  if (num === 2) return '中'
  if (num === 3) return '低'
  return '-'
}

const recommendationText = item => {
  if (typeof item === 'string') {
    return item
  }
  return item?.title
    ? `${item.title}${item.detail ? `：${item.detail}` : ''}`
    : item?.detail || item?.description || JSON.stringify(item)
}

const gapTagType = item => {
  const priority = Number(item?.priorityLevel || 0)
  if (priority === 1) return 'danger'
  if (priority === 2) return 'warning'
  return 'success'
}

const fetchReportData = async () => {
  loading.value = true
  try {
    const reportId = route.params.reportId
    const [reportResult, actionResult] = await Promise.allSettled([
      getReportDetail(reportId),
      getActionPlan(reportId)
    ])

    if (reportResult.status === 'fulfilled') {
      report.value = reportResult.value?.data || null
    } else {
      throw reportResult.reason
    }

    if (actionResult.status === 'fulfilled') {
      actionPlan.value = Array.isArray(actionResult.value?.data) ? actionResult.value.data : []
    } else {
      actionPlan.value = Array.isArray(report.value?.actionPlan) ? report.value.actionPlan : []
    }
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
    report.value = null
    actionPlan.value = []
  } finally {
    loading.value = false
  }
}

const handleActionStatusChange = async (row, checked) => {
  try {
    const response = await updateActionItemStatus({
      reportId: route.params.reportId,
      itemId: row.itemId ?? row.id,
      status: checked ? 2 : 0
    })
    const updated = response?.data
    if (!updated) {
      return
    }
    const target = actionPlan.value.find(item => (item.itemId ?? item.id) === (updated.itemId ?? updated.id))
    if (target) {
      target.status = updated.status
    }
    ElMessage.success('行动项状态已更新')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  }
}

const handleSubmitFeedback = async () => {
  feedbackSubmitting.value = true
  try {
    await submitInterviewFeedback({
      reportId: Number(route.params.reportId),
      beforeInviteCount: feedback.beforeInviteCount ?? 0,
      afterInviteCount: feedback.afterInviteCount ?? 0,
      feedbackNote: feedback.feedbackNote || undefined
    })
    feedbackSubmitted.value = true
    ElMessage.success('反馈已提交，感谢你的反馈')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error))
  } finally {
    feedbackSubmitting.value = false
  }
}

onMounted(() => {
  fetchReportData()
})
</script>
