import type { RouteRecordRaw } from 'vue-router'

export const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'root',
    children: [],
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/build-in/login/index.vue'),
    meta: {
      title: 'Đăng nhập',
      withoutTab: true,
    },
  },
  {
    path: '/redirect',
    name: 'oauthRedirect',
    component: () => import('@/views/build-in/redirect/index.vue'),
    meta: {
      title: 'Redirect',
      requiresAuth: false,
      withoutTab: true,
      hide: true,
    },
  },
  {
    path: '/public',
    name: 'publicAccess',
    component: () => import('@/views/build-in/public-access/index.vue'),
    meta: {
      title: 'Public',
      requiresAuth: false,
      withoutTab: true,
    },
  },
  {
    path: '/customer',
    redirect: '/customer/home',
    children: [
      {
        path: 'home',
        name: 'customerHome',
        component: () => import('@/views/customer/trangchu/HomePage.vue'),
        meta: {
          title: 'Trang chủ - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'products',
        name: 'customerProducts',
        component: () => import('@/views/customer/ProductsPage.vue'),
        meta: {
          title: 'Sản phẩm - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'taikhoan',
        component: () => import('@/views/customer/taikhoan/TaiKhoan.vue'),
        children: [
          {
            path: '',
            name: 'customerProfile',
            component: () => import('@/views/customer/taikhoan/components/Profile.vue'),
            meta: {
              title: 'Tài khoản của tôi',
              requiresAuth: false,
            },
          },
          {
            path: 'doi-mat-khau',
            name: 'customerChangePassword',
            component: () => import('@/views/customer/taikhoan/components/ChangePassword.vue'),
            meta: {
              title: 'Đổi mật khẩu',
              requiresAuth: false,
            },
          },
        ],
      },
    ],
  },
  {
    path: '/not-found',
    name: 'not-found',
    component: () => import('@/views/build-in/not-found/index.vue'),
    meta: {
      title: 'Not Found',
      icon: 'icon-park-outline:ghost',
      withoutTab: true,
    },
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/build-in/not-found/index.vue'),
    name: 'not-founds',
    meta: {
      title: 'Not-found',
      icon: 'icon-park-outline:ghost',
      withoutTab: true,
    },
  },
]
