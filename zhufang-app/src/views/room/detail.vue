<template>
  <div class="room-detail-container">
    <van-nav-bar
      title="房间详情"
      left-arrow
      @click-left="goBack"
      :right-arrow="isFavorite ? 'star' : 'star-o'"
      @click-right="toggleFavorite"
    />

    <van-swipe class="room-swipe" :autoplay="3000" indicator-color="white">
      <van-swipe-item v-for="(img, index) in images" :key="index">
        <img :src="img" alt="">
      </van-swipe-item>
    </van-swipe>

    <div class="price-section">
      <div class="price">
        <span class="amount">¥{{ room.price }}</span>
        <span class="unit">/月</span>
      </div>
      <div class="tags">
        <van-tag plain type="primary">{{ room.roomType }}</van-tag>
        <van-tag plain>{{ room.orientation }}</van-tag>
        <van-tag plain>{{ room.decoration }}</van-tag>
        <van-tag plain>{{ room.area }}㎡</van-tag>
      </div>
    </div>

    <van-cell-group>
      <van-cell title="公寓名称" :value="room.apartmentName" />
      <van-cell title="房间号" :value="room.roomNumber" />
      <van-cell title="楼层" :value="room.floor + '层'" />
      <van-cell title="押金" :value="'¥' + room.deposit" />
      <van-cell title="房屋状态">
        <template #value>
          <van-tag :type="room.status === 1 ? 'success' : 'warning'">
            {{ getStatusText(room.status) }}
          </van-tag>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="配套设施" v-if="room.facilities">
      <van-cell>
        <template #default>
          <div class="facilities-list">
            <div class="facility-item" v-for="(item, index) in facilities" :key="index">
              <van-icon name="success" size="16" color="#07c160" />
              <span>{{ item }}</span>
            </div>
          </div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="房间描述" v-if="room.description">
      <van-cell>
        <template #default>
          <div class="description">{{ room.description }}</div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group>
      <van-cell title="公寓位置" :value="room.apartmentAddress" is-link />
    </van-cell-group>

    <div class="bottom-bar">
      <div class="action-group">
        <div class="action-item" @click="toggleFavorite">
          <van-icon :name="isFavorite ? 'star' : 'star-o'" :color="isFavorite ? '#07c160' : '#646566'" size="24" />
          <span>{{ isFavorite ? '已收藏' : '收藏' }}</span>
        </div>
        <div class="action-item" @click="makePhoneCall">
          <van-icon name="phone-o" size="24" color="#646566" />
          <span>电话</span>
        </div>
      </div>
      <van-button
        v-if="room.status === 1"
        type="primary"
        class="action-btn"
        @click="goAppointment"
      >
        预约看房
      </van-button>
      <van-button
        v-else
        type="warning"
        class="action-btn"
        disabled
      >
        {{ getStatusText(room.status) }}
      </van-button>
    </div>
  </div>
</template>

<script>
import { getRoomDetail } from '@/api/room'
import { toggleFavorite, checkFavorite } from '@/api/favorite'
import { addHistory } from '@/api/history'

export default {
  name: 'RoomDetail',
  data() {
    return {
      room: {},
      isFavorite: false,
      images: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20living%20room%20interior&image_size=landscape_16_9',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20bedroom%20interior&image_size=landscape_16_9',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20kitchen%20interior&image_size=landscape_16_9'
      ]
    }
  },
  computed: {
    facilities() {
      if (!this.room.facilities) return []
      try {
        return JSON.parse(this.room.facilities)
      } catch {
        return this.room.facilities.split(',')
      }
    }
  },
  mounted() {
    this.loadRoomDetail()
  },
  methods: {
    getStatusText(status) {
      const map = { 1: '可租', 2: '已租', 0: '不可租' }
      return map[status] || '未知'
    },
    async loadRoomDetail() {
      const id = this.$route.params.id
      try {
        const res = await getRoomDetail(id)
        this.room = res.data || {}
        
        const token = localStorage.getItem('token')
        if (token) {
          this.checkFavoriteStatus(id)
          this.recordHistory()
        }
      } catch (error) {
        console.error(error)
      }
    },
    async checkFavoriteStatus(roomId) {
      try {
        const res = await checkFavorite(roomId)
        this.isFavorite = res.data
      } catch (error) {
        console.error(error)
      }
    },
    async toggleFavorite() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$router.push('/login')
        return
      }

      try {
        await toggleFavorite(this.room.id, this.room.apartmentId)
        this.isFavorite = !this.isFavorite
        this.$toast.success(this.isFavorite ? '收藏成功' : '已取消收藏')
      } catch (error) {
        console.error(error)
      }
    },
    async recordHistory() {
      try {
        await addHistory(this.room.id, this.room.apartmentId)
      } catch (error) {
        console.error(error)
      }
    },
    goAppointment() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$router.push('/login')
        return
      }
      this.$router.push({
        path: '/appointment/create',
        query: {
          roomId: this.room.id,
          apartmentId: this.room.apartmentId
        }
      })
    },
    makePhoneCall() {
      this.$toast('客服电话：400-888-8888')
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.room-detail-container {
  padding-bottom: 60px;
  background-color: #f7f8fa;

  .room-swipe {
    height: 220px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .price-section {
    background-color: #fff;
    padding: 15px;

    .price {
      .amount {
        font-size: 28px;
        color: #ee0a24;
        font-weight: bold;
      }

      .unit {
        font-size: 14px;
        color: #969799;
      }
    }

    .tags {
      margin-top: 10px;

      .van-tag {
        margin-right: 8px;
      }
    }
  }

  .facilities-list {
    display: flex;
    flex-wrap: wrap;

    .facility-item {
      display: flex;
      align-items: center;
      width: 50%;
      margin-bottom: 10px;
      font-size: 14px;
      color: #323233;

      span {
        margin-left: 5px;
      }
    }
  }

  .description {
    font-size: 14px;
    color: #646566;
    line-height: 1.8;
  }

  .bottom-bar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    align-items: center;
    padding: 8px 15px;
    background-color: #fff;
    border-top: 1px solid #ebedf0;
    z-index: 100;

    .action-group {
      display: flex;
      margin-right: 15px;

      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        margin-right: 20px;
        font-size: 12px;
        color: #646566;
      }
    }

    .action-btn {
      flex: 1;
    }
  }
}
</style>