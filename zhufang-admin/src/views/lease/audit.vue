<template>
  <div class="audit-container">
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
            <el-option label="退租申请" :value="4"></el-option>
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
        <el-table-column label="租期" width="240">
          <template #default="{ row }">
            {{ row.startDate }} 至 {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 4"
              type="text"
              size="small"
              class="text-success"
              @click="handleApprove(row)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 4"
              type="text"
              size="small"
              class="text-danger"
              @click="handleReject(row)"
            >
              拒绝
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
      title="审批"
      :visible.sync="auditVisible"
      width="450px"
    >
      <el-form
        ref="auditFormRef"
        :model="auditForm"
        :rules="auditRules"
        label-width="80px"
      >
        <el-form-item label="审批意见">
          <el-input
            v-model="auditForm.auditRemark"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见（选填）"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="auditVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitAudit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getContractPage, getContractDetail, approveContract, rejectContract, approveTermination } from '@/api/lease'

export default {
  name: 'Audit',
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
      auditVisible: false,
      auditType: 'approve',
      currentContract: null,
      auditForm: {
        auditRemark: ''
      },
      auditRules: {
        // 审批意见选填
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    getStatusText(status) {
      const map = {
        0: '待审批', 4: '退租申请'
      }
      return map[status] || '未知'
    },
    getStatusType(status) {
      return 'warning'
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
        this.tableData = (res.data || []).filter(item => item.status === 0 || item.status === 4)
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
        this.$alert(`
          合同编号：${res.data.contractNo}<br/>
          公寓：${res.data.apartmentName}<br/>
          房间号：${res.data.roomNumber}<br/>
          租客：${res.data.username}<br/>
          月租金：¥${res.data.monthlyRent}<br/>
          租期：${res.data.startDate} 至 ${res.data.endDate}
        `, '租约详情')
      } catch (error) {
        console.error(error)
      }
    },
    handleApprove(row) {
      this.currentContract = row
      this.auditType = 'approve'
      this.auditForm.auditRemark = ''
      this.auditVisible = true
    },
    handleReject(row) {
      this.currentContract = row
      this.auditType = 'reject'
      this.auditForm.auditRemark = ''
      this.auditVisible = true
    },
    async submitAudit() {
      try {
        if (this.auditType === 'approve') {
          if (this.currentContract.status === 0) {
            await approveContract(this.currentContract.id, this.auditForm.auditRemark)
          } else if (this.currentContract.status === 4) {
            await approveTermination(this.currentContract.id, this.auditForm.auditRemark)
          }
          this.$message.success('审批通过')
        } else {
          await rejectContract(this.currentContract.id, this.auditForm.auditRemark)
          this.$message.success('已拒绝')
        }
        this.auditVisible = false
        this.loadData()
      } catch (error) {
        console.error(error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.audit-container {
  .text-danger {
    color: #f56c6c;
    font-weight: bold;
  }

  .text-success {
    color: #67c23a;
  }
}
</style>