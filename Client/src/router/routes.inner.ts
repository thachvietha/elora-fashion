import type { RouteRecordRaw } from 'vue-router'
import Layout from '@/layouts/index.vue'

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
        path: 'products/:id',
        name: 'customerProductDetail',
        component: () => import('@/views/customer/ProductDetail.vue'),
        meta: {
          title: 'Chi tiết sản phẩm - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'cart',
        name: 'customerCart',
        component: () => import('@/views/customer/CartPage.vue'),
        meta: {
          title: 'Giỏ hàng - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'account',
        name: 'customerAccount',
        component: () => import('@/views/customer/AccountPage.vue'),
        meta: {
          title: 'Tài khoản - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'orders',
        name: 'customerOrders',
        component: () => import('@/views/customer/OrdersPage.vue'),
        meta: {
          title: 'Lịch sử đơn hàng - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'donhang',
        name: 'customerDonHang',
        component: () => import('@/views/customer/OrdersPage.vue'),
        meta: {
          title: 'Lịch sử đơn hàng - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'donhang/:id',
        name: 'customerDonHangDetail',
        component: () => import('@/views/customer/OrderDetailPage.vue'),
        meta: {
          title: 'Chi tiết đơn hàng - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'checkout',
        name: 'customerCheckout',
        component: () => import('@/views/customer/CheckoutPage.vue'),
        meta: {
          title: 'Thanh toán - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'checkout/result',
        name: 'customerCheckoutResult',
        component: () => import('@/views/customer/CheckoutResultPage.vue'),
        meta: {
          title: 'Kết quả thanh toán - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'tin-tuc',
        name: 'customerNews',
        component: () => import('@/views/customer/TinTucPage.vue'),
        meta: {
          title: 'Tin tức - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'lien-he',
        name: 'customerContact',
        component: () => import('@/views/customer/LienHePage.vue'),
        meta: {
          title: 'Liên hệ - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'goi-y',
        name: 'customerGoiY',
        component: () => import('@/views/customer/GoiYPage.vue'),
        meta: {
          title: 'Gợi ý thời trang - Elora Fashion',
          requiresAuth: false,
          withoutTab: true,
        },
      },
      {
        path: 'tra-cuu-don-hang',
        name: 'customerOrderLookup',
        component: () => import('@/views/customer/TraCuuDonHangPage.vue'),
        meta: {
          title: 'Tra cứu đơn hàng - Elora Fashion',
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
  // {
  //   path: '/customer/login',
  //   name: 'customerLogin',
  //   component: () => import('@/views/customer/login/Login.vue'),
  //   meta: {
  //     title: 'Đăng nhập khách hàng',
  //     withoutTab: true,
  //     requiresAuth: false,
  //   },
  // },
  // {
  //   path: '/customer/register',
  //   name: 'customerRegister',
  //   component: () => import('@/views/customer/login/Register.vue'),
  //   meta: {
  //     title: 'Đăng ký khách hàng',
  //     withoutTab: true,
  //     requiresAuth: false,
  //   },
  // },
  // {
  //   path: '/customer/forgot-password',
  //   name: 'customerForgotPassword',
  //   component: () => import('@/views/customer/login/ForgotPassword.vue'),
  //   meta: {
  //     title: 'Quên mật khẩu',
  //     withoutTab: true,
  //     requiresAuth: false,
  //   },
  // },
  {
    path: '/danh-gia',
    name: 'danhGia',
    component: () => import('@/views/admin/danhgia/DanhGia.vue'),
    meta: {
      title: 'Đánh giá sản phẩm',
      icon: 'icon-park-outline:star',
    },
  },
  {
    path: '/user-center',
    component: Layout,
    meta: {
      title: 'Hồ sơ cá nhân',
      requiresAuth: true,
      withoutTab: true,
      hide: true,
    },
    children: [
      {
        path: '',
        name: 'userCenter',
        component: () => import('@/views/user-center/UserCenter.vue'),
        meta: {
          title: 'Hồ sơ cá nhân',
          requiresAuth: true,
          withoutTab: true,
          hide: true,
        },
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
