<template>
  <div class="profile-container">
    <div class="profile-header" v-if="isLoggedIn">
      <van-avatar
        :size="80"
        :src="userInfo.avatar"
      >
        <van-icon name="user" size="40" />
      </van-avatar>
      <div class="user-info">
        <div class="nickname">{{ userInfo.nickname || userInfo.username }}</div>
        <div class="phone">{{ userInfo.phone }}</div>
      </div>
    </div>

    <div class="profile-header not-logged" v-else @click="goLogin">
      <van-avatar :size="80">
        <van-icon name="user" size="40" />
      </van-avatar>
      <div class="login-prompt">点击登录</div>
    </div>

    <van-cell-group class="menu-group">
      <van-cell title="我的收藏" is-link @click="goFavorite" icon="star-o" />
      <van-cell title="浏览历史" is-link @click="goHistory" icon="clock-o" />
      <van-cell title="修改密码" is-link @click="goPassword" icon="lock" v-if="isLoggedIn" />
    </van-cell-group>

    <van-cell-group class="menu-group">
      <van-cell title="关于我们" is-link icon="info-o" />
      <van-cell title="联系客服" is-link icon="phone-o" />
      <van-cell title="意见反馈" is-link icon="edit" />
    </van-cell-group>

    <div class="logout-btn" v-if="isLoggedIn">
      <van-button block round type="danger" @click="handleLogout">退出登录</van-button>
    </div>

    <van-tabbar v-model="activeTab">
      <van-tabbar-item name="home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="appointment" icon="calendar-o">预约</van-tabbar-item>
      <van-tabbar-item name="contract" icon="orders-o">租约</van-tabbar-item>
      <van-tabbar-item name="profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script>
import { logout, getUserInfo } from '@/api/auth'

export default {
  name: 'Profile',
  data() {
    return {
      activeTab: 'profile',
      userInfo: {}
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('token')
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
  mounted() {
    this.loadUserInfo()
  },
  methods: {
    async loadUserInfo() {
      if (!this.isLoggedIn) return
      try {
        const res = await getUserInfo()
        this.userInfo = res.data || {}
      } catch (error) {
        console.error(error)
      }
    },
    goLogin() {
      this.$router.push('/login')
    },
    goFavorite() {
      if (this.isLoggedIn) {
        this.$router.push('/favorite')
      } else {
        this.$router.push('/login')
      }
    },
    goHistory() {
      if (this.isLoggedIn) {
        this.$router.push('/history')
      } else {
        this.$router.push('/login')
      }
    },
    goPassword() {
      this.$router.push('/password')
    },
    async handleLogout() {
      try {
        await this.$dialog.confirm({
          title: '提示',
          message: '确定要退出登录吗？'
        })
        
        await logout()
        this.$store.dispatch('logout')
        this.$toast.success('已退出登录')
        this.$router.push('/home')
      } catch (error) {
        console.log(error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-container {
  padding-bottom: 50px;
  background-color: #f7f8fa;

  .profile-header {
    background: linear-gradient(135deg, #1989fa 0%, #6dd5ed 100%);
    padding: 30px 20px;
    display: flex;
    align-items: center;

    &.not-logged {
      flex-direction: column;
      text-align: center;

      .login-prompt {
        margin-top: 15px;
        color: #fff;
        font-size: 16px;
      }
    }

    .user-info {
      margin-left: 15px;

      .nickname {
        font-size: 18px;
        font-weight: bold;
        color: #fff;
      }

      .phone {
        margin-top: 8px;
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;
      }
    }
  }

  .menu-group {
    margin-top: 10px;
  }

  .logout-btn {
    padding: 20px;
    margin-top: 20px;
  }
}
</style>