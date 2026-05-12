<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">设备管理系统</div>
      <el-menu :default-active="activeMenu" router class="menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        
        <el-menu-item index="/device-query">
          <el-icon><Search /></el-icon>
          <span>设备查询</span>
        </el-menu-item>
        
        <el-menu-item index="/my-records">
          <el-icon><Document /></el-icon>
          <span>我的记录</span>
        </el-menu-item>
        
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/devices">
            <el-icon><Box /></el-icon>
            <span>设备管理</span>
          </el-menu-item>
          
          <el-menu-item index="/borrow-approve">
            <el-icon><Check /></el-icon>
            <span>借用审核</span>
          </el-menu-item>
          
          <el-menu-item index="/borrow-return">
            <el-icon><RefreshLeft /></el-icon>
            <span>借用归还</span>
          </el-menu-item>
          
          <el-menu-item index="/maintenance">
            <el-icon><Tools /></el-icon>
            <span>维护记录</span>
          </el-menu-item>
          
          <el-menu-item index="/repair">
            <el-icon><Setting /></el-icon>
            <span>维修记录</span>
          </el-menu-item>
          
          <el-menu-item index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <span class="user-info">{{ userStore.user.realName }} ({{ roleText }})</span>
          <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

const roleText = computed(() => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleMap[userStore.user.role] || ''
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  })
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: #2c3e50;
  color: white;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 18px;
  font-weight: bold;
  color: white;
  background: #1a252f;
}

.menu {
  border: none;
  background: #2c3e50;
}

:deep(.el-menu-item) {
  color: #b8c7ce;
}

:deep(.el-menu-item:hover) {
  background: #1f2d3d !important;
  color: white;
}

:deep(.el-menu-item.is-active) {
  background: #409eff !important;
  color: white;
}

.header {
  background: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.page-title {
  font-size: 18px;
  font-weight: 500;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  color: #666;
}

.main-content {
  background: #f5f7fa;
  padding: 20px;
}
</style>
