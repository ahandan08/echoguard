import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/DashboardView.vue'
import StatisticsView from '../views/StatisticsView.vue'
import AlertsView from '../views/AlertsView.vue'
import HelpView from '../views/HelpView.vue'
import WarnungView from '../views/WarnungView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: HomeView,
    },
    {
      path: '/statistics',
      name: 'statistics',
      component: StatisticsView,
    },
    {
      path: '/alerts',
      name: 'alerts',
      component: AlertsView,
    },
    {
      path: '/help',
      name: 'help',
      component: HelpView,
    },
    {
      path: '/liveView',
      name: 'liveView',
      component: () => import('../views/DashboardView.vue'),
    },

    {
      path:'/warning',
      name :'warning',
      component:WarnungView.vue,


    }
  ],
})

export default router
