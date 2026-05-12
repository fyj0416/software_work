<template>
  <div class="devices-page">
    <el-card>
      <div class="toolbar">
        <div class="search-bar">
          <el-input v-model="searchForm.name" placeholder="设备名称" style="width: 200px" clearable />
          <el-input v-model="searchForm.model" placeholder="型号" style="width: 200px" clearable />
          <el-select v-model="searchForm.status" placeholder="状态" style="width: 150px" clearable>
            <el-option label="闲置" value="IDLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="已报废" value="SCRAPPED" />
          </el-select>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <div class="action-bar">
          <el-button type="primary" @click="handleAdd">新增设备</el-button>
          <el-button type="success" @click="handleExport">导出</el-button>
        </div>
      </div>
      
      <el-table :data="tableData" style="margin-top: 20px">
        <el-table-column label="序号" width="80" type="index" :index="(i) => (pagination.current - 1) * pagination.size + i + 1" />
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'IDLE'" type="success">闲置</el-tag>
            <el-tag v-else-if="row.status === 'IN_USE'" type="warning">使用中</el-tag>
            <el-tag v-else type="danger">已报废</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="purchaseDate" label="采购日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.specification" />
        </el-form-item>
        <el-form-item label="采购日期">
          <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="闲置" value="IDLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="已报废" value="SCRAPPED" />
          </el-select>
        </el-form-item>
        <el-form-item label="存放位置">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="维护周期(天)">
          <el-input-number v-model="form.maintenanceCycle" :min="1" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDeviceList, addDevice, updateDevice, deleteDevice } from '@/api/device'

const searchForm = reactive({
  name: '',
  model: '',
  status: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const isEdit = ref(false)

const form = reactive({
  id: null,
  name: '',
  model: '',
  specification: '',
  purchaseDate: '',
  status: 'IDLE',
  location: '',
  maintenanceCycle: 90,
  remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const loadData = async () => {
  const res = await getDeviceList({
    current: pagination.current,
    size: pagination.size,
    ...searchForm
  })
  tableData.value = res.data.records
  pagination.total = res.data.total
}

const resetSearch = () => {
  searchForm.name = ''
  searchForm.model = ''
  searchForm.status = ''
  pagination.current = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增设备'
  Object.assign(form, {
    id: null,
    name: '',
    model: '',
    specification: '',
    purchaseDate: '',
    status: 'IDLE',
    location: '',
    maintenanceCycle: 90,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑设备'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (isEdit.value) {
    await updateDevice(form.id, form)
    ElMessage.success('更新成功')
  } else {
    await addDevice(form)
    ElMessage.success('添加成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteDevice(id)
    ElMessage.success('删除成功')
    loadData()
  })
}

const handleExport = () => {
  window.open(`/api/devices/export?name=${searchForm.name}&model=${searchForm.model}&status=${searchForm.status}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  gap: 10px;
}

.action-bar {
  display: flex;
  gap: 10px;
}
</style>
