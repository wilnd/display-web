import axios from 'axios';

// 设置基础 URL
axios.defaults.baseURL = '/api';
axios.defaults.withCredentials = true; // 支持 cookies

// 请求拦截器
axios.interceptors.request.use(
  config => {
    // 可以在这里添加认证 token 等
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      // 未授权，重定向到登录页
      window.location.href = '/login';
    }
    console.error('API 请求失败:', error);
    return Promise.reject(error);
  }
);

export default axios;