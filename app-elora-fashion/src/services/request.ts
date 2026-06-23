import axios from 'axios';
import { VITE_BASE_URL_SERVER } from '../constants/url';
import AsyncStorage from '@react-native-async-storage/async-storage';

const request = axios.create({
  baseURL: VITE_BASE_URL_SERVER,
});

request.interceptors.request.use(async (config) => {
  try {
    const token = await AsyncStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    // Header đặc biệt để bỏ qua màn hình cảnh báo "Friendly Reminder" của Localtunnel
    config.headers['Bypass-Tunnel-Reminder'] = 'true';
    config.headers['localtunnel-warning'] = 'ignore'; // Đề phòng thêm
  } catch (error) {
    // Ignore error
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

let isRefreshing = false;
let failedQueue: any[] = [];

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });

  failedQueue = [];
};

request.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise(function(resolve, reject) {
          failedQueue.push({ resolve, reject });
        }).then(token => {
          originalRequest.headers['Authorization'] = 'Bearer ' + token;
          return request(originalRequest);
        }).catch(err => {
          return Promise.reject(err);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const refreshToken = await AsyncStorage.getItem('refreshToken');
        if (!refreshToken) {
          throw new Error('No refresh token available');
        }

        // Use the default axios instance to avoid infinite loops if the refresh endpoint returns 401
        const { URL_REFRESH_TOKEN } = require('../constants/url');
        const res = await axios.post(URL_REFRESH_TOKEN, {
          refreshToken
        });

        const newAccessToken = res.data?.data?.token || res.data?.token || res.data?.data?.accessToken || res.data?.accessToken;
        const newRefreshToken = res.data?.data?.refreshToken || res.data?.refreshToken;

        if (newAccessToken) {
          await AsyncStorage.setItem('accessToken', newAccessToken);
          if (newRefreshToken) {
            await AsyncStorage.setItem('refreshToken', newRefreshToken);
          }
          
          request.defaults.headers.common['Authorization'] = 'Bearer ' + newAccessToken;
          originalRequest.headers['Authorization'] = 'Bearer ' + newAccessToken;
          
          processQueue(null, newAccessToken);
          return request(originalRequest);
        } else {
          throw new Error('Failed to refresh token');
        }
      } catch (err) {
        processQueue(err, null);
        await AsyncStorage.removeItem('accessToken');
        await AsyncStorage.removeItem('refreshToken');
        return Promise.reject(err);
      } finally {
        isRefreshing = false;
      }
    }
    
    return Promise.reject(error);
  }
);

export default request;
