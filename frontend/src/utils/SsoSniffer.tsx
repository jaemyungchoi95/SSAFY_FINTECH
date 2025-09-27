import { useEffect, useRef } from 'react';
import { useLocation } from 'react-router-dom';
import { setAccessToken } from '@/api/client';

export default function SsoSniffer() {
  const { search, hash } = useLocation();
  const once = useRef(false);

  useEffect(() => {
    if (once.current) return;
    once.current = true;

    const pick = (s: string) => {
      const p = new URLSearchParams(s);
      return (
        p.get('accessToken') ||
        p.get('token') ||
        p.get('access_token') ||
        p.get('access-token') ||
        p.get('Access-token')
      );
    };

    const token = pick(search) || (hash ? pick(hash.slice(1)) : null);
    if (!token) return;

    // 1) 저장 + axios 헤더 장착
    setAccessToken(token);

    // 2) URL 정리(쿼리/해시 제거) — 네비게이트 없이 replace만
    const url = new URL(window.location.href);
    url.search = '';
    url.hash = '';
    window.history.replaceState(null, '', url.pathname);

    // 네비게이션은 여기서 하지 않음(경합 방지)
  }, [search, hash]);

  return null;
}
