<template>
  <el-container class="layout-root">
    <el-aside width="220px" class="layout-aside">
      <div class="brand">职途罗盘</div>
      <el-menu :default-active="route.path" @select="handleSelect">
        <el-menu-item index="/">市场洞察</el-menu-item>
        <el-menu-item index="/jobs">职位中心</el-menu-item>
        <el-menu-item index="/diagnosis/new">AI 诊断</el-menu-item>
        <el-menu-item index="/favorites">收藏职位</el-menu-item>
        <el-menu-item index="/history">诊断历史</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div>{{ welcomeText }}</div>
        <el-button type="danger" plain @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const handleSelect = index => {
  router.push(index)
}

const welcomeText = computed(() => {
  const nickname = userStore.profile?.nickname
  return nickname ? `欢迎回来，${nickname}` : '欢迎使用职途罗盘'
})

const logout = async () => {
  await userStore.logout()
}
</script>

<style scoped>
.layout-root {
  min-height: 100vh;
}

.layout-aside {
  border-right: 1px solid #e5e7eb;
  background: #ffffff;
}

.brand {
  padding: 18px 16px;
  font-size: 18px;
  font-weight: 700;
  border-bottom: 1px solid #f0f2f5;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  border-bottom: 1px solid #eceff5;
}

.layout-main {
  padding: 20px;
}
</style>
