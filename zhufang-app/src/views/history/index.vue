<template>
  <div class="history-container">
    <van-nav-bar
      title="浏览历史"
      left-arrow
      @click-left="goBack"
      :right-text="historyList.length > 0 ? '清空' : ''"
      @click-right="clearHistory"
    />

    <van-list
      v-model="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <div
        v-for="item in historyList"
        :key="item.id"
        class="history-card"
        @click="goRoomDetail(item.roomId)"
      >
        <div class="room-image">
          <img
            :src="item.coverImage || defaultImage"
            :alt="item.roomNumber"
          />
        </div>
        <div class="room-info">
          <div class="room-title">{{ item.apartmentName || '公寓' }} - {{ item.roomNumber }}</div>
          <div class="room-price">
            <span class="price">¥{{ item.price }}</span>
            <span class="unit">/月</span>
          </div>
          <div class="browse-time">
            浏览于 {{ formatTime(item.browseTime) }}
          </div>
        </div>
      </div>
    </van-list>

    <van-empty v-if="!loading && historyList.length === 0" description="暂无浏览记录">
      <template #description>
        <p>暂无浏览记录</p>
        <van-button type="primary" size="small" @click="goSearch">去逛逛</van-button>
      </template>
    </van-empty>
  </div>
</template>

<script>
import { getMyHistory, clearHistory as clearAllHistory } from '@/api/history'
import dayjs from 'dayjs'

export default {
  name: 'History',
  data() {
    return {
      historyList: [],
      loading: false,
      finished: false,
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20room%20interior&image_size=square_hd'
    }
  },
  activated() {
    this.loadHistory()
  },
  mounted() {
    this.loadHistory()
  },
  methods: {
    formatTime(time) {
      if (!time) return ''
      return dayjs(time).format('MM-DD HH:mm')
    },
    async loadHistory() {
      if (this.loading) return
      
      this.loading = true
      try {
        const res = await getMyHistory()
        const newData = res.data || []
        
        if (this.historyList.length === 0) {
          this.historyList = newData
        } else {
          this.historyList.splice(0, this.historyList.length, ...newData)
        }
        
        this.finished = true
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadHistory()
    },
    goRoomDetail(roomId) {
      this.$router.push('/room/' + roomId)
    },
    async clearHistory() {
      try {
        await this.$dialog.confirm({
          title: '提示',
          message: '确定要清空浏览历史吗？'
        })
        await clearAllHistory()
        this.$toast.success('已清空历史记录')
        this.historyList.splice(0, this.historyList.length)
      } catch (error) {
        console.log(error)
      }
    },
    goSearch() {
      this.$router.push('/search')
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.history-container {
  min-height: 100vh;
  background-color: #f7f8fa;

  .history-card {
    display: flex;
    padding: 15px;
    background-color: #fff;
    margin-bottom: 1px;

    .room-image {
      width: 120px;
      height: 90px;
      flex-shrink: 0;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 4px;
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

      .room-price {
        .price {
          font-size: 16px;
          color: #ee0a24;
          font-weight: bold;
        }

        .unit {
          font-size: 12px;
          color: #969799;
        }
      }

      .browse-time {
        font-size: 12px;
        color: #c8c9cc;
      }
    }
  }
}
</style>