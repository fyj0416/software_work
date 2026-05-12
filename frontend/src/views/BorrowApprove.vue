<template>
  <div class="borrow-approve-page">
    <el-card>
      <el-table :data="tableData">
        <el-table-column label="序号" width="80" type="index" :index="(i) => i + 1" />
        <el-table-column prop="deviceId" label="设备ID" width="100" />
        <el-table-column label="申请人" width="120">
          <template #default="{ row }">
            用户ID: {{ row.userId }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="借用用途" />
        <el-table-column prop="expectedReturnTime" label="预计归还时间" width="180" />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleApprove(row.id)">同意</el-button>
            <el-button size="small" type="danger" @click="handleReject(row.id)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="500px">
      <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingRecords, approveBorrow, rejectBorrow } from '@/api/borrow'

const tableData = ref([])
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRecordId = ref(null)

const loadData = async () => {
  const res = await getPendingRecords()
  tableData.value = res.data
}

const handleApprove = (id) => {
  ElMessageBox.confirm('确定同意该借用申请吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await approveBorrow(id)
    ElMessage.success('审核通过')
    loadData()
  })
}

const handleReject = (id) => {
  currentRecordId.value = id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  if (!rejectReason.value) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  await rejectBorrow(currentRecordId.value, rejectReason.value)
  ElMessage.success('已拒绝')
  rejectDialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
