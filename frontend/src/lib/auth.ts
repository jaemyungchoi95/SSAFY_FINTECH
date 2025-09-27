import { loadToken } from '@/lib/token';

export function isLoggedIn(): boolean {
  return !!loadToken();
}

// 에러가 401인지 판정
export function isUnauthorized(err: unknown): boolean {
  const e = err as any;
  const status = e?.response?.status ?? e?.status;
  return status === 401;
}
