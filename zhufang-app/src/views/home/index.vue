<template>
  <div class="home-container">
    <van-search
      v-model="searchText"
      placeholder="搜索公寓、房间"
      @search="goSearch"
      @click="goSearch"
    />
    
    <van-swipe class="banner" :autoplay="3000" indicator-color="white">
      <van-swipe-item>
        <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20building%20exterior%20sunny%20day&image_size=landscape_16_9" alt="banner1">
      </van-swipe-item>
      <van-swipe-item>
        <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury%20apartment%20interior%20living%20room&image_size=landscape_16_9" alt="banner2">
      </van-swipe-item>
      <van-swipe-item>
        <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20city%20apartment%20complex&image_size=landscape_16_9" alt="banner3">
      </van-swipe-item>
    </van-swipe>

    <van-grid :column-num="4" class="menu-grid">
      <van-grid-item icon="home-o" text="找公寓" @click="goSearch" />
      <van-grid-item icon="calendar-o" text="看预约" @click="goAppointment" />
      <van-grid-item icon="orders-o" text="租约" @click="goContract" />
      <van-grid-item icon="star-o" text="收藏" @click="goFavorite" />
    </van-grid>

    <div class="section-title">
      <span>热门推荐</span>
      <span class="more" @click="goSearch">更多 ></span>
    </div>

    <van-list
      v-model="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <div
        v-for="room in roomList"
        :key="room.id"
        class="room-card"
        @click="goRoomDetail(room.id)"
      >
        <div class="room-image">
          <img
            :src="room.coverImage || defaultImage"
            :alt="room.roomNumber"
          />
          <div class="room-status">
            <van-tag :type="getRoomStatusTag(room.status)">
              {{ getRoomStatusText(room.status) }}
            </van-tag>
          </div>
        </div>
        <div class="room-info">
          <div class="room-title">{{ room.apartmentName || '公寓' }} - {{ room.roomNumber }}</div>
          <div class="room-tags">
            <van-tag plain type="primary" size="mini">{{ room.roomType }}</van-tag>
            <van-tag plain size="mini">{{ room.orientation }}</van-tag>
            <van-tag plain size="mini">{{ room.decoration }}</van-tag>
          </div>
          <div class="room-bottom">
            <div class="room-price">
              <span class="price">¥{{ room.price }}</span>
              <span class="unit">/月</span>
            </div>
            <div class="room-area">{{ room.area }}㎡</div>
          </div>
        </div>
      </div>
    </van-list>

    <van-tabbar v-model="activeTab">
      <van-tabbar-item name="home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="appointment" icon="calendar-o">预约</van-tabbar-item>
      <van-tabbar-item name="contract" icon="orders-o">租约</van-tabbar-item>
      <van-tabbar-item name="profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script>
import { getAvailableRooms } from '@/api/room'
import { getRoomStatusText, getRoomStatusTag } from '@/utils/constants'

export default {
  name: 'Home',
  data() {
    return {
      searchText: '',
      activeTab: 'home',
      roomList: [],
      loading: false,
      finished: false,
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20room%20interior&image_size=square_hd'
    }
  },
  computed: {
    getRoomStatusText() {
      return getRoomStatusText
    },
    getRoomStatusTag() {
      return getRoomStatusTag
    }
  },
  watch: {
    activeTab(val) {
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
  activated() {
    this.loadRooms()
  },
  mounted() {
    this.loadRooms()
  },
  methods: {
    async loadRooms() {
      if (this.loading || this.finished) return
      
      this.loading = true
      try {
        const res = await getAvailableRooms()
        const newData = res.data || []
        
        if (this.roomList.length === 0) {
          this.roomList = newData
        } else {
          this.roomList.splice(0, this.roomList.length, ...newData)
        }
        
        this.finished = true
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadRooms()
    },
    goSearch() {
      this.$router.push('/search')
    },
    goAppointment() {
      const token = localStorage.getItem('token')
      if (token) {
        this.$router.push('/appointment/list')
      } else {
        this.$router.push('/login')
      }
    },
    goContract() {
      const token = localStorage.getItem('token')
      if (token) {
        this.$router.push('/contract/list')
      } else {
        this.$router.push('/login')
      }
    },
    goFavorite() {
      const token = localStorage.getItem('token')
      if (token) {
        this.$router.push('/favorite')
      } else {
        this.$router.push('/login')
      }
    },
    goRoomDetail(id) {
      this.$router.push('/room/' + id)
    }
  }
}
</script>

<style lang="scss" scoped>
.home-container {
  padding-bottom: 50px;
}

.banner {
  height: 180px;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.menu-grid {
  background-color: #fff;
  padding: 10px 0;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  font-size: 16px;
  font-weight: bold;

  .more {
    color: #969799;
    font-size: 14px;
    font-weight: normal;
  }
}

.room-card {
  display: flex;
  padding: 15px;
  background-color: #fff;
  margin-bottom: 10px;

  .room-image {
    position: relative;
    width: 120px;
    height: 90px;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border-radius: 4px;
    }

    .room-status {
      position: absolute;
      top: 5px;
      left: 5px;
    }
  }

  .room-info {
    flex: 1;
    margin-left: 12px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .room-title {
      font-size: 15px;
      font-weight: 500;
      color: #323233;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .room-tags {
      margin-top: 5px;

      .van-tag {
        margin-right: 5px;
      }
    }

    .room-bottom {
      display: flex;
      justify-content: space-between;
      align-items: baseline;

      .room-price {
        .price {
          font-size: 18px;
          color: #ee0a24;
          font-weight: bold;
        }

        .unit {
          font-size: 12px;
          color: #969799;
        }
      }

      .room-area {
        font-size: 13px;
        color: #969799;
      }
    }
  }
}
</style>