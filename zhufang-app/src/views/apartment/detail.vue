<template>
  <div class="apartment-detail-container">
    <van-nav-bar
      title="公寓详情"
      left-arrow
      @click-left="goBack"
    />

    <van-swipe class="apartment-swipe" :autoplay="3000" indicator-color="white">
      <van-swipe-item v-for="(img, index) in images" :key="index">
        <img :src="img" alt="">
      </van-swipe-item>
    </van-swipe>

    <van-cell-group>
      <van-cell title="公寓名称" :value="apartment.apartmentName" />
      <van-cell title="地址" :value="apartment.address" />
      <van-cell title="城市">
        <template #value>
          {{ apartment.province }} {{ apartment.city }} {{ apartment.district }}
        </template>
      </van-cell>
      <van-cell title="房间总数">
        <template #value>
          共 <span class="text-primary">{{ apartment.totalRooms || 0 }}</span> 间
        </template>
      </van-cell>
      <van-cell title="可租房间">
        <template #value>
          <span class="text-success">{{ apartment.availableRooms || 0 }}</span> 间可租
        </template>
      </van-cell>
      <van-cell title="价格范围">
        <template #value>
          <span class="text-danger">¥{{ apartment.minPrice || 0 }}</span> - 
          <span class="text-danger">¥{{ apartment.maxPrice || 0 }}</span>/月
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="公寓描述" v-if="apartment.description">
      <van-cell>
        <template #default>
          <div class="description">{{ apartment.description }}</div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group title="交通信息" v-if="apartment.traffic">
      <van-cell>
        <template #default>
          <div class="description">{{ apartment.traffic }}</div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group>
      <van-cell title="查看房间" is-link @click="goRoomList">
        <template #value>
          查看可租房源
        </template>
      </van-cell>
    </van-cell-group>
  </div>
</template>

<script>
import { getApartmentDetail } from '@/api/apartment'

export default {
  name: 'ApartmentDetail',
  data() {
    return {
      apartment: {},
      images: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20building%20exterior&image_size=landscape_16_9',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20lobby%20interior&image_size=landscape_16_9',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20apartment%20garden&image_size=landscape_16_9'
      ]
    }
  },
  mounted() {
    this.loadApartmentDetail()
  },
  methods: {
    async loadApartmentDetail() {
      const id = this.$route.params.id
      try {
        const res = await getApartmentDetail(id)
        this.apartment = res.data || {}
      } catch (error) {
        console.error(error)
      }
    },
    goRoomList() {
      this.$router.push({
        path: '/search',
        query: { apartmentId: this.apartment.id }
      })
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.apartment-detail-container {
  padding-bottom: 20px;
  background-color: #f7f8fa;

  .apartment-swipe {
    height: 220px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .description {
    font-size: 14px;
    color: #646566;
    line-height: 1.8;
  }

  .text-primary {
    color: #1989fa;
  }

  .text-success {
    color: #07c160;
  }

  .text-danger {
    color: #ee0a24;
  }
}
</style>