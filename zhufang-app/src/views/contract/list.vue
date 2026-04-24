<template>
  <div class="contract-list-container">
    <van-nav-bar
      title="我的租约"
      left-arrow
      @click-left="goHome"
    />

    <van-tabs v-model:active="activeTab">
      <van-tab title="全部">
        <van-list
          v-model="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
        >
          <div
            v-for="item in contractList"
            :key="item.id"
            class="contract-card"
            @click="goDetail(item.id)"
          >
            <div class="card-header">
              <span class="contract-no">{{ item.contractNo }}</span>
              <van-tag :type="getStatusType(item.status)">
                {{ getStatusText(item.status) }}
              </van-tag>
            </div>
            <div class="card-body">
              <div class="room-info">
                <span class="room-name">{{ item.apartmentName || '公寓' }} - {{ item.roomNumber }}</span>
              </div>
              <div class="contract-period">
                <van-icon name="date" size="14" color="#969799" />
                <span>{{ item.startDate }} 至 {{ item.endDate }}</span>
              </div>
              <div class="rent-info">
                <span class="price">¥{{ item.monthlyRent }}/月</span>
                <span class="payment-cycle">付款：{{ getPaymentCycleText(item.paymentCycle) }}</span>
              </div>
            </div>
            <div class="card-footer" v-if="item.status === 2">
              <van-button
                type="default"
                size="small"
                @click.stop="goPayments(item.id)"
              >
                租金明细
              </van-button>
              <van-button
                type="primary"
                size="small"
                @click.stop="showRenewDialog(item)"
              >
                申请续约
              </van-button>
              <van-button
                type="warning"
                size="small"
                @click.stop="applyTermination(item)"
              >
                申请退租
              </van-button>
            </div>
          </div>
        </van-list>
        <van-empty v-if="!loading && contractList.length === 0" description="暂无租约记录" />
      </van-tab>
    </van-tabs>

    <van-tabbar v-model="activeTabbar">
      <van-tabbar-item name="home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="appointment" icon="calendar-o">预约</van-tabbar-item>
      <van-tabbar-item name="contract" icon="orders-o">租约</van-tabbar-item>
      <van-tabbar-item name="profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>

    <van-dialog
      v-model:show="showRenew"
      title="申请续约"
      show-cancel-button
      @confirm="handleRenew"
    >
      <div class="renew-form">
        <van-field
          v-model="renewForm.months"
          label="续约时长"
          type="number"
          placeholder="请输入续约月数"
          :rules="[{ required: true, message: '请输入续约月数' }]"
        />
        <van-field
          v-model="renewForm.rent"
          label="月租金"
          type="number"
          placeholder="请输入月租金"
          :rules="[{ required: true, message: '请输入月租金' }]"
        />
      </div>
    </van-dialog>
  </div>
</template>

<script>
import { getMyContracts, renewContract, applyTermination } from '@/api/lease'

export default {
  name: 'ContractList',
  data() {
    return {
      activeTab: 0,
      activeTabbar: 'contract',
      contractList: [],
      loading: false,
      finished: false,
      currentContract: null,
      showRenew: false,
      renewForm: {
        months: '',
        rent: ''
      }
    }
  },
  watch: {
    activeTabbar(val) {
      switch (val) {
        case 'home':
          this.$router.push('/home')
          break
        case 'appointment':
          this.$router.push('/appointment/list')
          break
        case 'contract':
          this.$router.push('/contract/list')
          break
        case 'profile':
          this.$router.push('/profile')
          break
      }
    }
  },
  mounted() {
    this.loadContracts()
  },
  methods: {
    getStatusText(status) {
      const map = {
        0: '待审批',
        1: '已审批',
        2: '履约中',
        3: '续约中',
        4: '退租申请',
        5: '退租中',
        6: '已退租',
        7: '已拒绝',
        8: '已取消'
      }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = {
        0: 'warning',
        1: 'primary',
        2: 'success',
        3: 'primary',
        4: 'warning',
        5: 'warning',
        6: 'default',
        7: 'danger',
        8: 'danger'
      }
      return map[status] || 'default'
    },
    getPaymentCycleText(cycle) {
      const map = { 1: '月付', 3: '季付', 6: '半年付', 12: '年付' }
      return map[cycle] || '月付'
    },
    async loadContracts() {
      this.loading = true
      try {
        const res = await getMyContracts()
        this.contractList = res.data || []
        this.finished = true
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadContracts()
    },
    goDetail(id) {
      this.$router.push('/contract/detail/' + id)
    },
    goPayments(contractId) {
      // TODO: 跳转到租金明细
      this.$toast('租金明细功能开发中')
    },
    showRenewDialog(item) {
      this.currentContract = item
      this.renewForm.months = ''
      this.renewForm.rent = item.monthlyRent
      this.showRenew = true
    },
    async handleRenew() {
      if (!this.renewForm.months || !this.renewForm.rent) {
        this.$toast.fail('请填写完整信息')
        return
      }
      try {
        const startDate = new Date(this.currentContract.endDate)
        startDate.setDate(startDate.getDate() + 1)
        const endDate = new Date(startDate)
        endDate.setMonth(endDate.getMonth() + parseInt(this.renewForm.months))

        const renewInfo = {
          startDate: this.formatDate(startDate),
          endDate: this.formatDate(endDate),
          monthlyRent: parseFloat(this.renewForm.rent),
          deposit: this.currentContract.deposit,
          paymentCycle: this.currentContract.paymentCycle
        }

        await renewContract(this.currentContract.id, renewInfo)
        this.$toast.success('续约申请已提交')
        this.loadContracts()
      } catch (error) {
        console.error(error)
      }
    },
    async applyTermination(item) {
      try {
        await this.$dialog.confirm({
          title: '提示',
          message: '确定要申请退租吗？'
        })
        await applyTermination(item.id)
        this.$toast.success('退租申请已提交')
        this.loadContracts()
      } catch (error) {
        console.log(error)
      }
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    goHome() {
      this.$router.push('/home')
    }
  }
}
</script>

<style lang="scss" scoped>
.contract-list-container {
  min-height: 100vh;
  padding-bottom: 50px;
  background-color: #f7f8fa;

  .contract-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    overflow: hidden;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 15px;
      border-bottom: 1px solid #ebedf0;
      background: linear-gradient(135deg, #1989fa 0%, #6dd5ed 100%);

      .contract-no {
        font-size: 14px;
        color: #fff;
        font-weight: 500;
      }
    }

    .card-body {
      padding: 12px 15px;

      .room-info {
        .room-name {
          font-size: 16px;
          font-weight: 500;
          color: #323233;
        }
      }

      .contract-period {
        display: flex;
        align-items: center;
        font-size: 13px;
        color: #646566;
        margin-top: 8px;

        span {
          margin-left: 5px;
        }
      }

      .rent-info {
        display: flex;
        align-items: baseline;
        margin-top: 10px;

        .price {
          font-size: 20px;
          color: #ee0a24;
          font-weight: bold;
        }

        .payment-cycle {
          font-size: 12px;
          color: #969799;
          margin-left: 10px;
        }
      }
    }

    .card-footer {
      padding: 12px 15px;
      border-top: 1px solid #ebedf0;
      display: flex;
      justify-content: flex-end;
      gap: 10px;
    }
  }

  .renew-form {
    padding: 10px 0;
  }
}
</style>