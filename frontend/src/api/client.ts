// src/api/client.ts
import axios from 'axios';
import { saveToken, loadToken, clearToken } from '@/lib/token';

export const spring = axios.create({
  baseURL: import.meta.env.VITE_SERVER_BASE_URL ?? '',
  timeout: 150000,
});

// 부팅 시 장착
const saved = loadToken();
if (saved) spring.defaults.headers.common.Authorization = saved;

export function setAccessToken(token: string | null) {
  if (token) {
    const value = saveToken(token);
    spring.defaults.headers.common.Authorization = value;
  } else {
    clearToken();
    delete spring.defaults.headers.common.Authorization;
  }
}

// 401 처리(선택)
spring.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err?.response?.status === 401) {
      setAccessToken(null);
      // 필요하면 재로그인 유도
      // window.location.href = '/onboarding';
    }
    return Promise.reject(err);
  },
);
