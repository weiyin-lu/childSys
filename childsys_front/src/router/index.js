import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'member/list',
        name: 'MemberList',
        component: () => import('../views/member/list.vue'),
        meta: { title: '会员列表', icon: 'UserFilled' }
      },
      {
        path: 'member/detail/:id',
        name: 'MemberDetail',
        component: () => import('../views/member/detail.vue'),
        meta: { title: '会员详情' }
      },
      {
        path: 'member/hours',
        name: 'MemberHours',
        component: () => import('../views/member/hours.vue'),
        meta: { title: '课时管理' }
      },
      {
        path: 'member/parents',
        name: 'MemberParents',
        component: () => import('../views/member/parents.vue'),
        meta: { title: '家长管理' }
      },
      {
        path: 'course/list',
        name: 'CourseList',
        component: () => import('../views/course/list.vue'),
        meta: { title: '课程列表', icon: 'Calendar' }
      },
      {
        path: 'course/detail/:id',
        name: 'CourseDetail',
        component: () => import('../views/course/detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'course/schedule',
        name: 'CourseSchedule',
        component: () => import('../views/course/schedule.vue'),
        meta: { title: '排课管理' }
      },
      {
        path: 'course/booking',
        name: 'CourseBooking',
        component: () => import('../views/course/booking.vue'),
        meta: { title: '课程预约' }
      },
      {
        path: 'material/list',
        name: 'MaterialList',
        component: () => import('../views/material/list.vue'),
        meta: { title: '物资列表', icon: 'Box' }
      },
      {
        path: 'material/detail/:id',
        name: 'MaterialDetail',
        component: () => import('../views/material/detail.vue'),
        meta: { title: '物资详情' }
      },
      {
        path: 'material/stock',
        name: 'MaterialStock',
        component: () => import('../views/material/stock.vue'),
        meta: { title: '库存管理' }
      },
      {
        path: 'material/repair',
        name: 'MaterialRepair',
        component: () => import('../views/material/repair.vue'),
        meta: { title: '维修管理' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('../views/user/index.vue'),
        meta: { title: '账号管理', icon: 'Setting' }
      },
      {
        path: 'supplier',
        name: 'Supplier',
        component: () => import('../views/supplier/index.vue'),
        meta: { title: '供应商管理', icon: 'OfficeBuilding' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
