<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { LockKeyhole, LogIn } from 'lucide-vue-next'
import { api } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: 'admin123'
})

async function submit() {
  loading.value = true
  try {
    const session = await api.login(form)
    auth.setSession(session)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-wrap">
    <div class="login-title">
      <div class="brand" style="justify-content: center; margin-bottom: 16px">
        <span class="brand-mark">选</span>
      </div>
      <h1>学生选课管理系统</h1>
      <p>数据库系统原理与实践课程设计</p>
    </div>

    <section class="panel">
      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" size="large" autocomplete="username">
            <template #prefix><LockKeyhole :size="16" /></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" size="large" type="password" show-password autocomplete="current-password" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="submit">
          <LogIn :size="16" />
          登录
        </el-button>
      </el-form>
    </section>

    <div class="muted" style="text-align: center">
      admin/admin123 · 202400101001/Sztu@101001 · 00001/Sztu@000001
    </div>
  </main>
</template>
