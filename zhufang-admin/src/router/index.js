import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/layout/index.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      }
    ]
  },
  {
    path: '/house',
    component: Layout,
    redirect: '/house/apartment',
    meta: { title: '房源管理', icon: 'el-icon-office-building' },
    children: [
      {
        path: 'apartment',
        name: 'Apartment',
        component: () => import('@/views/house/apartment.vue'),
        meta: { title: '公寓管理', icon: 'el-icon-building' }
      },
      {
        path: 'room',
        name: 'Room',
        component: () => import('@/views/house/room.vue'),
        meta: { title: '房间管理', icon: 'el-icon-s-home' }
      },
      {
        path: 'attribute',
        name: 'Attribute',
        component: () => import('@/views/house/attribute.vue'),
        meta: { title: '属性配置', icon: 'el-icon-setting' }
      }
    ]
  },
  {
    path: '/appointment',
    component: Layout,
    redirect: '/appointment/list',
    meta: { title: '预约管理', icon: 'el-icon-date' },
    children: [
      {
        path: 'list',
        name: 'AppointmentList',
        component: () => import('@/views/appointment/index.vue'),
        meta: { title: '看房预约', icon: 'el-icon-s-order' }
      }
    ]
  },
  {
    path: '/lease',
    component: Layout,
    redirect: '/lease/contract',
    meta: { title: '租约管理', icon: 'el-icon-s-contract' },
    children: [
      {
        path: 'contract',
        name: 'Contract',
        component: () => import('@/views/lease/contract.vue'),
        meta: { title: '租约列表', icon: 'el-icon-document' }
      },
      {
        path: 'audit',
        name: 'Audit',
        component: () => import('@/views/lease/audit.vue'),
        meta: { title: '租约审批', icon: 'el-icon-s-check' }
      },
      {
        path: 'payment',
        name: 'Payment',
        component: () => import('@/views/lease/payment.vue'),
        meta: { title: '租金管理', icon: 'el-icon-money' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'el-icon-setting' },
    children: [
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title + ' - 租房管理系统'
  }
  
  const token = localStorage.getItem('token')
  
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router