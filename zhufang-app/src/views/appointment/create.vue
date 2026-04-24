<template>
  <div class="create-appointment-container">
    <van-nav-bar
      title="预约看房"
      left-arrow
      @click-left="goBack"
    />

    <van-form @submit="handleSubmit">
      <van-cell-group>
        <van-field
          v-model="form.contactName"
          name="contactName"
          label="联系人"
          placeholder="请输入联系人姓名"
          :rules="[{ required: true, message: '请输入联系人姓名' }]"
        />
        <van-field
          v-model="form.contactPhone"
          name="contactPhone"
          label="联系电话"
          placeholder="请输入联系电话"
          :rules="[
            { required: true, message: '请输入联系电话' },
            { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
          ]"
        />
      </van-cell-group>

      <van-cell-group>
        <van-cell title="选择日期" is-link>
          <template #value>
            <span :class="{ 'placeholder-text': !form.appointmentDate }">
              {{ form.appointmentDate || '请选择日期' }}
            </span>
          </template>
          @click="showDatePicker = true"
        </van-cell>
        <van-field
          v-model="form.appointmentTime"
          name="appointmentTime"
          label="选择时间"
          placeholder="请选择时间段"
          readonly
          @click="showTimePicker = true"
        />
      </van-cell-group>

      <van-cell-group>
        <van-field
          v-model="form.remark"
          name="remark"
          label="备注"
          type="textarea"
          placeholder="请输入备注（选填）"
          :rows="3"
          maxlength="200"
          show-word-limit
        />
      </van-cell-group>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          提交预约
        </van-button>
      </div>
    </van-form>

    <van-popup
      v-model:show="showDatePicker"
      position="bottom"
      round
    >
      <van-datetime-picker
        v-model="currentDate"
        type="date"
        title="选择日期"
        :min-date="minDate"
        :max-date="maxDate"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup
      v-model:show="showTimePicker"
      position="bottom"
      round
    >
      <van-picker
        :columns="timeOptions"
        title="选择时间段"
        @confirm="onTimeConfirm"
        @cancel="showTimePicker = false"
      />
    </van-popup>
  </div>
</template>

<script>
import { createAppointment } from '@/api/appointment'

export default {
  name: 'CreateAppointment',
  data() {
    return {
      form: {
        contactName: '',
        contactPhone: '',
        appointmentDate: '',
        appointmentTime: '',
        remark: '',
        roomId: null,
        apartmentId: null
      },
      loading: false,
      showDatePicker: false,
      showTimePicker: false,
      currentDate: new Date(),
      minDate: new Date(),
      maxDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
      timeOptions: [
        '09:00-10:00',
        '10:00-11:00',
        '11:00-12:00',
        '14:00-15:00',
        '15:00-16:00',
        '16:00-17:00',
        '17:00-18:00'
      ]
    }
  },
  mounted() {
    const { roomId, apartmentId } = this.$route.query
    if (roomId) {
      this.form.roomId = Number(roomId)
    }
    if (apartmentId) {
      this.form.apartmentId = Number(apartmentId)
    }
  },
  methods: {
    onDateConfirm(value) {
      const year = value.getFullYear()
      const month = String(value.getMonth() + 1).padStart(2, '0')
      const day = String(value.getDate()).padStart(2, '0')
      this.form.appointmentDate = `${year}-${month}-${day}`
      this.showDatePicker = false
    },
    onTimeConfirm({ selectedOptions }) {
      this.form.appointmentTime = selectedOptions[0].text
      this.showTimePicker = false
    },
    async handleSubmit(values) {
      if (!this.form.appointmentDate) {
        this.$toast.fail('请选择日期')
        return
      }
      if (!this.form.appointmentTime) {
        this.$toast.fail('请选择时间段')
        return
      }

      this.loading = true
      try {
        const res = await createAppointment(this.form)
        if (res.data) {
          this.$toast.success('预约成功')
          setTimeout(() => {
            this.$router.push('/appointment/list')
          }, 1500)
        }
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
.create-appointment-container {
  min-height: 100vh;
  background-color: #f7f8fa;

  .placeholder-text {
    color: #c8c9cc;
  }
}
</style>