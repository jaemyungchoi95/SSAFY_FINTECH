import { useEffect, useRef } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { loadToken } from '@/lib/token';

export default function RouteGate() {
  const nav = useNavigate();
  const { pathname } = useLocation();
  const authed = !!loadToken();
  const last = useRef<string | null>(null);

  useEffect(() => {
    const target = authed ? '/main' : '/onboarding';
    // 같은 경로로 또 navigate하지 않기
    if (pathname !== target && last.current !== target) {
      last.current = target;
      nav(target, { replace: true });
    }
  }, [authed, pathname, nav]);

  return null;
}
