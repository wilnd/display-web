import axios from 'axios';

// 设置基础 URL
axios.defaults.baseURL = '/api';

// 响应拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    console.error('API 请求失败:', error);
    return Promise.reject(error);
  }
);

export default axios;