<template>
  <div class="user-management">
    <!-- 未登录提示 -->
    <el-alert
        v-if="!hasToken"
        type="warning"
        title="请先登录以查看聊天记录"
        show-icon
        style="margin-bottom: 20px;"
    />

    <!-- 聊天记录 -->
    <el-card class="user-card" shadow="hover" style="margin-bottom: 20px;">
      <div class="header">
        <span class="title">聊天记录</span>
      </div>
      <el-table
          :data="messages"
          style="width: 100%"
          height="300"
          v-loading="loading"
          stripe
      >
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="timestamp" label="时间">
          <template #default="{ row }">
            {{ formatTime(row.timestamp) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 个人信息 -->
    <el-card class="profile-card" shadow="hover">
      <div class="header">
        <span class="title">个人信息</span>
      </div>
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>

        <el-form-item label="新密码" prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="如需修改请输入新密码"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'

interface Message {
  content: string
  timestamp: string | number | Date
}
interface ProfileForm {
  username: string
  email: string
  password: string
}

const messages = ref<Message[]>([])
const loading = ref<boolean>(false)
const hasToken = ref<boolean>(!!localStorage.getItem('token'))

const formatTime = (time: string | number | Date) =>
    dayjs(time).format('YYYY-MM-DD HH:mm')

const loadMessages = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.warning('请先登录')
      return
    }

    const { data } = await axios.get<Message[]>('/api/chat/messages', {
      headers: {
        Authorization: `Bearer ${token}`,
        'Cache-Control': 'no-cache'
      },
      timeout: 10000
    })

    messages.value = [...data]
  } catch (error: unknown) {
    if (axios.isAxiosError(error)) {
      const status = error.response?.status
      const message = error.response?.data?.message || error.message

      console.error(`[${status}] 获取消息失败:`, message)

      switch (status) {
        case 401:
          localStorage.removeItem('token')
          hasToken.value = false
          ElMessage.error('登录已过期，请重新登录')
          break // ❌ 不跳转
        case 403:
          ElMessage.warning('没有查看消息的权限')
          break
        case 500:
          ElMessage.error('服务器错误，请稍后重试')
          break
        default:
          ElMessage.error(`获取消息失败: ${message}`)
      }
    } else {
      console.error('未知错误:', error)
      ElMessage.error('网络连接异常')
    }
  } finally {
    setTimeout(() => {
      loading.value = false
    }, 300)
  }
}

// 个人信息部分
const form = ref<ProfileForm>({ username: '', email: '', password: '' })
const formRef = ref<InstanceType<typeof import('element-plus')['ElForm']> | null>(null)
const rules = {
  username: [{ required: true, message: '用户名', trigger: 'blur' }],
  email: [{ required: true, message: '邮箱', trigger: 'blur' }]
}

const fetchUserInfo = async () => {
  try {
    const token = localStorage.getItem('token')
    const { data } = await axios.get<ProfileForm>('/api/user/profile', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    })
    form.value.username = data.username
    form.value.email = data.email
  } catch (error: any) {
    ElMessage.error(
        `获取用户信息失败: ${error.response?.data?.message || error.message}`
    )
  }
}

const handleSubmit = () => {
  formRef.value?.validate(async (valid: boolean) => {
    if (!valid) return
    try {
      await axios.put('/api/user/profile', {
        username: form.value.username,
        email: form.value.email,
        password: form.value.password || undefined
      })
      ElMessage.success('更新成功')
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      userInfo.username = form.value.username
      userInfo.email = form.value.email
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    } catch (error: any) {
      ElMessage.error(`更新失败: ${error.response?.data?.message || error.message}`)
    }
  })
}

onMounted(() => {
  loadMessages()
  fetchUserInfo()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
  background: #f7f9fc;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.user-card {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.title {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}
.el-table {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}
.el-table th {
  background-color: #f4f7fc;
  color: #409eff;
  font-weight: bold;
}
.el-button {
  margin-left: 10px;
}
.el-tag {
  font-size: 12px;
}
.el-table-column {
  text-align: center;
}
</style>
