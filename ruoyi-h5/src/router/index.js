import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

export default new Router({
  mode: 'hash',
  routes: [
    {
      path: '/',
      redirect: '/student/register'
    },
    {
      path: '/student/register',
      component: () => import('@/views/student/register')
    },
    {
      path: '/student/schools',
      component: () => import('@/views/student/schools')
    },
    {
      path: '/student/school/:schoolId',
      component: () => import('@/views/student/schoolDetail')
    },
    {
      path: '/student/success',
      component: () => import('@/views/student/success')
    },
    {
      path: '/referrer/login',
      component: () => import('@/views/referrer/login')
    },
    {
      path: '/referrer/dashboard',
      component: () => import('@/views/referrer/dashboard')
    },
    {
      path: '/referrer/promo',
      component: () => import('@/views/referrer/promo')
    },
    {
      path: '/referrer/students',
      component: () => import('@/views/referrer/students')
    }
  ]
})
