import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { publica: true }
  },
  {
    path: '/registro',
    name: 'registro',
    component: () => import('@/views/RegisterView.vue'),
    meta: { publica: true }
  },
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue')
  },
  {
    path: '/negocios',
    name: 'negocios',
    component: () => import('@/views/NegociosView.vue')
  },
  {
    path: '/promociones',
    name: 'promociones',
    component: () => import('@/views/PromocionesView.vue')
  },
  {
    path: '/publicaciones',
    name: 'publicaciones',
    component: () => import('@/views/PublicacionesView.vue')
  },
  {
    path: '/negocio/:id',
    name: 'negocio-detalle',
    component: () => import('@/views/VistaNegocioView.vue'),   // ⬅️ Vista de negocio
    props: true
  },
  {
    path: '/perfil',
    name: 'perfil',
    component: () => import('@/views/PerfilView.vue')      // ⬅️ Perfil del usuario
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const logueado = !!localStorage.getItem('usuario')
  if (!to.meta.publica && !logueado) {
    next({ name: 'login' })
  } else if (to.name === 'login' && logueado) {
    next({ name: 'home' })
  } else {
    next()
  }
})

export default router