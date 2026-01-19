import { createWebHistory, createRouter } from 'vue-router'
/* Layout */
import Layout from '@/layout'
import LayoutFront from '@/layout/LayoutFront'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                  // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                  // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                  // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/icons/svg
    breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
    activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
  }
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  {
    path: '/login',
    component: () => import('@/views/login'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register'),
    hidden: true
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import('@/views/error/404'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true
  },
  // ========== 前台门户页面 (LayoutFront)  ==========
  {
    path: '/',
    component: LayoutFront,
    hidden: true,
    redirect: '/index',
    children: [
      {
        path: '/index',
        component: () => import('@/views/portal/index'),
        name: 'PortalIndex',
        meta: { title: '首页', icon: 'dashboard', affix: true }
      }
    ]
  },
  // ========== 后台管理页面 (Layout) ==========
  {
    path: '/admin',
    component: Layout,
    redirect: '/admin/index',
    children: [
      {
        path: 'index',
        component: () => import('@/views/index'),
        name: 'Index',
        meta: { title: '管理看板', icon: 'dashboard', affix: true }
      }
    ]
  },
  {
    path: '/user',
    component: LayoutFront,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile/:activeTab?',
        component: () => import('@/views/system/user/profile/index'),
        name: 'Profile',
        meta: { title: '个人中心', icon: 'user' }
      }
    ]
  },
  // 个人中心-商品管理路由
  {
    path: '/member/goods',
    component: LayoutFront,
    hidden: true,
    redirect: '/member/goods/add',
    children: [
      {
        path: 'add',
        component: () => import('@/views/market/goods/publish'),
        name: 'GoodsPublish',
        meta: { title: '发布商品', activeMenu: '/user/profile' }
      },
      {
        path: 'edit/:goodsId(\\d+)',
        component: () => import('@/views/market/goods/publish'),
        name: 'GoodsEdit',
        meta: { title: '编辑商品', activeMenu: '/user/profile' }
      },
      {
        path: 'detail/:goodsId(\\d+)',
        component: () => import('@/views/market/goods/detail'),
        name: 'MyGoodsDetail',
        meta: { title: '商品详情', activeMenu: '/user/profile' }
      },
      {
        path: 'my/:goodsId(\\d+)',
        component: () => import('@/views/system/user/profile/myGoodsDetail'),
        name: 'MyGoodsDetailPage',
        meta: { title: '我的商品详情', activeMenu: '/user/profile' }
      }
    ]
  },
  // 求购大厅
  {
    path: '/market/demand',
    component: LayoutFront,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/market/demand/list'),
        name: 'DemandList',
        meta: { title: '求购大厅' }
      },
      {
        path: 'list',
        component: () => import('@/views/market/demand/list'),
        name: 'DemandListPage',
        meta: { title: '求购大厅' }
      },
      {
        path: 'publish',
        component: () => import('@/views/market/demand/list'),
        name: 'DemandPublish',
        meta: { title: '发布求购', showPublishDialog: true }
      }
    ]
  },
  // 闲置大厅 (前台用户页面)
  {
    path: '/market/goods',
    component: LayoutFront,
    hidden: true,
    redirect: '/market/goods/list',
    children: [
      {
        path: 'list',
        component: () => import('@/views/market/goods/list'),
        name: 'GoodsList',
        meta: { title: '闲置大厅' }
      },
      {
        path: 'publish',
        component: () => import('@/views/market/goods/publish'),
        name: 'GoodsPublishPage',
        meta: { title: '发布闲置' }
      }
    ]
  },
  // 商品大厅详情页（全平台可见）
  {
    path: '/mall/detail/:goodsId(\\d+)',
    component: LayoutFront,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/market/goods/detail'),
        name: 'MallGoodsDetail',
        meta: { title: '商品详情', activeMenu: '/market/goods/list' }
      }
    ]
  },
  // 订单详情页（登录用户可访问）
  {
    path: '/market/order/detail/:orderId(\\d+)',
    component: LayoutFront,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/market/order/detail.vue'),
        name: 'OrderDetail',
        meta: { title: '订单详情', activeMenu: '/user/profile' }
      }
    ]
  }
]

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes = [
  {
    path: '/system/user-auth',
    component: Layout,
    hidden: true,
    permissions: ['system:user:edit'],
    children: [
      {
        path: 'role/:userId(\\d+)',
        component: () => import('@/views/system/user/authRole'),
        name: 'AuthRole',
        meta: { title: '分配角色', activeMenu: '/system/user' }
      }
    ]
  },
  {
    path: '/system/role-auth',
    component: Layout,
    hidden: true,
    permissions: ['system:role:edit'],
    children: [
      {
        path: 'user/:roleId(\\d+)',
        component: () => import('@/views/system/role/authUser'),
        name: 'AuthUser',
        meta: { title: '分配用户', activeMenu: '/system/role' }
      }
    ]
  },
  {
    path: '/system/dict-data',
    component: Layout,
    hidden: true,
    permissions: ['system:dict:list'],
    children: [
      {
        path: 'index/:dictId(\\d+)',
        component: () => import('@/views/system/dict/data'),
        name: 'Data',
        meta: { title: '字典数据', activeMenu: '/system/dict' }
      }
    ]
  },
  {
    path: '/monitor/job-log',
    component: Layout,
    hidden: true,
    permissions: ['monitor:job:list'],
    children: [
      {
        path: 'index/:jobId(\\d+)',
        component: () => import('@/views/monitor/job/log'),
        name: 'JobLog',
        meta: { title: '调度日志', activeMenu: '/monitor/job' }
      }
    ]
  },
  {
    path: '/tool/gen-edit',
    component: Layout,
    hidden: true,
    permissions: ['tool:gen:edit'],
    children: [
      {
        path: 'index/:tableId(\\d+)',
        component: () => import('@/views/tool/gen/editTable'),
        name: 'GenEdit',
        meta: { title: '修改生成配置', activeMenu: '/tool/gen' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

export default router
