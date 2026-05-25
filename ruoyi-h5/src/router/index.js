import Vue from 'vue'
import Router from 'vue-router'
import { getStudentToken } from '@/utils/auth'

Vue.use(Router)

const router = new Router({
  mode: 'hash',
  routes: [
    {
      path: '/',
      redirect: '/student/home'
    },
    {
      path: '/student/login',
      component: () => import('@/views/student/login')
    },
    {
      path: '/student/forgot-password',
      component: () => import('@/views/student/forgotPassword')
    },
    {
      path: '/student/register',
      component: () => import('@/views/student/register')
    },
    {
      path: '/invite/register',
      component: () => import('@/views/student/inviteRegister')
    },
    {
      path: '/student/home',
      component: () => import('@/views/student/home')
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
      component: () => import('@/views/student/success'),
      meta: { requiresStudentAuth: true }
    },
    {
      path: '/student/profile',
      component: () => import('@/views/student/profile'),
      meta: { requiresStudentAuth: true }
    },
    {
      path: '/student/profile/edit',
      component: () => import('@/views/student/profileEdit'),
      meta: { requiresStudentAuth: true }
    },
    {
      path: '/student/favorites',
      component: () => import('@/views/student/favorites'),
      meta: { requiresStudentAuth: true }
    },
    {
      path: '/student/lead',
      component: () => import('@/views/student/lead'),
      meta: { requiresStudentAuth: true }
    },
    {
      path: '/student/bind-referrer',
      component: () => import('@/views/student/bindReferrer'),
      meta: { requiresStudentAuth: true }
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

router.beforeEach((to, from, next) => {
  if (to.matched.some(record => record.meta.requiresStudentAuth) && !getStudentToken()) {
    next({
      path: '/student/login',
      query: {
        redirect: to.fullPath,
        code: to.query.code
      }
    })
    return
  }
  next()
})

export default router
