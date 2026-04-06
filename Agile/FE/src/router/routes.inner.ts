import type { RouteRecordRaw } from 'vue-router'

export const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'root',
    component: () => import('@/views/client/ClientLayout.vue'),
    meta: {
      title: 'Trang chủ',
      appArea: 'customer',
      withoutTab: true,
    },
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/client/user/home/HomeView.vue'),
        meta: {
          title: 'Trang chủ',
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'san-pham',
        name: 'Products',
        component: () => import('@/views/client/user/product/ProductListView.vue'),
        meta: {
          title: 'Sản phẩm',
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'product-detail/:id',
        name: 'ProductDetail',
        component: () => import('@/views/client/user/product/ProductDetailView.vue'),
        meta: {
          title: 'Chi tiết sản phẩm',
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'gioi-thieu',
        name: 'About',
        component: () => import('@/views/client/user/about/AboutView.vue'),
        meta: {
          title: 'Giới thiệu',
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'tra-cuu-don-hang',
        name: 'OrderTracking',
        component: () => import('@/views/client/user/tracking/TrackingView.vue'),
        meta: {
          title: 'Tra cứu đơn hàng',
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'gio-hang',
        name: 'Cart',
        component: () => import('@/views/client/user/cart/CartView.vue'),
        meta: {
          title: 'Giỏ hàng',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'thanh-toan',
        name: 'Checkout',
        component: () => import('@/views/client/user/order/CheckoutView.vue'),
        meta: {
          title: 'Thanh toán',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer',
          withoutTab: true,
        },
      },
      {
        path: 'dat-hang-thanh-cong',
        name: 'OrderSuccess',
        component: () => import('@/views/client/user/order/OrderSuccess.vue'),
        meta: {
          title: 'Đặt hàng thành công',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer',
          withoutTab: true,
        },
      },
    ],
  },
  {
    path: '/tai-khoan',
    component: () => import('@/views/client/user/UserLayout.vue'),
    meta: {
      title: 'Tài khoản',
      requiresAuth: true,
      roles: ['KHACH_HANG'],
      appArea: 'customer-account',
      withoutTab: true,
    },
    children: [
      {
        path: '',
        redirect: '/tai-khoan/ho-so',
      },
      {
        path: 'ho-so',
        name: 'Profile',
        component: () => import('@/views/client/user/profile/ProfileView.vue'),
        meta: {
          title: 'Thông tin cá nhân',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer-account',
          withoutTab: true,
        },
      },
      {
        path: 'don-hang',
        name: 'Orders',
        component: () => import('@/views/client/user/order/OrderView.vue'),
        meta: {
          title: 'Đơn hàng của tôi',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer-account',
          withoutTab: true,
        },
      },
      {
        path: 'don-hang/:id',
        name: 'OrderDetail',
        component: () => import('@/views/client/user/tracking/TrackingView.vue'),
        meta: {
          title: 'Chi tiết đơn hàng',
          requiresAuth: true,
          roles: ['KHACH_HANG'],
          appArea: 'customer-account',
          withoutTab: true,
        },
      },
    ],
  },
  {
    path: '/dang-nhap',
    name: 'login_customer',
    component: () => import('@/views/client/auth/CustomerLoginView.vue'),
    meta: {
      title: 'Đăng nhập khách hàng',
      appArea: 'auth',
      withoutTab: true,
    },
  },
  {
    path: '/login',
    redirect: '/login-admin',
  },
  {
    path: '/login-admin',
    name: 'login_admin',
    component: () => import('@/views/build-in/login/components/Login/LoginAdmin.vue'),
    meta: {
      title: 'Đăng nhập quản trị',
      appArea: 'auth',
      withoutTab: true,
    },
  },
  {
    path: '/not-found',
    name: 'not-found',
    component: () => import('@/views/build-in/not-found/index.vue'),
    meta: {
      title: 'Không tìm thấy trang',
      icon: 'icon-park-outline:ghost',
      withoutTab: true,
    },
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/build-in/not-found/index.vue'),
    name: 'not-found-catch-all',
    meta: {
      title: 'Không tìm thấy trang',
      icon: 'icon-park-outline:ghost',
      withoutTab: true,
    },
  },
  {
    path: '/error/403',
    name: 'forbidden',
    component: () => import('@/views/403/403.vue'),
  },
  {
    path: '/error/401',
    name: 'unauthorized',
    component: () => import('@/views/401/401.vue'),
  },
]
