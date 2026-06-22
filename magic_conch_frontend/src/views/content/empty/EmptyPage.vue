<template>
  <div class="user-management">
    <!-- 非 root 用户看到无权限提示 -->
    <div v-if="!isRoot" class="no-permission">
      <el-card shadow="hover">
        <p style="color: red; text-align: center; padding: 20px;">您没有查看用户管理的权限</p>
      </el-card>
    </div>

    <!-- 只有 root 用户才渲染这块 -->
    <el-card v-else class="user-card" shadow="hover">
      <div class="header">
        <span class="title">用户管理</span>
      </div>
      <el-table :data="userList" style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="username" label="用户名" width="180" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="role" label="角色" width="180">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ROLE_root' ? 'danger' : 'info'" disable-transitions>
              {{ row.role === 'ROLE_root' ? '超级管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button
                v-if="scope.row.role !== 'ROLE_root'"
                type="danger"
                size="small"
                @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>

</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

// 从 localStorage 中读取并解析用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
// 计算属性：用户是否为 root
const isRoot = computed(() => userInfo.role === 'ROLE_root')

const userList = ref([])
const loading = ref(false)

// 只有 root 才去拉用户列表
const fetchUsers = async () => {
  if (!isRoot.value) return         // 非 root 直接返回，不发请求
  loading.value = true
  try {
    const { data } = await axios.get('/api/admin/users')
    // 后端直接返回数组
    userList.value = Array.isArray(data) ? data : (Array.isArray(data.list) ? data.list : [])
  } catch (err: any) {
    ElMessage.error(`获取用户列表失败: ${err.response?.data?.message || err.message}`)
  } finally {
    loading.value = false
  }
}

const handleDelete = async (userId: number) => {
  if (!isRoot.value) return         // 双保险：非 root 禁止删除
  try {
    await axios.delete(`/api/admin/users/${userId}`)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch {
    ElMessage.error('删除失败')
  }
}

// 组件挂载后只调用 fetchUsers（内部会判断）
onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
}
.no-permission {
  max-width: 400px;
  margin: 50px auto;
}
.user-card .header {
  margin-bottom: 10px;
}
.title {
  font-size: 18px;
  font-weight: bold;
}
</style>


<style scoped>
.user-management {
  padding: 20px;
}
.no-permission {
  max-width: 400px;
  margin: 50px auto;
}
.user-card .header {
  margin-bottom: 10px;
}
.title {
  font-size: 18px;
  font-weight: bold;
}
</style>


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
  color: #409EFF;
}

.el-table {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.el-table th {
  background-color: #f4f7fc;
  color: #409EFF;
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
