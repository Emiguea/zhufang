<template>
  <div class="contract-container">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="合同编号">
          <el-input
            v-model="searchForm.contractNo"
            placeholder="请输入合同编号"
            clearable
            style="width: 180px"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待审批" :value="0"></el-option>
            <el-option label="已审批" :value="1"></el-option>
            <el-option label="履约中" :value="2"></el-option>
            <el-option label="续约中" :value="3"></el-option>
            <el-option label="退租申请" :value="4"></el-option>
            <el-option label="退租中" :value="5"></el-option>
            <el-option label="已退租" :value="6"></el-option>
            <el-option label="已拒绝" :value="7"></el-option>
            <el-option label="已取消" :value="8"></el-option>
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
        <el-table-column prop="contractNo" label="合同编号" width="160" fixed="left" />
        <el-table-column prop="apartmentName" label="公寓" width="180" />
        <el-table-column prop="roomNumber" label="房间号" width="80" align="center" />
        <el-table-column prop="username" label="租客" width="100" />
        <el-table-column prop="userPhone" label="联系电话" width="120" />
        <el-table-column prop="monthlyRent" label="月租金" width="120" align="center">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.monthlyRent }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deposit" label="押金" width="100" align="center">
          <template #default="{ row }">
            ¥{{ row.deposit }}
          </template>
        </el-table-column>
        <el-table-column label="租期" width="240">
          <template #default="{ row }">
            {{ row.startDate }} 至 {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button
              v-if="row.status === 2"
              type="text"
              size="small"
              @click="handleViewPayments(row)"
            >
              租金
            </el-button>
            <el-button
              v-if="row.status === 2"
              type="text"
              size="small"
              class="text-warning"
              @click="handleComplete(row)"
            >
              完成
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

    <el-dialog
      title="租约详情"
      :visible.sync="detailVisible"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="合同编号">{{ contractDetail.contractNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(contractDetail.status)" size="small">
            {{ getStatusText(contractDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="公寓">{{ contractDetail.apartmentName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ contractDetail.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="租客">{{ contractDetail.username }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ contractDetail.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="月租金">¥{{ contractDetail.monthlyRent }}</el-descriptions-item>
        <el-descriptions-item label="押金">¥{{ contractDetail.deposit }}</el-descriptions-item>
        <el-descriptions-item label="租期" :span="2">
          {{ contractDetail.startDate }} 至 {{ contractDetail.endDate }}
        </el-descriptions-item>
        <el-descriptions-item label="审批人" v-if="contractDetail.auditName">
          {{ contractDetail.auditName }}
        </el-descriptions-item>
        <el-descriptions-item label="审批时间" v-if="contractDetail.auditTime">
          {{ contractDetail.auditTime }}
        </el-descriptions-item>
        <el-descriptions-item label="合同内容" :span="2" v-if="contractDetail.contractContent">
          {{ contractDetail.contractContent }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog
      title="租金明细"
      :visible.sync="paymentVisible"
      width="800px"
    >
      <el-table :data="paymentList" v-loading="paymentLoading" border>
        <el-table-column prop="paymentNo" label="账单编号" width="160" />
        <el-table-column label="租期" width="220">
          <template #default="{ row }">
            {{ row.periodStart }} 至 {{ row.periodEnd }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="应付金额" width="120" align="center">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付金额" width="120" align="center">
          <template #default="{ row }">
            ¥{{ row.paidAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="120" />
        <el-table-column prop="paidTime" label="支付时间" width="180" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'" size="small">
              {{ row.status === 1 ? '已支付' : row.status === 2 ? '已逾期' : '待支付' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { getContractPage, getContractDetail, completeContract } from '@/api/lease'
import { getPaymentsByContract } from '@/api/payment'

export default {
  name: 'Contract',
  data() {
    return {
      loading: false,
      searchForm: {
        contractNo: '',
        status: null
      },
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      tableData: [],
      detailVisible: false,
      contractDetail: {},
      paymentVisible: false,
      paymentLoading: false,
      paymentList: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    getStatusText(status) {
      const map = {
        0: '待审批', 1: '已审批', 2: '履约中', 3: '续约中',
        4: '退租申请', 5: '退租中', 6: '已退租', 7: '已拒绝', 8: '已取消'
      }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = {
        0: 'warning', 1: 'primary', 2: 'success', 3: 'primary',
        4: 'warning', 5: 'warning', 6: 'info', 7: 'danger', 8: 'danger'
      }
      return map[status] || 'info'
    },
    async loadData() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getContractPage(params)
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
        contractNo: '',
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
    async handleView(row) {
      try {
        const res = await getContractDetail(row.id)
        this.contractDetail = res.data || {}
        this.detailVisible = true
      } catch (error) {
        console.error(error)
      }
    },
    async handleViewPayments(row) {
      this.paymentLoading = true
      try {
        const res = await getPaymentsByContract(row.id)
        this.paymentList = res.data || []
        this.paymentVisible = true
      } catch (error) {
        console.error(error)
      } finally {
        this.paymentLoading = false
      }
    },
    async handleComplete(row) {
      try {
        await this.$confirm('确定要标记该租约为已完成吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await completeContract(row.id)
        this.$message.success('操作成功')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.contract-container {
  .text-danger {
    color: #f56c6c;
    font-weight: bold;
  }

  .text-warning {
    color: #e6a23c;
  }
}
</style>