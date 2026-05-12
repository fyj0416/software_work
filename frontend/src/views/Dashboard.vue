<template>
  <div class="dashboard">
    <div class="welcome-bar">
      <div class="welcome-text">
        <span class="greeting">{{ greeting }}，{{ userStore.user.realName }} 👋</span>
        <span class="sub">欢迎使用实验室设备管理系统</span>
      </div>
      <div class="current-time">{{ currentTime }}</div>
    </div>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff">
              <el-icon :size="30"><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ deviceStats.total || 0 }}</div>
              <div class="stat-label">设备总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon :size="30"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ deviceStats.idle || 0 }}</div>
              <div class="stat-label">闲置设备</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon :size="30"><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ deviceStats.inUse || 0 }}</div>
              <div class="stat-label">使用中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon :size="30"><WarningFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ deviceStats.scrapped || 0 }}</div>
              <div class="stat-label">已报废</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>设备状态分布</span>
          </template>
          <div ref="pieChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>借用统计</span>
          </template>
          <div class="borrow-stats">
            <div class="stat-item">
              <span>总借用次数：</span>
              <span class="value">{{ borrowStats.totalBorrows || 0 }}</span>
            </div>
            <div class="stat-item">
              <span>已归还次数：</span>
              <span class="value">{{ borrowStats.returnedCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <span>逾期次数：</span>
              <span class="value text-danger">{{ borrowStats.overdueCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <span>按时归还率：</span>
              <span class="value text-success">{{ borrowStats.returnRate?.toFixed(1) || 0 }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getDeviceStatistics } from '@/api/device'
import { getBorrowStatistics } from '@/api/borrow'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const deviceStats = ref({})
const borrowStats = ref({})
const pieChartRef = ref()
const currentTime = ref('')
let timer = null

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const updateTime = () => {
  const now = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  const weekMap = ['日', '一', '二', '三', '四', '五', '六']
  currentTime.value = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} 周${weekMap[now.getDay()]}  ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
}

const loadData = async () => {
  const [deviceRes, borrowRes] = await Promise.all([
    getDeviceStatistics(),
    getBorrowStatistics()
  ])
  deviceStats.value = deviceRes.data
  borrowStats.value = borrowRes.data
  initPieChart()
}

const initPieChart = () => {
  const chart = echarts.init(pieChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data: [
          { value: deviceStats.value.idle, name: '闲置', itemStyle: { color: '#67c23a' } },
          { value: deviceStats.value.inUse, name: '使用中', itemStyle: { color: '#e6a23c' } },
          { value: deviceStats.value.scrapped, name: '已报废', itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }
  chart.setOption(option)
}

onMounted(() => {
  loadData()
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped>
.welcome-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #1d6fa4 0%, #3a9bd5 100%);
  border-radius: 8px;
  padding: 20px 28px;
  margin-bottom: 20px;
  color: white;
}

.welcome-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.greeting {
  font-size: 22px;
  font-weight: 600;
}

.sub {
  font-size: 13px;
  opacity: 0.85;
}

.current-time {
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 1px;
  opacity: 0.95;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.borrow-stats {
  padding: 20px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 16px;
}

.stat-item:last-child {
  border-bottom: none;
}

.value {
  font-weight: bold;
  font-size: 18px;
}

.text-danger {
  color: #f56c6c;
}

.text-success {
  color: #67c23a;
}
</style>
