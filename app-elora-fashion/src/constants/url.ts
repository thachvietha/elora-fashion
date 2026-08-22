import { Platform } from 'react-native';

const getBaseUrl = (port: string) => {
  //  return `http://192.168.0.102:${port}`;
  if (Platform.OS === 'web') {
    return `http://localhost:${port}`; // Web trên máy tính thì dùng luôn localhost cho khỏi bị lỗi CORS
  }
  if (Platform.OS === 'android') {
    return `http://10.0.2.2:${port}`; // Dành riêng cho máy ảo Android kết nối vào localhost (Docker) của máy tính
  }
  // Nếu bạn cắm cáp hoặc dùng điện thoại thật kết nối cùng wifi, hãy dùng IP máy tính:
  // return `http://172.20.10.4:${port}`;
  // Điện thoại thật thì dùng Ngrok
  return `https://survive-conducive-cupid.ngrok-free.dev`;
};

export const VITE_BASE_URL_SERVER = process.env.EXPO_PUBLIC_BASE_URL_SERVER || getBaseUrl('8386');
export const VITE_BASE_URL_CLIENT = process.env.EXPO_PUBLIC_BASE_URL_CLIENT || getBaseUrl('9980');
export const VITE_BASE_URL_CLIENT_SOCKET = process.env.EXPO_PUBLIC_BASE_URL_CLIENT_SOCKET || getBaseUrl('8386');

export const API_VERSION_PREFIX = '/api/v1';

export const ROLE_PREFIX_ADMIN = '/admin';
export const ROLE_PREFIX_STAFF = '/staff';
export const ROLE_PREFIX_CUSTOMER = '/customer';

export const DOMAIN_BACKEND = VITE_BASE_URL_SERVER;
export const DOMAIN_FRONTEND = VITE_BASE_URL_CLIENT;

export const API_URL = `${DOMAIN_BACKEND}${API_VERSION_PREFIX}`;

export const PREFIX_API_AUTH = `${API_URL}/auth`;
export const API_CLOUD_PREFIX = `${API_VERSION_PREFIX}/cloud`;
export const API_SHIPPING = `${API_VERSION_PREFIX}/shipping`;
export const API_VNPAY = `${API_VERSION_PREFIX}/vnpay`;

export const PREFIX_API_ADMIN = `${API_URL}${ROLE_PREFIX_ADMIN}`;
export const API_ADMIN_KHACH_HANG = `${PREFIX_API_ADMIN}/khach-hang`;
export const API_ADMIN_NHAN_VIEN = `${PREFIX_API_ADMIN}/nhan-vien`;
export const API_ADMIN_HOA_DON = `${PREFIX_API_ADMIN}/hoa-don`;
export const API_ADMIN_BAN_HANG = `${PREFIX_API_ADMIN}/ban-hang`;
export const API_ADMIN_CA_LAM = `${PREFIX_API_ADMIN}/ca-lam`;
export const API_ADMIN_LICH_LAM = `${PREFIX_API_ADMIN}/lich-lam`;
export const API_ADMIN_XUAT_XU = `${PREFIX_API_ADMIN}/xuat-xu`;
export const API_ADMIN_THUONG_HIEU = `${PREFIX_API_ADMIN}/thuong-hieu`;
export const API_ADMIN_MAU_SAC = `${PREFIX_API_ADMIN}/mau-sac`;
export const API_ADMIN_CO_AO = `${PREFIX_API_ADMIN}/co-ao`;
export const API_ADMIN_TAY_AO = `${PREFIX_API_ADMIN}/tay-ao`;
export const API_ADMIN_CHAT_LIEU = `${PREFIX_API_ADMIN}/chat-lieu`;
export const API_ADMIN_HOA_TIET = `${PREFIX_API_ADMIN}/hoa-tiet`;
export const API_ADMIN_KHOA = `${PREFIX_API_ADMIN}/khoa`;
export const API_ADMIN_KICH_CO = `${PREFIX_API_ADMIN}/kich-co`;
export const API_ADMIN_SAN_PHAM = `${PREFIX_API_ADMIN}/san-pham`;
export const API_CLOUD_UPLOAD = `${API_CLOUD_PREFIX}/upload`;

export const PREFIX_API_STAFF = `${API_URL}${ROLE_PREFIX_STAFF}`;
export const PREFIX_API_CUSTOMER = `${API_URL}${ROLE_PREFIX_CUSTOMER}`;
export const API_CUSTOMER_TRANG_CHU = `${PREFIX_API_CUSTOMER}/trang-chu`;
export const PREFIX_API_COMMON = `${API_URL}/common`;

export const URL_FRONTEND = `${DOMAIN_FRONTEND}/redirect`;

export const SCREEN_ROLE_ADMIN = `&screen=ADMIN`;
export const SCREEN_ROLE_STAFF = `&screen=STAFF`;
export const SCREEN_ROLE_CUSTOMER = `&screen=CUSTOMER`;

export const URL_OAUTH2_GOOGLE_ADMIN = `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_ADMIN}`;
export const URL_OAUTH2_GOOGLE_STAFF = `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_STAFF}`;
export const URL_OAUTH2_GOOGLE_CUSTOMER = `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${encodeURIComponent(URL_FRONTEND)}${SCREEN_ROLE_CUSTOMER}`;

export const URL_LOGIN = `${PREFIX_API_AUTH}/login`;
export const URL_REFRESH_TOKEN = `${PREFIX_API_AUTH}/refresh`;
export const URL_USER_INFO = `${PREFIX_API_AUTH}/user-info`;
export const URL_LOGOUT = `${PREFIX_API_AUTH}/logout`;
