<template>
  <div class="search-container">
    <van-nav-bar
      title="房源搜索"
      left-arrow
      @click-left="goBack"
    />

    <van-search
      v-model="searchText"
      placeholder="搜索公寓名称、地址"
      @search="onSearch"
      show-action
      @cancel="goBack"
    />

    <div class="filter-section">
      <van-dropdown-menu>
        <van-dropdown-item v-model="filterData.priceRange" :options="priceOptions" />
        <van-dropdown-item v-model="filterData.roomType" :options="roomTypeOptions" />
        <van-dropdown-item v-model="filterData.orientation" :options="orientationOptions" />
      </van-dropdown-menu>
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
            <van-tag :type="room.status === 1 ? 'success' : 'warning'">
              {{ getStatusText(room.status) }}
            </van-tag>
          </div>
        </div>
        <div class="room-info">
          <div class="room-title">{{ room.apartmentName || '公寓' }} - {{ room.roomNumber }}</div>
          <div class="room-desc">{{ room.apartmentAddress || '' }}</div>
          <div class="room-tags">
            <van-tag plain type="primary" size="mini">{{ room.roomType }}</van-tag>
            <van-tag plain size="mini">{{ room.orientation }}</van-tag>
            <van-tag plain size="mini">{{ room.decoration }}</van-tag>
            <van-tag plain size="mini">{{ room.area }}㎡</van-tag>
          </div>
          <div class="room-price">
            <span class="price">¥{{ room.price }}</span>
            <span class="unit">/月</span>
          </div>
        </div>
      </div>
    </van-list>

    <van-empty v-if="!loading && roomList.length === 0" description="暂无房源" />
  </div>
</template>

<script>
import { getRoomPage } from '@/api/room'

export default {
  name: 'Search',
  data() {
    return {
      searchText: '',
      loading: false,
      finished: false,
      roomList: [],
      pageNum: 1,
      pageSize: 10,
      filterData: {
        priceRange: 0,
        roomType: 0,
        orientation: 0
      },
      priceOptions: [
        { text: '价格不限', value: 0 },
        { text: '3000以下', value: 1 },
        { text: '3000-5000', value: 2 },
        { text: '5000-8000', value: 3 },
        { text: '8000以上', value: 4 }
      ],
      roomTypeOptions: [
        { text: '房型不限', value: 0 },
        { text: '一居室', value: '一居室' },
        { text: '两居室', value: '两居室' },
        { text: '三居室', value: '三居室' }
      ],
      orientationOptions: [
        { text: '朝向不限', value: 0 },
        { text: '南', value: '南' },
        { text: '北', value: '北' },
        { text: '东', value: '东' },
        { text: '西', value: '西' },
        { text: '南北通透', value: '南北通透' }
      ],
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20room%20interior&image_size=square_hd'
    }
  },
  watch: {
    filterData: {
      handler() {
        this.resetSearch()
      },
      deep: true
    }
  },
  mounted() {
    this.searchText = this.$route.query.keyword || ''
    if (this.searchText) {
      this.onSearch()
    } else {
      this.loadRooms()
    }
  },
  methods: {
    getStatusText(status) {
      const map = { 1: '可租', 2: '已租', 0: '不可租' }
      return map[status] || '未知'
    },
    resetSearch() {
      this.roomList = []
      this.pageNum = 1
      this.finished = false
      this.loadRooms()
    },
    onSearch() {
      this.resetSearch()
    },
    async loadRooms() {
      this.loading = true
      try {
        let minPrice = null
        let maxPrice = null
        
        if (this.filterData.priceRange === 1) {
          maxPrice = 3000
        } else if (this.filterData.priceRange === 2) {
          minPrice = 3000
          maxPrice = 5000
        } else if (this.filterData.priceRange === 3) {
          minPrice = 5000
          maxPrice = 8000
        } else if (this.filterData.priceRange === 4) {
          minPrice = 8000
        }

        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          status: 1
        }

        if (this.filterData.roomType) {
          params.roomType = this.filterData.roomType
        }
        if (this.filterData.orientation) {
          params.orientation = this.filterData.orientation
        }

        const res = await getRoomPage({ ...params, minPrice, maxPrice })
        const records = res.data || []
        
        if (this.pageNum === 1) {
          this.roomList = records
        } else {
          this.roomList = [...this.roomList, ...records]
        }
        
        this.pageNum++
        this.finished = records.length < this.pageSize
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadRooms()
    },
    goBack() {
      this.$router.back()
    },
    goRoomDetail(id) {
      this.$router.push('/room/' + id)
    }
  }
}
</script>

<style lang="scss" scoped>
.search-container {
  min-height: 100vh;
  background-color: #f7f8fa;

  .filter-section {
    background-color: #fff;
    border-bottom: 1px solid #ebedf0;
  }

  .room-card {
    display: flex;
    padding: 15px;
    background-color: #fff;
    margin-bottom: 10px;

    .room-image {
      position: relative;
      width: 140px;
      height: 105px;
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

      .room-desc {
        font-size: 12px;
        color: #969799;
        margin-top: 5px;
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

      .room-price {
        margin-top: 8px;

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
    }
  }
}
</style>