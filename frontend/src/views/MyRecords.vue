<template>
  <div class="my-records-page">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="借用记录" name="borrow">
        <el-table :data="borrowRecords">
          <el-table-column label="序号" width="80" type="index" :index="(i) => (borrowPagination.current - 1) * borrowPagination.size + i + 1" />
          <el-table-column prop="purpose" label="借用用途" />
          <el-table-column prop="borrowTime" label="借用时间" width="180" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="180" />
          <el-table-column prop="actualReturnTime" label="实际归还" width="180" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'PENDING'" type="info">待审核</el-tag>
              <el-tag v-else-if="row.status === 'APPROVED'" type="warning">使用中</el-tag>
              <el-tag v-else-if="row.status === 'REJECTED'" type="danger">已拒绝</el-tag>
              <el-tag v-else type="success">已归还</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="逾期" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isOverdue === 1" type="danger">是</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="rejectReason" label="拒绝原因" />
        </el-table>
        
        <el-pagination
          v-model:current-page="borrowPagination.current"
          v-model:page-size="borrowPagination.size"
          :total="borrowPagination.total"
          @current-change="loadBorrowRecords"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
        />
      </el-tab-pane>
      
      <el-tab-pane label="预约记录" name="reservation">
        <el-table :data="reservations">
          <el-table-column label="序号" width="80" type="index" />
          <el-table-column prop="startTime" label="开始时间" width="180" />
          <el-table-column prop="endTime" label="结束时间" width="180" />
          <el-table-column prop="purpose" label="预约用途" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'ACTIVE'" type="success">有效</el-tag>
              <el-tag v-else-if="row.status === 'CANCELLED'" type="info">已取消</el-tag>
              <el-tag v-else type="warning">已完成</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="row.status === 'ACTIVE'" size="small" type="danger" @click="handleCancelReservation(row.id)">取消</el-button>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyRecords } from '@/api/borrow'
import request from '@/utils/request'

const activeTab = ref('borrow')
const borrowRecords = ref([])
const reservations = ref([])

const borrowPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadBorrowRecords = async () => {
  const res = await getMyRecords({
    current: borrowPagination.current,
    size: borrowPagination.size
  })
  borrowRecords.value = res.data.records
  borrowPagination.total = res.data.total
}

const loadReservations = async () => {
  const res = await request.get('/reservations/my-reservations')
  reservations.value = res.data
}

const handleCancelReservation = (id) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await request.post(`/reservations/${id}/cancel`)
    ElMessage.success('取消成功')
    loadReservations()
  })
}

onMounted(() => {
  loadBorrowRecords()
  loadReservations()
})
</script>
