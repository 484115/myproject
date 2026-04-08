import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout'
import store from "@/store";

export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/index'),
    hidden: true
  },
  {
    path: '/404',
    component: () => import('@/views/404'),
    hidden: true
  },
  //TODO 备份
  // {
  //   path: '/front',
  //   name: 'Front',
  //   component: () => import('@/views/front/Front'),
  //   children: [
  //     {path: 'train', name: '康复训练', component: () => import('@/views/front/train')},
  //     {path: 'bodyManage', name: '身体信息管理', component: () => import('@/views/front/bodyManage')},
  //     {path: 'index', name: '首页', component: () => import('@/views/front/index')},
  //     {path: 'plan', name: '康复计划', component: () => import('@/views/front/plan')},
  //     {path: 'RehabProgress', name: '康复进度', component: () => import('@/views/front/RehabProgress')},
  //     {path: 'test1', name: '身体信息上传', component: () => import('@/views/front/test1')},
  //     {path: 'test2', name: '身体信息', component: () => import('@/views/front/test2')},
  //     {path: 'test3', name: '康复类型', component: () => import('@/views/front/test3')},
  //     {path: 'test4', name: '健康知识', component: () => import('@/views/front/test4')},
  //     {path: 'keshihua', name: '身体变化可视化', component: () => import('@/views/front/keshihua')},
  //     // 新增的论坛相关路由
  //     { path: 'forum/index', name: '论坛首页', component: () => import('@/views/front/forum/index') },
  //     { path: 'forum/create', name: '发布新贴', component: () => import('@/views/front/forum/create') },
  //     { path: 'forum/my-topics', name: '我的帖子', component: () => import('@/views/front/forum/my-topics') },
  //     { path: 'forum/category', name: '我的帖子', component: () => import('@/views/front/forum/category') },
  //     { path: 'forum/layout', name: '布局', component: () => import('@/views/front/forum/layout') },
  //   ]
  // },
  {
    path: '/front',
    name: 'Front',
    hidden: true,
    component: () => import('@/views/front/Front'),
    children: [
      { path: 'train', name: '康复训练', component: () => import('@/views/front/train') },
      { path: 'bodyManage', name: '身体信息管理', component: () => import('@/views/front/bodyManage') },
      { path: 'index', name: '首页', component: () => import('@/views/front/index') },
      { path: 'plan', name: '康复计划', component: () => import('@/views/front/plan') },
      { path: 'RehabProgress', name: '康复进度', component: () => import('@/views/front/RehabProgress') },
      { path: 'test1', name: '身体信息上传', component: () => import('@/views/front/test1') },
      { path: 'test2', name: '身体信息', component: () => import('@/views/front/test2') },
      { path: 'test3', name: '康复类型', component: () => import('@/views/front/test3') },
      // { path: 'test4', name: '健康知识', component: () => import('@/views/front/test4') },
      { path: 'keshihua', name: '身体变化可视化', component: () => import('@/views/front/keshihua') },
      { path: 'zixun', name: '健康咨询', component: () => import('@/views/front/zixun') },
      // 新增的论坛布局路由
      {
        path: 'forum/layout',
        name: '布局',
        redirect: '/front/forum/layout/index', // 添加重定向到论坛首页
        component: () => import('@/views/front/forum/layout'),
        children: [
          { path: 'index', name: '论坛首页', component: () => import('@/views/front/forum/index') },
          { path: 'create', name: '发布新贴', component: () => import('@/views/front/forum/create') },
          { path: 'my-topics', name: '我的帖子', component: () => import('@/views/front/forum/my-topics') },
          { path: 'category/:id', name: '分类管理', component: () => import('@/views/front/forum/category') },
          { path: 'topic/:id', name: '帖子详情', component: () => import('@/views/front/forum/topic') },
        ],
      },
      { path: 'evaluation', name: '康复评估', component: () => import('@/views/front/evaluation') },
    ],
  },
  {
    path: '/',
    component: Layout,
    redirect: '/front/index',
    children: [{
      path: 'dashboard',
      name: 'Dashboard',
      component: () => import('@/views/dashboard/index'),
      meta: { title: '首页', icon: 'dashboard', affix: true }
    }]
  },
  {
    path: '/userInfo',
    name: '用户信息',
    component: () => import('@/views/userInfo.vue')
  },
  // 新增家庭信息路由
  // {
  //   path: '/family',
  //   component: Layout,
  //   redirect: '/family/members',
  //   name: 'Family',
  //   meta: {
  //     title: '家庭信息',
  //     icon: 'el-icon-house',
  //     roles: ['admin', 'family-admin']
  //   },
  //   children: [
  //     {
  //       path: 'members',
  //       name: 'FamilyMembers',
  //       component: () => import('@/views/family/members'),
  //       meta: { title: '家庭成员', icon: 'el-icon-user' }
  //     },
  //     {
  //       path: 'address',
  //       name: 'FamilyAddress',
  //       component: () => import('@/views/family/address'),
  //       meta: { title: '家庭地址', icon: 'el-icon-location' }
  //     },
  //   ]
  // },
  // 新增论坛路由
  {
    path: '/forum',
    component: Layout,
    redirect: '/forum/index',
    name: 'Forum',
    meta: {
      title: '社区论坛',
      icon: 'el-icon-chat-line-round',
      roles: ['admin', 'user']
    },
    children: [
      {
        path: 'index',
        name: 'ForumIndex',
        component: () => import('@/views/forum/index'),
        meta: { title: '论坛首页', icon: 'el-icon-menu' }
      },
      {
        path: 'category/:id',
        name: 'ForumCategory',
        component: () => import('@/views/forum/category'),
        hidden: true,
        meta: { title: '板块', activeMenu: '/forum/index' }
      },
      {
        path: 'topic/:id',
        name: 'ForumTopic',
        component: () => import('@/views/forum/topic'),
        hidden: true,
        meta: { title: '帖子详情', activeMenu: '/forum/index' }
      },
      {
        path: 'create',
        name: 'ForumCreate',
        component: () => import('@/views/forum/create'),
        meta: { title: '发布新帖', icon: 'el-icon-edit' }
      },
      {
        path: 'my-topics',
        name: 'ForumMyTopics',
        component: () => import('@/views/forum/my-topics'),
        meta: { title: '我的帖子', icon: 'el-icon-collection' }
      }
    ]
  },

  // 其他独立路由
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/register'),
    hidden: true,
    meta: { requiresAuth: false }
  },
  {
    path: '/detail',
    name: 'Detail',
    component: () => import('@/views/Detail/Detail'),
    hidden: true,
    meta: { requiresAuth: false }
  },
  {
    path: '/video',
    name: 'video',
    component: () => import('@/views/video/video'),
    hidden: true,
    meta: { requiresAuth: false }
  },
  {
    path: '/bodyChange/:id?',
    name: 'bodyChange',
    component: () => import('@/views/bodyChange'),
    hidden: true,
    meta: { requiresAuth: false }
  },
  {
    path: '/change_Password',
    name: 'Change_Password',
    component: () => import('@/views/Change_Password/Change_Password'),
    hidden: true,
    meta: { requiresAuth: false }
  },
  {
    path: '/chat',
    name: 'chat',
    component: () => import('@/views/Chat/chat'),
    hidden: true,
    meta: { requiresAuth: false }
  }
]
// console.log("哈哈哈哈哈哈哈哈哈哈哈哈哈哈哈哈哈哈",store.getters.roles)
// const userroles = store.getters.roles
// const roles=userroles[0]
// const roles='doctor'
// if (roles==='admin') {
//   constantRoutes.push({
//     path: '/',
//     component: Layout,
//     redirect: '/dashboard',
//     children: [{
//       path: 'dashboard',
//       name: 'Dashboard',
//       component: () => import('@/views/dashboard/index'),
//       meta: { title: '首页', icon: 'dashboard', affix: true }
//     }]
//   });
// }
// if (roles==='doctor') {
//   constantRoutes.push({
//     path: '/doctor',
//     component: Layout,
//     redirect: '/doctor/dashboard',
//     children: [{
//       path: 'dashboard',
//       name: 'DoctorDashboard',
//       component: () => import('@/views/doctor-dashboard/index'),
//       meta: { title: 'Doctor首页', icon: 'dashboard', affix: true, roles: ['doctor'] }
//     }]
//   });
// }
// if (roles==='normal') {
//   constantRoutes.push({
//     path: '/',
//     component: Layout,
//     redirect: '/dashboard',
//     children: [{
//       path: 'dashboard',
//       name: 'Dashboard',
//       component: () => import('@/views/dashboard/index'),
//       meta: { title: '首页', icon: 'dashboard', affix: true }
//     }]
//   });
// }

const createRouter = () => new Router({
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

const router = createRouter()

export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher
}

export default router
