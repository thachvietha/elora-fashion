import request from '../request';
import { PREFIX_API_AUTH } from '../../constants/url';

export interface LoginData {
  email: string;
  password: string;
}

export interface LoginResponse {
  token?: string;
  accessToken?: string;
  refreshToken?: string;
  email?: string;
  role?: string;
}

export const fetchLogin = async (data: LoginData) => {
  try {
    const res = await request.post<any>(`${PREFIX_API_AUTH}/login`, data);
    return res.data;
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.message || 'Đăng nhập thất bại');
  }
};
