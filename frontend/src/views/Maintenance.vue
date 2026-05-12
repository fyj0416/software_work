<template>
  <div class="maintenance-page">
    <el-card>
      <el-button type="primary" @click="handleAdd">添加维护记录</el-button>
      
      <el-table :data="tableData" style="margin-top: 20px">
        <el-table-column label="序号" width="80" type="index" :index="(i) => (pagination.current - 1) * pagination.size + i + 1" />
        <el-table-column prop="maintenanceTime" label="维护时间" width="180" />
        <el-table-column prop="maintenanceContent" label="维护内容" />
        <el-table-column prop="maintenancePerson" label="维护人员" width="120" />
        <el-table-column prop="nextMaintenanceDate" label="下次维护日期" width="140" />
        <el-table-column prop="cost" label="费用" width="100" />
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
    
    <el-dialog v-model="dialogVisible" title="添加维护记录" width="600px">
      <el-form :model="form" ref="formRef" label-width="120px">
        <el-form-item label="设备" required>
          <el-select v-model="form.deviceId" placeholder="选择设备" style="width: 100%">
            <el-option v-for="device in devices" :key="device.id" :label="device.name" :value="device.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维护时间" required>
          <el-date-picker v-model="form.maintenanceTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维护内容" required>
          <el-input v-model="form.maintenanceContent" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="维护人员" required>
          <el-input v-model="form.maintenancePerson" />
        </el-form-item>
        <el-form-item label="下次维护日期">
          <el-date-picker v-model="form.nextMaintenanceDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="费用">
          <el-input-number v-model="form.cost" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllDevices } from '@/api/device'
import request from '@/utils/request'

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const devices = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  deviceId: null,
  maintenanceTime: '',
  maintenanceContent: '',
  maintenancePerson: '',
  nextMaintenanceDate: '',
  cost: 0,
  remark: ''
})

const loadData = async () => {
  const res = await request.get('/maintenance', {
    params: {
      current: pagination.current,
      size: pagination.size
    }
  })
  tableData.value = res.data.records
  pagination.total = res.data.total
}

const loadDevices = async () => {
  const res = await getAllDevices()
  devices.value = res.data
}

const handleAdd = () => {
  Object.assign(form, {
    deviceId: null,
    maintenanceTime: '',
    maintenanceContent: '',
    maintenancePerson: '',
    nextMaintenanceDate: '',
    cost: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.deviceId || !form.maintenanceTime || !form.maintenanceContent || !form.maintenancePerson) {
    ElMessage.warning('请填写必填项')
    return
  }
  await request.post('/maintenance', form)
  ElMessage.success('添加成功')
  dialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
  loadDevices()
})
</script>
