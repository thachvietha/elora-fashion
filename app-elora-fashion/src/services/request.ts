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
  } catch (error) {
    // Ignore error
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

export default request;
