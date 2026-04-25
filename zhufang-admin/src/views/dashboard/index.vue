<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stats-card bg-blue">
          <div class="stats-info">
            <div class="stats-value">{{ stats.apartmentCount }}</div>
            <div class="stats-label">公寓数量</div>
          </div>
          <i class="el-icon-office-building stats-icon"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card bg-green">
          <div class="stats-info">
            <div class="stats-value">{{ stats.roomCount }}</div>
            <div class="stats-label">房间总数</div>
          </div>
          <i class="el-icon-s-home stats-icon"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card bg-orange">
          <div class="stats-info">
            <div class="stats-value">{{ stats.availableRooms }}</div>
            <div class="stats-label">可租房间</div>
          </div>
          <i class="el-icon-goods stats-icon"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card bg-purple">
          <div class="stats-info">
            <div class="stats-value">{{ stats.activeContracts }}</div>
            <div class="stats-label">履约中租约</div>
          </div>
          <i class="el-icon-s-contract stats-icon"></i>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <el-card class="content-card">
          <template #header>
            <span>待处理预约</span>
            <el-button type="text" size="small" @click="goAppointment">查看全部</el-button>
          </template>
          <el-table :data="pendingAppointments" style="width: 100%" size="small">
            <el-table-column prop="apartmentName" label="公寓" />
            <el-table-column prop="roomNumber" label="房间号" width="80" />
            <el-table-column prop="contactName" label="联系人" width="80" />
            <el-table-column prop="appointmentDate" label="预约日期" width="100" />
            <el-table-column prop="appointmentTime" label="时间" width="100" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="mini">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingAppointments.length === 0" description="暂无待处理预约" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="content-card">
          <template #header>
            <span>待审批租约</span>
            <el-button type="text" size="small" @click="goAudit">查看全部</el-button>
          </template>
          <el-table :data="pendingAudits" style="width: 100%" size="small">
            <el-table-column prop="contractNo" label="合同编号" width="140" />
            <el-table-column prop="apartmentName" label="公寓" />
            <el-table-column prop="roomNumber" label="房间号" width="80" />
            <el-table-column prop="monthlyRent" label="月租金" width="100">
              <template #default="{ row }">
                ¥{{ row.monthlyRent }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag type="warning" size="mini">待审批</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingAudits.length === 0" description="暂无待审批租约" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="24">
        <el-card class="content-card">
          <template #header>
            <span>最近租约</span>
          </template>
          <el-table :data="recentContracts" style="width: 100%" size="small">
            <el-table-column prop="contractNo" label="合同编号" width="140" />
            <el-table-column prop="apartmentName" label="公寓" />
            <el-table-column prop="roomNumber" label="房间号" width="80" />
            <el-table-column prop="username" label="租客" width="80" />
            <el-table-column prop="monthlyRent" label="月租金" width="100">
              <template #default="{ row }">
                ¥{{ row.monthlyRent }}
              </template>
            </el-table-column>
            <el-table-column prop="startDate" label="开始日期" width="100" />
            <el-table-column prop="endDate" label="结束日期" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getContractStatusType(row.status)" size="mini">
                  {{ getContractStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getApartmentList } from '@/api/apartment'
import { getRoomPage } from '@/api/room'
import { getAppointmentPage } from '@/api/appointment'
import { getContractPage } from '@/api/lease'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        apartmentCount: 0,
        roomCount: 0,
        availableRooms: 0,
        activeContracts: 0
      },
      pendingAppointments: [],
      pendingAudits: [],
      recentContracts: []
    }
  },
  mounted() {
    this.loadStats()
    this.loadPendingAppointments()
    this.loadPendingAudits()
    this.loadRecentContracts()
  },
  methods: {
    async loadStats() {
      try {
        const apartmentRes = await getApartmentList()
        this.stats.apartmentCount = apartmentRes.data?.length || 0

        const roomRes = await getRoomPage({ pageNum: 1, pageSize: 1000 })
        const rooms = roomRes.data || []
        this.stats.roomCount = roomRes.total || rooms.length
        this.stats.availableRooms = rooms.filter(r => r.status === 1).length

        const contractRes = await getContractPage({ pageNum: 1, pageSize: 1000, status: 2 })
        this.stats.activeContracts = contractRes.total || (contractRes.data?.length || 0)
      } catch (error) {
        console.error(error)
      }
    },
    async loadPendingAppointments() {
      try {
        const res = await getAppointmentPage({ pageNum: 1, pageSize: 5, status: 0 })
        this.pendingAppointments = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    async loadPendingAudits() {
      try {
        const res = await getContractPage({ pageNum: 1, pageSize: 5, status: 0 })
        this.pendingAudits = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    async loadRecentContracts() {
      try {
        const res = await getContractPage({ pageNum: 1, pageSize: 10 })
        this.recentContracts = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    getStatusText(status) {
      const map = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }
      return map[status] || 'info'
    },
    getContractStatusText(status) {
      const map = {
        0: '待审批', 1: '已审批', 2: '履约中', 3: '续约中',
        4: '退租申请', 5: '退租中', 6: '已退租', 7: '已拒绝', 8: '已取消'
      }
      return map[status] || '未知'
    },
    getContractStatusType(status) {
      const map = {
        0: 'warning', 1: 'primary', 2: 'success', 3: 'primary',
        4: 'warning', 5: 'warning', 6: 'info', 7: 'danger', 8: 'danger'
      }
      return map[status] || 'info'
    },
    goAppointment() {
      this.$router.push('/appointment/list')
    },
    goAudit() {
      this.$router.push('/lease/audit')
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stats-row {
    margin-bottom: 20px;
  }

  .stats-card {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    border-radius: 4px;
    color: #fff;

    .stats-info {
      .stats-value {
        font-size: 28px;
        font-weight: bold;
      }

      .stats-label {
        font-size: 14px;
        margin-top: 5px;
        opacity: 0.9;
      }
    }

    .stats-icon {
      font-size: 48px;
      opacity: 0.3;
    }
  }

  .bg-blue {
    background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  }

  .bg-green {
    background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  }

  .bg-orange {
    background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  }

  .bg-purple {
    background: linear-gradient(135deg, #909399 0%, #b4b4b4 100%);
  }

  .content-row {
    margin-bottom: 20px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .content-card {
    .el-card__header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>