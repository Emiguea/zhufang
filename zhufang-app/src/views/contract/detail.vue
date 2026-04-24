<template>
  <div class="contract-detail-container">
    <van-nav-bar
      title="租约详情"
      left-arrow
      @click-left="goBack"
    />

    <van-sticky>
      <div class="status-bar" :class="'status-' + contract.status">
        <span class="status-text">{{ getStatusText(contract.status) }}</span>
      </div>
    </van-sticky>

    <van-cell-group>
      <van-cell title="合同编号" :value="contract.contractNo" />
      <van-cell title="公寓名称" :value="contract.apartmentName" />
      <van-cell title="房间号" :value="contract.roomNumber" />
      <van-cell title="租客" :value="contract.username" />
      <van-cell title="联系电话" :value="contract.userPhone" />
    </van-cell-group>

    <van-cell-group title="租金信息">
      <van-cell title="月租金">
        <template #value>
          <span class="text-danger">¥{{ contract.monthlyRent }}</span>
        </template>
      </van-cell>
      <van-cell title="押金">
        <template #value>
          ¥{{ contract.deposit }}
        </template>
      </van-cell>
      <van-cell title="付款周期">
        <template #value>
          {{ getPaymentCycleText(contract.paymentCycle) }}
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="租期">
      <van-cell title="开始日期" :value="contract.startDate" />
      <van-cell title="结束日期" :value="contract.endDate" />
    </van-cell-group>

    <van-cell-group title="合同内容" v-if="contract.contractContent">
      <van-cell>
        <template #default>
          <div class="contract-content">{{ contract.contractContent }}</div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="审批信息" v-if="contract.auditTime">
      <van-cell title="审批人" :value="contract.auditName || '系统管理员'" />
      <van-cell title="审批时间" :value="contract.auditTime" />
      <van-cell title="审批备注" :value="contract.auditRemark || '无'" />
    </van-cell-group>

    <div class="bottom-bar" v-if="contract.status === 2">
      <van-button type="default" @click="handleRenew">
        申请续约
      </van-button>
      <van-button type="warning" @click="handleTerminate">
        申请退租
      </van-button>
    </div>

    <van-dialog
      v-model:show="renewDialogVisible"
      title="申请续约"
      show-cancel-button
      @confirm="submitRenew"
    >
      <div class="renew-form">
        <van-field
          v-model="renewForm.months"
          label="续约时长"
          type="number"
          placeholder="请输入续约月数"
        />
        <van-field
          v-model="renewForm.rent"
          label="月租金"
          type="number"
          placeholder="请输入月租金"
        />
      </div>
    </van-dialog>
  </div>
</template>

<script>
import { getContractDetail, renewContract, applyTermination } from '@/api/lease'
import { getLeaseStatusText, getLeaseStatusTag, getPaymentCycleText } from '@/utils/constants'

export default {
  name: 'ContractDetail',
  data() {
    return {
      contract: {},
      renewDialogVisible: false,
      renewForm: {
        months: '',
        rent: ''
      }
    }
  },
  mounted() {
    this.loadContractDetail()
  },
  methods: {
    getStatusText,
    getStatusTag,
    getPaymentCycleText,

    async loadContractDetail() {
      const id = this.$route.params.id
      try {
        const res = await getContractDetail(id)
        this.contract = res.data || {}
      } catch (error) {
        console.error(error)
      }
    },
    handleRenew() {
      this.renewForm.months = ''
      this.renewForm.rent = this.contract.monthlyRent
      this.renewDialogVisible = true
    },
    async submitRenew() {
      if (!this.renewForm.months || !this.renewForm.rent) {
        this.$toast.fail('请填写完整信息')
        return
      }
      try {
        const startDate = new Date(this.contract.endDate)
        startDate.setDate(startDate.getDate() + 1)
        const endDate = new Date(startDate)
        endDate.setMonth(endDate.getMonth() + parseInt(this.renewForm.months))

        const renewInfo = {
          startDate: this.formatDate(startDate),
          endDate: this.formatDate(endDate),
          monthlyRent: parseFloat(this.renewForm.rent),
          deposit: this.contract.deposit,
          paymentCycle: this.contract.paymentCycle
        }

        await renewContract(this.contract.id, renewInfo)
        this.$toast.success('续约申请已提交')
        this.renewDialogVisible = false
        this.loadContractDetail()
      } catch (error) {
        console.error(error)
      }
    },
    async handleTerminate() {
      try {
        await this.$dialog.confirm({
          title: '提示',
          message: '确定要申请退租吗？'
        })
        await applyTermination(this.contract.id)
        this.$toast.success('退租申请已提交')
        this.loadContractDetail()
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
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.contract-detail-container {
  padding-bottom: 70px;
  background-color: #f7f8fa;

  .status-bar {
    padding: 12px 16px;
    text-align: center;

    .status-text {
      font-size: 16px;
      font-weight: bold;
      color: #fff;
    }
  }

  .status-0, .status-4 {
    background: linear-gradient(135deg, #e6a23c 0%, #f5b863 100%);
  }

  .status-1, .status-2, .status-3 {
    background: linear-gradient(135deg, #07c160 0%, #24c27d 100%);
  }

  .status-5, .status-6 {
    background: linear-gradient(135deg, #969799 0%, #b4b4b4 100%);
  }

  .status-7, .status-8 {
    background: linear-gradient(135deg, #ee0a24 0%, #ff576b 100%);
  }

  .text-danger {
    color: #ee0a24;
    font-weight: bold;
    font-size: 16px;
  }

  .contract-content {
    font-size: 14px;
    color: #646566;
    line-height: 1.8;
    white-space: pre-wrap;
  }

  .bottom-bar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    gap: 10px;
    padding: 10px 16px;
    background-color: #fff;
    border-top: 1px solid #ebedf0;

    .van-button {
      flex: 1;
    }
  }

  .renew-form {
    padding: 10px 0;
  }
}
</style>