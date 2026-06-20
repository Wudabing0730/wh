import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard/index.vue'),
        meta: { title: '数据大屏', menu: true }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/System/User.vue'),
        meta: { title: '用户管理', menu: true, perm: 'sys:user:list' }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/System/Role.vue'),
        meta: { title: '角色管理', menu: true, perm: 'sys:role:list' }
      },
      {
        path: 'system/permission',
        name: 'SystemPermission',
        component: () => import('@/views/System/Permission.vue'),
        meta: { title: '权限分配', menu: true, perm: 'sys:user:list' }
      },
      {
        path: 'base/category',
        name: 'BaseCategory',
        component: () => import('@/views/Base/Category.vue'),
        meta: { title: '产品类别', menu: true, perm: 'base:category:list' }
      },
      {
        path: 'base/location',
        name: 'BaseLocation',
        component: () => import('@/views/Base/Location.vue'),
        meta: { title: '库位管理', menu: true, perm: 'base:location:list' }
      },
      {
        path: 'base/product',
        name: 'BaseProduct',
        component: () => import('@/views/Base/Product.vue'),
        meta: { title: '产品信息', menu: true, perm: 'base:product:list' }
      },
      {
        path: 'inbound/order',
        name: 'InboundOrder',
        component: () => import('@/views/Inbound/Order.vue'),
        meta: { title: '入库管理', menu: true, perm: 'inbound:order:list' }
      },
      {
        path: 'outbound/order',
        name: 'OutboundOrder',
        component: () => import('@/views/Outbound/Order.vue'),
        meta: { title: '出库管理', menu: true, perm: 'outbound:order:list' }
      },
      {
        path: 'stock/current',
        name: 'StockCurrent',
        component: () => import('@/views/Stock/Current.vue'),
        meta: { title: '库存查询', menu: true, perm: 'query:stock' }
      },
      {
        path: 'stock/borrow',
        name: 'StockBorrow',
        component: () => import('@/views/Stock/Borrow.vue'),
        meta: { title: '借出还库', menu: true, perm: 'borrow:record:list' }
      },
      {
        path: 'stock/check',
        name: 'StockCheck',
        component: () => import('@/views/Stock/Check.vue'),
        meta: { title: '盘点管理', menu: true, perm: 'check:task:list' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const user = sessionStorage.getItem('user')
  if (to.path === '/login' && user) {
    next('/dashboard')
    return
  }
  if (to.path !== '/login' && !user) {
    next('/login')
    return
  }
  next()
})

export default router
