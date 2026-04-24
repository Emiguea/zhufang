<template>
  <div class="register-container">
    <van-nav-bar
      title="注册"
      left-arrow
      @click-left="goBack"
    />

    <van-form @submit="handleRegister">
      <van-field
        v-model="form.phone"
        name="phone"
        label="手机号"
        placeholder="请输入手机号"
        :rules="[
          { required: true, message: '请输入手机号' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
        ]"
      />
      <van-field
        v-model="form.nickname"
        name="nickname"
        label="昵称"
        placeholder="请输入昵称（选填）"
      />
      <van-field
        v-model="form.password"
        type="password"
        name="password"
        label="密码"
        placeholder="请输入密码"
        :rules="[{ required: true, message: '请输入密码' }]"
      />
      <van-field
        v-model="form.confirmPassword"
        type="password"
        name="confirmPassword"
        label="确认密码"
        placeholder="请再次输入密码"
        :rules="[{ required: true, message: '请确认密码' }]"
      />
      
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          注册
        </van-button>
      </div>
    </van-form>

    <div class="bottom-links">
      已有账号？<span @click="goLogin">立即登录</span>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/auth'

export default {
  name: 'Register',
  data() {
    return {
      form: {
        phone: '',
        nickname: '',
        password: '',
        confirmPassword: ''
      },
      loading: false
    }
  },
  methods: {
    async handleRegister(values) {
      if (this.form.password !== this.form.confirmPassword) {
        this.$toast.fail('两次密码输入不一致')
        return
      }

      this.loading = true
      try {
        const res = await register({
          phone: this.form.phone,
          nickname: this.form.nickname,
          password: this.form.password
        })
        
        if (res.data) {
          this.$toast.success('注册成功')
          this.$router.push('/login')
        }
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    goBack() {
      this.$router.back()
    },
    goLogin() {
      this.$router.push('/login')
    }
  }
}
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  background-color: #f7f8fa;

  .van-form {
    background-color: #fff;
  }

  .bottom-links {
    text-align: center;
    margin-top: 30px;
    color: #969799;
    font-size: 14px;

    span {
      color: #1989fa;
    }
  }
}
</style>