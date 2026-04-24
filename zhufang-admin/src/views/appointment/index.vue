<template>
  <div class="appointment-container">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="公寓">
          <el-select
            v-model="searchForm.apartmentId"
            placeholder="请选择公寓"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="item in apartmentList"
              :key="item.id"
              :label="item.apartmentName"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="待确认" :value="0"></el-option>
            <el-option label="已确认" :value="1"></el-option>
            <el-option label="已完成" :value="2"></el-option>
            <el-option label="已取消" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <i class="el-icon-search"></i> 搜索
          </el-button>
          <el-button @click="handleReset">
            <i class="el-icon-refresh"></i> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-box">
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="apartmentName" label="公寓" width="180" />
        <el-table-column prop="roomNumber" label="房间号" width="80" align="center" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="120" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="appointmentTime" label="预约时间" width="120" />
        <el-table-column prop="remark" label="备注" min-width="150" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="text"
              size="small"
              class="text-success"
              @click="handleConfirm(row)"
            >
              确认
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="text"
              size="small"
              class="text-primary"
              @click="handleComplete(row)"
            >
              完成
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              type="text"
              size="small"
              class="text-danger"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-box">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
        >
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
import { getAppointmentPage, confirmAppointment, completeAppointment, cancelAppointment } from '@/api/appointment'
import { getApartmentList } from '@/api/apartment'

export default {
  name: 'Appointment',
  data() {
    return {
      loading: false,
      apartmentList: [],
      searchForm: {
        apartmentId: null,
        status: null
      },
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      tableData: []
    }
  },
  mounted() {
    this.loadApartmentList()
    this.loadData()
  },
  methods: {
    getStatusText(status) {
      const map = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }
      return map[status] || 'info'
    },
    async loadApartmentList() {
      try {
        const res = await getApartmentList()
        this.apartmentList = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    async loadData() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getAppointmentPage(params)
        this.tableData = res.data || []
        this.pagination.total = res.total || 0
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pagination.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        apartmentId: null,
        status: null
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.pageNum = val
      this.loadData()
    },
    async handleConfirm(row) {
      try {
        await this.$confirm('确定要确认该预约吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await confirmAppointment(row.id)
        this.$message.success('确认成功')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    },
    async handleComplete(row) {
      try {
        await this.$confirm('确定要标记该预约为已完成吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await completeAppointment(row.id)
        this.$message.success('操作成功')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    },
    async handleCancel(row) {
      try {
        const reason = await this.$prompt('请输入取消原因', '取消预约', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPattern: /.+/,
          inputErrorMessage: '请输入取消原因'
        })
        await cancelAppointment(row.id, reason.value)
        this.$message.success('已取消')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.appointment-container {
  .text-danger {
    color: #f56c6c;
  }

  .text-success {
    color: #67c23a;
  }

  .text-primary {
    color: #409eff;
  }
}
</style>