import { createRouter, createWebHistory } from 'vue-router'

const tokenStorageKey = import.meta.env.VITE_TOKEN_STORAGE_KEY ?? 'token'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/',
      name: 'layout',
      component: () => import('@/layouts/home/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/index/index.vue')
        },
        {
          path: 'links',
          name: 'links',
          component: () => import('@/views/link/index.vue')
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/profile/index.vue')
        },
        {
          path: '404',
          name: 'notfound',
          component: () => import('@/views/notfound/index.vue')
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404'
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem(tokenStorageKey)
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
