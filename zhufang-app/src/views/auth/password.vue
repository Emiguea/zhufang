<template>
  <div class="password-container">
    <van-nav-bar
      title="修改密码"
      left-arrow
      @click-left="goBack"
    />

    <van-form @submit="handleSubmit">
      <van-cell-group>
        <van-field
          v-model="form.oldPassword"
          type="password"
          label="原密码"
          placeholder="请输入原密码"
          :rules="[{ required: true, message: '请输入原密码' }]"
        />
        <van-field
          v-model="form.newPassword"
          type="password"
          label="新密码"
          placeholder="请输入新密码"
          :rules="[{ required: true, message: '请输入新密码' }]"
        />
        <van-field
          v-model="form.confirmPassword"
          type="password"
          label="确认密码"
          placeholder="请再次输入新密码"
          :rules="[{ required: true, message: '请确认新密码' }]"
        />
      </van-cell-group>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          确认修改
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script>
import { updatePassword } from '@/api/auth'

export default {
  name: 'Password',
  data() {
    return {
      loading: false,
      form: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }
  },
  methods: {
    async handleSubmit(values) {
      if (this.form.newPassword !== this.form.confirmPassword) {
        this.$toast.fail('两次密码输入不一致')
        return
      }

      this.loading = true
      try {
        await updatePassword(this.form.oldPassword, this.form.newPassword)
        this.$toast.success('密码修改成功')
        
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$store.dispatch('logout')
        
        setTimeout(() => {
          this.$router.replace('/login')
        }, 1500)
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.password-container {
  min-height: 100vh;
  background-color: #f7f8fa;
}
</style>