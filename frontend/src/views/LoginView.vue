<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">职途罗盘 登录</h2>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" class="full" @click="onLogin">登录</el-button>
        <div class="register-link">
          没有账号？<el-link type="primary" @click="router.push('/register')">立即注册</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  phone: '',
  password: ''
})

const onLogin = async () => {
  if (!form.phone || !form.password) {
    ElMessage.warning('请输入手机号和密码')
    return
  }

  try {
    const success = await userStore.login({ phone: form.phone, password: form.password })
    if (success) {
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (error) {
    ElMessage.error(error?.message || '登录失败，请稍后重试')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #e8f3ff 0%, #f7fbff 60%, #ffffff 100%);
}

.login-card {
  width: min(420px, 90vw);
}

.title {
  margin: 0 0 18px;
  text-align: center;
}

.full {
  width: 100%;
}

.register-link {
  margin-top: 12px;
  text-align: center;
  font-size: 14px;
  color: #666;
}
</style>
