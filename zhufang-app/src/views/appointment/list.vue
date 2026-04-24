<template>
  <div class="appointment-list-container">
    <van-nav-bar
      title="我的预约"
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
            v-for="item in appointmentList"
            :key="item.id"
            class="appointment-card"
            @click="goDetail(item)"
          >
            <div class="card-header">
              <span class="apartment-name">{{ item.apartmentName || '公寓' }} - {{ item.roomNumber }}</span>
              <van-tag :type="getStatusType(item.status)">
                {{ getStatusText(item.status) }}
              </van-tag>
            </div>
            <div class="card-body">
              <div class="info-item">
                <van-icon name="calendar" size="16" color="#969799" />
                <span>{{ item.appointmentDate }} {{ item.appointmentTime }}</span>
              </div>
              <div class="info-item">
                <van-icon name="contact" size="16" color="#969799" />
                <span>{{ item.contactName }} {{ item.contactPhone }}</span>
              </div>
              <div class="info-item" v-if="item.remark">
                <van-icon name="notes" size="16" color="#969799" />
                <span>{{ item.remark }}</span>
              </div>
            </div>
            <div class="card-footer" v-if="item.status === 0 || item.status === 1">
              <van-button
                v-if="item.status === 0"
                type="default"
                size="small"
                @click.stop="cancelAppointment(item)"
              >
                取消预约
              </van-button>
              <van-button
                v-if="item.status === 1"
                type="primary"
                size="small"
              >
                联系看房
              </van-button>
            </div>
          </div>
        </van-list>
        <van-empty v-if="!loading && appointmentList.length === 0" description="暂无预约记录" />
      </van-tab>
    </van-tabs>

    <van-tabbar v-model="activeTabbar">
      <van-tabbar-item name="home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="appointment" icon="calendar-o">预约</van-tabbar-item>
      <van-tabbar-item name="contract" icon="orders-o">租约</van-tabbar-item>
      <van-tabbar-item name="profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>

    <van-action-sheet
      v-model:show="showCancelSheet"
      :actions="cancelOptions"
      cancel-text="取消"
      @select="onCancelSelect"
    />
  </div>
</template>

<script>
import { getMyAppointments, cancelAppointment } from '@/api/appointment'

export default {
  name: 'AppointmentList',
  data() {
    return {
      activeTab: 0,
      activeTabbar: 'appointment',
      appointmentList: [],
      loading: false,
      finished: false,
      currentAppointment: null,
      showCancelSheet: false,
      cancelOptions: [
        { text: '时间不合适', value: '时间不合适' },
        { text: '找到合适房源', value: '找到合适房源' },
        { text: '价格问题', value: '价格问题' },
        { text: '其他原因', value: '其他原因' }
      ]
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
    this.loadAppointments()
  },
  methods: {
    getStatusText(status) {
      const map = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }
      return map[status] || 'default'
    },
    async loadAppointments() {
      this.loading = true
      try {
        const res = await getMyAppointments()
        this.appointmentList = res.data || []
        this.finished = true
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadAppointments()
    },
    goDetail(item) {
      // TODO: 跳转到预约详情
    },
    cancelAppointment(item) {
      this.currentAppointment = item
      this.showCancelSheet = true
    },
    async onCancelSelect({ value }) {
      try {
        await cancelAppointment(this.currentAppointment.id, value)
        this.$toast.success('已取消预约')
        this.loadAppointments()
      } catch (error) {
        console.error(error)
      }
    },
    goHome() {
      this.$router.push('/home')
    }
  }
}
</script>

<style lang="scss" scoped>
.appointment-list-container {
  min-height: 100vh;
  padding-bottom: 50px;
  background-color: #f7f8fa;

  .appointment-card {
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

      .apartment-name {
        font-size: 15px;
        font-weight: 500;
        color: #323233;
      }
    }

    .card-body {
      padding: 12px 15px;

      .info-item {
        display: flex;
        align-items: center;
        font-size: 14px;
        color: #646566;
        margin-bottom: 8px;

        &:last-child {
          margin-bottom: 0;
        }

        span {
          margin-left: 8px;
        }
      }
    }

    .card-footer {
      padding: 12px 15px;
      border-top: 1px solid #ebedf0;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>