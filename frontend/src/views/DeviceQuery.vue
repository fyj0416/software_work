<template>
  <div class="device-query-page">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchForm.name" placeholder="设备名称" style="width: 200px" clearable />
        <el-select v-model="searchForm.status" placeholder="状态" style="width: 150px" clearable>
          <el-option label="闲置" value="IDLE" />
          <el-option label="使用中" value="IN_USE" />
        </el-select>
        <el-button type="primary" @click="loadData">查询</el-button>
      </div>
      
      <el-table :data="tableData" style="margin-top: 20px">
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'IDLE'" type="success">闲置</el-tag>
            <el-tag v-else type="warning">使用中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleBorrow(row)" :disabled="row.status !== 'IDLE'">借用</el-button>
            <el-button size="small" @click="handleReserve(row)">预约</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        @current-change="loadData"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
    
    <el-dialog v-model="borrowDialogVisible" title="借用申请" width="500px">
      <el-form :model="borrowForm" ref="borrowFormRef" label-width="120px">
        <el-form-item label="设备名称">
          <el-input v-model="selectedDevice.name" disabled />
        </el-form-item>
        <el-form-item label="预计归还时间" required>
          <el-date-picker v-model="borrowForm.expectedReturnTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="借用用途" required>
          <el-input v-model="borrowForm.purpose" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBorrow">提交</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="reserveDialogVisible" title="预约设备" width="500px">
      <el-form :model="reserveForm" ref="reserveFormRef" label-width="120px">
        <el-form-item label="设备名称">
          <el-input v-model="selectedDevice.name" disabled />
        </el-form-item>
        <el-form-item label="预约时间段" required>
          <el-date-picker v-model="reserveTimeRange" type="datetimerange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预约用途" required>
          <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReserve">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDeviceList } from '@/api/device'
import { applyBorrow } from '@/api/borrow'
import request from '@/utils/request'

const searchForm = reactive({
  name: '',
  status: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const borrowDialogVisible = ref(false)
const reserveDialogVisible = ref(false)
const selectedDevice = ref({})
const borrowFormRef = ref()
const reserveFormRef = ref()
const reserveTimeRange = ref([])

const borrowForm = reactive({
  deviceId: null,
  expectedReturnTime: '',
  purpose: ''
})

const reserveForm = reactive({
  deviceId: null,
  startTime: '',
  endTime: '',
  purpose: ''
})

const loadData = async () => {
  const res = await getDeviceList({
    current: pagination.current,
    size: pagination.size,
    ...searchForm
  })
  tableData.value = res.data.records
  pagination.total = res.data.total
}

const handleBorrow = (row) => {
  selectedDevice.value = row
  borrowForm.deviceId = row.id
  borrowForm.expectedReturnTime = ''
  borrowForm.purpose = ''
  borrowDialogVisible.value = true
}

const submitBorrow = async () => {
  if (!borrowForm.expectedReturnTime || !borrowForm.purpose) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await applyBorrow(borrowForm)
  ElMessage.success('借用申请已提交，等待审核')
  borrowDialogVisible.value = false
}

const handleReserve = (row) => {
  selectedDevice.value = row
  reserveForm.deviceId = row.id
  reserveTimeRange.value = []
  reserveForm.purpose = ''
  reserveDialogVisible.value = true
}

const submitReserve = async () => {
  if (!reserveTimeRange.value.length || !reserveForm.purpose) {
    ElMessage.warning('请填写完整信息')
    return
  }
  reserveForm.startTime = reserveTimeRange.value[0]
  reserveForm.endTime = reserveTimeRange.value[1]
  await request.post('/reservations', reserveForm)
  ElMessage.success('预约成功')
  reserveDialogVisible.value = false
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
}
</style>
