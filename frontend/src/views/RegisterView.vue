<template>
  <div class="register-page">
    <el-card class="register-card">
      <h2 class="title">职途罗盘 注册</h2>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="手机号" :error="errors.phone">
          <el-input v-model="form.phone" placeholder="请输入11位手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="昵称" :error="errors.nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="32" />
        </el-form-item>
        <el-form-item label="密码" :error="errors.password">
          <el-input v-model="form.password" type="password" show-password placeholder="8-64位密码" />
        </el-form-item>
        <el-form-item label="确认密码" :error="errors.confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
        </el-form-item>
        <el-form-item :error="errors.agreePolicy">
          <el-checkbox v-model="form.agreePolicy">我已阅读并同意用户协议</el-checkbox>
        </el-form-item>
        <el-button type="primary" class="full" :loading="loading" @click="onRegister">注册</el-button>
        <div class="login-link">
          已有账号？<el-link type="primary" @click="router.push('/login')">立即登录</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()
const loading = ref(false)

const form = reactive({
  phone: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  agreePolicy: false
})

const errors = reactive({
  phone: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  agreePolicy: ''
})

const PHONE_RE = /^1\d{10}$/

const validate = () => {
  errors.phone = ''
  errors.nickname = ''
  errors.password = ''
  errors.confirmPassword = ''
  errors.agreePolicy = ''

  let valid = true
  if (!PHONE_RE.test(form.phone)) {
    errors.phone = '请输入正确的11位手机号'
    valid = false
  }
  if (!form.nickname.trim()) {
    errors.nickname = '昵称不能为空'
    valid = false
  }
  if (form.password.length < 8 || form.password.length > 64) {
    errors.password = '密码长度须在8到64位之间'
    valid = false
  }
  if (form.password !== form.confirmPassword) {
    errors.confirmPassword = '两次输入的密码不一致'
    valid = false
  }
  if (!form.agreePolicy) {
    errors.agreePolicy = '请勾选同意用户协议'
    valid = false
  }
  return valid
}

const onRegister = async () => {
  if (!validate()) return
  loading.value = true
  try {
    await register({
      phone: form.phone,
      nickname: form.nickname.trim(),
      password: form.password,
      agreePolicy: true
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    const msg = error?.response?.data?.message || error?.message || '注册失败，请稍后重试'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #e8f3ff 0%, #f7fbff 60%, #ffffff 100%);
}

.register-card {
  width: min(420px, 90vw);
}

.title {
  margin: 0 0 18px;
  text-align: center;
}

.full {
  width: 100%;
}

.login-link {
  margin-top: 12px;
  text-align: center;
  font-size: 14px;
  color: #666;
}
</style>
