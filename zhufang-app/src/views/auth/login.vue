<template>
  <div class="login-container">
    <div class="logo-section">
      <van-icon name="home" size="80" color="#1989fa" />
      <h1>租房平台</h1>
      <p>让租房更简单</p>
    </div>

    <van-form @submit="handleLogin">
      <van-field
        v-model="form.username"
        name="username"
        label="账号"
        placeholder="请输入手机号或用户名"
        :rules="[{ required: true, message: '请输入账号' }]"
      />
      <van-field
        v-model="form.password"
        type="password"
        name="password"
        label="密码"
        placeholder="请输入密码"
        :rules="[{ required: true, message: '请输入密码' }]"
      />
      
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          登录
        </van-button>
      </div>
    </van-form>

    <div class="bottom-links">
      <span @click="goRegister">注册账号</span>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: '',
        userType: 1
      },
      loading: false
    }
  },
  methods: {
    async handleLogin(values) {
      this.loading = true
      try {
        const res = await login(this.form)
        const { token, userId, username, userType } = res.data
        
        localStorage.setItem('token', token)
        this.$store.dispatch('login', {
          token,
          userInfo: { userId, username, userType }
        })
        
        this.$toast.success('登录成功')
        
        const redirect = this.$route.query.redirect
        if (redirect) {
          this.$router.push(redirect)
        } else {
          this.$router.push('/home')
        }
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    goRegister() {
      this.$router.push('/register')
    }
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1989fa 0%, #6dd5ed 100%);
  padding: 40px 20px;

  .logo-section {
    text-align: center;
    padding: 40px 0;

    h1 {
      color: #fff;
      font-size: 24px;
      margin-top: 20px;
    }

    p {
      color: rgba(255, 255, 255, 0.8);
      font-size: 14px;
      margin-top: 10px;
    }
  }

  .van-form {
    background-color: #fff;
    border-radius: 12px;
    padding: 20px 0;
  }

  .bottom-links {
    text-align: center;
    margin-top: 30px;

    span {
      color: #fff;
      font-size: 14px;
      text-decoration: underline;
    }
  }
}
</style>