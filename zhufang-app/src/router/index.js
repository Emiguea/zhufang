import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页', showTabbar: true }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/search/index.vue'),
    meta: { title: '房源搜索', showTabbar: false }
  },
  {
    path: '/apartment/:id',
    name: 'ApartmentDetail',
    component: () => import('@/views/apartment/detail.vue'),
    meta: { title: '公寓详情', showTabbar: false }
  },
  {
    path: '/room/:id',
    name: 'RoomDetail',
    component: () => import('@/views/room/detail.vue'),
    meta: { title: '房间详情', showTabbar: false }
  },
  {
    path: '/appointment/create',
    name: 'CreateAppointment',
    component: () => import('@/views/appointment/create.vue'),
    meta: { title: '预约看房', showTabbar: false, requireAuth: true }
  },
  {
    path: '/appointment/list',
    name: 'AppointmentList',
    component: () => import('@/views/appointment/list.vue'),
    meta: { title: '我的预约', showTabbar: true }
  },
  {
    path: '/contract/list',
    name: 'ContractList',
    component: () => import('@/views/contract/list.vue'),
    meta: { title: '我的租约', showTabbar: true }
  },
  {
    path: '/contract/detail/:id',
    name: 'ContractDetail',
    component: () => import('@/views/contract/detail.vue'),
    meta: { title: '租约详情', showTabbar: false, requireAuth: true }
  },
  {
    path: '/favorite',
    name: 'Favorite',
    component: () => import('@/views/favorite/index.vue'),
    meta: { title: '我的收藏', showTabbar: true }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('@/views/history/index.vue'),
    meta: { title: '浏览历史', showTabbar: false }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/profile/index.vue'),
    meta: { title: '个人中心', showTabbar: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/login.vue'),
    meta: { title: '登录', showTabbar: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/register.vue'),
    meta: { title: '注册', showTabbar: false }
  },
  {
    path: '/password',
    name: 'Password',
    component: () => import('@/views/auth/password.vue'),
    meta: { title: '修改密码', showTabbar: false, requireAuth: true }
  }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.title) {
    document.title = to.meta.title
  }
  
  if (to.meta.requireAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router