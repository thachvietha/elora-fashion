// File: /src/constants/url.ts
export const VITE_BASE_URL_SERVER = import.meta.env.VITE_BASE_URL_SERVER || 'http://localhost:8386'
export const VITE_BASE_URL_CLIENT = import.meta.env.VITE_BASE_URL_CLIENT || 'http://localhost:9980'
export const VITE_BASE_URL_CLIENT_SOCKET =
  import.meta.env.VITE_BASE_URL_CLIENT_SOCKET || 'http://localhost:8386'

// API VERSION
export const API_VERSION_PREFIX = '/api/v1'

// ROLE PREFIXES
export const ROLE_PREFIX_ADMIN = '/admin'
export const ROLE_PREFIX_STAFF = '/staff'
export const ROLE_PREFIX_CUSTOMER = '/customer'

// BASE URLS
export const DOMAIN_BACKEND = VITE_BASE_URL_SERVER as string
export const DOMAIN_FRONTEND = VITE_BASE_URL_CLIENT as string

// API URLS
export const API_URL = `${DOMAIN_BACKEND}${API_VERSION_PREFIX}` as string

// AUTH API
export const AUTH_GATEWAY_ORIGIN = window.location.origin
export const PREFIX_API_AUTH = `${AUTH_GATEWAY_ORIGIN}/auth-gateway/admin` as string
    export const API_CLOUD_PREFIX = `${API_VERSION_PREFIX}/cloud` as string
    export const API_SHIPPING = `${API_VERSION_PREFIX}/shipping` as string
export const API_VNPAY = `${API_VERSION_PREFIX}/vnpay` as string
// ADMIN API
export const PREFIX_API_ADMIN = `${API_URL}${ROLE_PREFIX_ADMIN}` as string
export const API_ADMIN_KHACH_HANG = `${PREFIX_API_ADMIN}/khach-hang` as string
export const API_ADMIN_NHAN_VIEN = `${PREFIX_API_ADMIN}/nhan-vien` as string
export const API_ADMIN_HOA_DON = `${PREFIX_API_ADMIN}/hoa-don` as string
export const API_ADMIN_BAN_HANG = `${PREFIX_API_ADMIN}/ban-hang` as string
export const API_ADMIN_CA_LAM = `${PREFIX_API_ADMIN}/ca-lam` as string
export const API_ADMIN_LICH_LAM = `${PREFIX_API_ADMIN}/lich-lam` as string
export const API_ADMIN_XUAT_XU = `${PREFIX_API_ADMIN}/xuat-xu` as string
export const API_ADMIN_THUONG_HIEU = `${PREFIX_API_ADMIN}/thuong-hieu` as string
export const API_ADMIN_MAU_SAC = `${PREFIX_API_ADMIN}/mau-sac` as string
export const API_ADMIN_CO_AO = `${PREFIX_API_ADMIN}/co-ao` as string
export const API_ADMIN_TAY_AO = `${PREFIX_API_ADMIN}/tay-ao` as string
export const API_ADMIN_CHAT_LIEU = `${PREFIX_API_ADMIN}/chat-lieu` as string
export const API_ADMIN_HOA_TIET = `${PREFIX_API_ADMIN}/hoa-tiet` as string
export const API_ADMIN_KHOA = `${PREFIX_API_ADMIN}/khoa` as string
export const API_ADMIN_KICH_CO = `${PREFIX_API_ADMIN}/kich-co` as string
export const API_ADMIN_KIEU_DANG = `${PREFIX_API_ADMIN}/kieu-dang` as string
export const API_ADMIN_SAN_PHAM = `${PREFIX_API_ADMIN}/san-pham` as string
export const API_CLOUD_UPLOAD = `${API_CLOUD_PREFIX}/upload` as string

// STAFF API
export const PREFIX_API_STAFF = `${API_URL}${ROLE_PREFIX_STAFF}` as string

// CUSTOMER API
export const PREFIX_API_CUSTOMER = `${API_URL}${ROLE_PREFIX_CUSTOMER}` as string
export const API_CUSTOMER_TRANG_CHU = `${PREFIX_API_CUSTOMER}/trang-chu` as string
export const API_CUSTOMER_SAN_PHAM = `${PREFIX_API_CUSTOMER}/san-pham` as string
export const API_CUSTOMER_GIO_HANG = `${PREFIX_API_CUSTOMER}/gio-hang` as string
// PUBLIC API
export const PREFIX_API_PUBLIC = `${API_URL}/public` as string
export const API_PUBLIC_GOI_Y = `${PREFIX_API_PUBLIC}/goi-y` as string
export const API_PUBLIC_GOI_Y_QUESTIONS = `${API_PUBLIC_GOI_Y}/questions` as string

// COMMON API
export const PREFIX_API_COMMON = `${API_URL}/common` as string

// FRONTEND REDIRECT URLS
export const URL_FRONTEND = `${DOMAIN_FRONTEND}/redirect`

// OAUTH2 URLS
export const SCREEN_ROLE_ADMIN = `&screen=ADMIN`
export const SCREEN_ROLE_STAFF = `&screen=STAFF`
export const SCREEN_ROLE_CUSTOMER = `&screen=CUSTOMER`

// GOOGLE OAUTH2 URLS
export const URL_OAUTH2_GOOGLE_ADMIN =
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_ADMIN}` as string

export const URL_OAUTH2_GOOGLE_STAFF =
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_STAFF}` as string

export const URL_OAUTH2_GOOGLE_CUSTOMER =
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_CUSTOMER}` as string

// AUTH ENDPOINTS
export const URL_LOGIN = `${PREFIX_API_AUTH}/login` as string
export const URL_REFRESH_TOKEN = `${PREFIX_API_AUTH}/refresh` as string
export const URL_USER_INFO = `${PREFIX_API_AUTH}/user-info` as string
export const URL_LOGOUT = `${PREFIX_API_AUTH}/logout` as string

// Alova URL config
export const URL_MAP = {
  url: {
    path: API_URL,
  },
}

declare global {
  var __URL_MAP__: typeof URL_MAP
}

if (typeof window !== 'undefined') {
  window.__URL_MAP__ = URL_MAP
}
