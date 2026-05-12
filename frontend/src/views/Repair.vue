<template>
  <div class="repair-page">
    <el-card>
      <el-button type="primary" @click="handleAdd">添加维修记录</el-button>
      
      <el-table :data="tableData" style="margin-top: 20px">
        <el-table-column label="序号" width="80" type="index" :index="(i) => (pagination.current - 1) * pagination.size + i + 1" />
        <el-table-column prop="faultDescription" label="故障描述" />
        <el-table-column prop="repairPlan" label="维修方案" />
        <el-table-column prop="repairResult" label="维修结果" />
        <el-table-column prop="repairPerson" label="维修人员" width="120" />
        <el-table-column prop="repairTime" label="维修时间" width="180" />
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
    
    <el-dialog v-model="dialogVisible" title="添加维修记录" width="600px">
      <el-form :model="form" ref="formRef" label-width="120px">
        <el-form-item label="设备" required>
          <el-select v-model="form.deviceId" placeholder="选择设备" style="width: 100%">
            <el-option v-for="device in devices" :key="device.id" :label="device.name" :value="device.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" required>
          <el-input v-model="form.faultDescription" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="维修方案">
          <el-input v-model="form.repairPlan" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="维修结果">
          <el-input v-model="form.repairResult" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="维修人员" required>
          <el-input v-model="form.repairPerson" />
        </el-form-item>
        <el-form-item label="维修时间" required>
          <el-date-picker v-model="form.repairTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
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
  faultDescription: '',
  repairPlan: '',
  repairResult: '',
  repairPerson: '',
  repairTime: '',
  cost: 0,
  remark: ''
})

const loadData = async () => {
  const res = await request.get('/repair', {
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
    faultDescription: '',
    repairPlan: '',
    repairResult: '',
    repairPerson: '',
    repairTime: '',
    cost: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.deviceId || !form.faultDescription || !form.repairPerson || !form.repairTime) {
    ElMessage.warning('请填写必填项')
    return
  }
  await request.post('/repair', form)
  ElMessage.success('添加成功')
  dialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
  loadDevices()
})
</script>
