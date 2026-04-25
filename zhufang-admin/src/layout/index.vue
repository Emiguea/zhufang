<template>
  <el-container class="layout-container">
    <el-aside :width="sidebarWidth" class="sidebar">
      <div class="logo">
        <span class="logo-text" v-show="!sidebarCollapsed">租房管理系统</span>
        <span class="logo-text" v-show="sidebarCollapsed">租房</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="sidebarCollapsed"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-s-home"></i>
          <span slot="title">首页</span>
        </el-menu-item>
        
        <el-submenu index="/house">
          <template slot="title">
            <i class="el-icon-office-building"></i>
            <span>房源管理</span>
          </template>
          <el-menu-item index="/house/apartment">
            <i class="el-icon-building"></i>
            <span slot="title">公寓管理</span>
          </el-menu-item>
          <el-menu-item index="/house/room">
            <i class="el-icon-s-home"></i>
            <span slot="title">房间管理</span>
          </el-menu-item>
          <el-menu-item index="/house/attribute">
            <i class="el-icon-setting"></i>
            <span slot="title">属性配置</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="/appointment">
          <template slot="title">
            <i class="el-icon-date"></i>
            <span>预约管理</span>
          </template>
          <el-menu-item index="/appointment/list">
            <i class="el-icon-s-order"></i>
            <span slot="title">看房预约</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="/lease">
          <template slot="title">
            <i class="el-icon-s-contract"></i>
            <span>租约管理</span>
          </template>
          <el-menu-item index="/lease/contract">
            <i class="el-icon-document"></i>
            <span slot="title">租约列表</span>
          </el-menu-item>
          <el-menu-item index="/lease/audit">
            <i class="el-icon-s-check"></i>
            <span slot="title">租约审批</span>
          </el-menu-item>
          <el-menu-item index="/lease/payment">
            <i class="el-icon-money"></i>
            <span slot="title">租金管理</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="/system">
          <template slot="title">
            <i class="el-icon-setting"></i>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <i
            :class="sidebarCollapsed ? 'el-icon-s-fold' : 'el-icon-s-unfold'"
            class="collapse-icon"
            @click="toggleSidebar"
          ></i>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
            >
              {{ item.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <i class="el-icon-user"></i>
              {{ userInfo?.nickname || userInfo?.username || '管理员' }}
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog
      title="修改密码"
      :visible.sync="passwordDialogVisible"
      width="400px"
      @close="resetPasswordForm"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="80px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入原密码"
          ></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="请输入新密码"
          ></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="passwordDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleUpdatePassword">确 定</el-button>
      </span>
    </el-dialog>
  </el-container>
</template>

<script>
import { mapState, mapGetters } from 'vuex'
import { updatePassword, logout } from '@/api/auth'

export default {
  name: 'Layout',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    return {
      passwordDialogVisible: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    ...mapState(['sidebarCollapsed', 'userInfo']),
    ...mapGetters(['isLoggedIn']),
    sidebarWidth() {
      return this.sidebarCollapsed ? '64px' : '220px'
    },
    activeMenu() {
      return this.$route.path
    },
    breadcrumbs() {
      return this.$route.matched.filter(item => item.meta?.title)
    }
  },
  methods: {
    toggleSidebar() {
      this.$store.dispatch('toggleSidebar')
    },
    handleCommand(command) {
      switch (command) {
        case 'profile':
          break
        case 'password':
          this.passwordDialogVisible = true
          break
        case 'logout':
          this.handleLogout()
          break
      }
    },
    async handleUpdatePassword() {
      try {
        await this.$refs.passwordFormRef.validate()
        await updatePassword(this.passwordForm.oldPassword, this.passwordForm.newPassword)
        this.$message.success('密码修改成功')
        this.passwordDialogVisible = false
        this.handleLogout()
      } catch (error) {
        console.error(error)
      }
    },
    resetPasswordForm() {
      this.$refs.passwordFormRef?.resetFields()
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    },
    async handleLogout() {
      try {
        await logout()
      } catch (error) {
        console.error(error)
      } finally {
        this.$store.dispatch('logout')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #263445;
    border-bottom: 1px solid #1f2d3d;

    .logo-text {
      color: #fff;
      font-size: 18px;
      font-weight: bold;
    }
  }

  .el-menu {
    border-right: none;
  }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;

    .collapse-icon {
      font-size: 20px;
      cursor: pointer;
      margin-right: 20px;
    }
  }

  .header-right {
    .user-info {
      cursor: pointer;
      color: #606266;
    }
  }
}

.main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>