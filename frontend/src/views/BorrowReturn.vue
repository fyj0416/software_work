<template>
  <div class="borrow-return-page">
    <el-card>
      <div class="search-bar">
        <el-select v-model="searchStatus" placeholder="状态" style="width: 150px" clearable>
          <el-option label="已批准" value="APPROVED" />
          <el-option label="已归还" value="RETURNED" />
        </el-select>
        <el-button type="primary" @click="loadData">查询</el-button>
      </div>
      
      <el-table :data="tableData" style="margin-top: 20px">
        <el-table-column label="序号" width="80" type="index" :index="(i) => (pagination.current - 1) * pagination.size + i + 1" />
        <el-table-column prop="deviceId" label="设备ID" width="100" />
        <el-table-column prop="userId" label="借用人ID" width="120" />
        <el-table-column prop="borrowTime" label="借用时间" width="180" />
        <el-table-column prop="expectedReturnTime" label="预计归还" width="180" />
        <el-table-column prop="actualReturnTime" label="实际归还" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'APPROVED'" type="warning">使用中</el-tag>
            <el-tag v-else-if="row.status === 'RETURNED'" type="success">已归还</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="是否逾期" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isOverdue === 1" type="danger">逾期</el-tag>
            <el-tag v-else type="success">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'APPROVED'" size="small" type="primary" @click="handleReturn(row.id)">归还</el-button>
            <span v-else>-</span>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBorrowList, returnDevice } from '@/api/borrow'

const searchStatus = ref('APPROVED')

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])

const loadData = async () => {
  const res = await getBorrowList({
    current: pagination.current,
    size: pagination.size,
    status: searchStatus.value
  })
  tableData.value = res.data.records
  pagination.total = res.data.total
}

const handleReturn = (id) => {
  ElMessageBox.confirm('确定该设备已归还吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await returnDevice(id)
    ElMessage.success('归还成功')
    loadData()
  })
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
