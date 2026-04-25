<template>
  <div class="favorite-container">
    <van-nav-bar
      title="我的收藏"
      left-arrow
      @click-left="goBack"
    />

    <van-list
      v-model="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <div
        v-for="item in favoriteList"
        :key="item.id"
        class="favorite-card"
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
          <div class="room-tags">
            <span>{{ item.price }}元/月</span>
          </div>
          <div class="room-bottom">
            <div class="room-price">
              <span class="price">¥{{ item.price }}</span>
              <span class="unit">/月</span>
            </div>
            <van-icon
              name="close"
              size="18"
              color="#969799"
              @click.stop="removeFavorite(item)"
            />
          </div>
        </div>
      </div>
    </van-list>

    <van-empty v-if="!loading && favoriteList.length === 0" description="暂无收藏">
      <template #description>
        <p>暂无收藏的房源</p>
        <van-button type="primary" size="small" @click="goSearch">去逛逛</van-button>
      </template>
    </van-empty>
  </div>
</template>

<script>
import { getMyFavorites, removeFavorite } from '@/api/favorite'

export default {
  name: 'Favorite',
  data() {
    return {
      favoriteList: [],
      loading: false,
      finished: false,
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20room%20interior&image_size=square_hd'
    }
  },
  activated() {
    this.loadFavorites()
  },
  mounted() {
    this.loadFavorites()
  },
  methods: {
    async loadFavorites() {
      if (this.loading) return
      
      this.loading = true
      try {
        const res = await getMyFavorites()
        const newData = res.data || []
        
        if (this.favoriteList.length === 0) {
          this.favoriteList = newData
        } else {
          this.favoriteList.splice(0, this.favoriteList.length, ...newData)
        }
        
        this.finished = true
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    onLoad() {
      this.loadFavorites()
    },
    goRoomDetail(roomId) {
      this.$router.push('/room/' + roomId)
    },
    async removeFavorite(item) {
      try {
        await this.$dialog.confirm({
          title: '提示',
          message: '确定要取消收藏吗？'
        })
        await removeFavorite(item.id)
        this.$toast.success('已取消收藏')
        
        const index = this.favoriteList.findIndex(i => i.id === item.id)
        if (index > -1) {
          this.favoriteList.splice(index, 1)
        }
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
.favorite-container {
  min-height: 100vh;
  background-color: #f7f8fa;

  .favorite-card {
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

      .room-tags {
        margin-top: 5px;
        font-size: 13px;
        color: #969799;
      }

      .room-bottom {
        display: flex;
        justify-content: space-between;
        align-items: center;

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
      }
    }
  }
}
</style>