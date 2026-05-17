import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
//import StatisticsView from '../views/StatisticsView.vue'
import ImpressumView from '../views/ImpressumView.vue'
import HelpView from '../views/HelpView.vue'
import WarnungView from '../views/WarnungView.vue'
import DatenschutzView from '../views/DatenschutzView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: DashboardView,
    },
   /** {
      path: '/statistics',
      name: 'statistics',
      component: StatisticsView,
    }, */
    {
      path: '/alerts',
      name: 'alerts',
      component: WarnungView,
    },
    {
      path: '/help',
      name: 'help',
      component: HelpView,
    },
    {
      path: '/impressum',
      name: 'impressum',
      component: ImpressumView,
    },
    {
      path: '/datenschutz',
      name: 'datenschutz',
      component: DatenschutzView,
    }
  ],
})

export default router
