import { ChevronLeft, UserRound, Bell, CirclePlus, Wallet } from 'lucide-react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useOverlayStore } from '@/stores/useOverlayStore';
import { useAlertStore } from '@/stores/useAlertStore';
import { useEffect } from 'react';
import { useUserStore } from '@/stores/useUserStore';
import type { AlertState } from '@/stores/useAlertStore';

const TITLES: Record<string, string> = {
  '/': '내 지갑',
  '/main': '내 지갑',
  '/wallet': '보관함',
  '/map': '지도',
  '/trade': '거래소',
  '/alert': '알림',
  '/mypage': '마이페이지',
};

type Props = React.HTMLAttributes<HTMLElement>;

export default function Header({ className }: Props) {
  const nav = useNavigate();
  const { pathname } = useLocation();
  const unread = useAlertStore((s: AlertState) => s.unread);
  const refreshUnread = useAlertStore((s: AlertState) => s.refresh);

  const ensureMe = useUserStore(s => s.ensureMe);

  // 현재 경로에서 제목 찾기
  const entry = Object.entries(TITLES).find(
    ([path]) => pathname === path || pathname.startsWith(path + '/'),
  );
  const title = entry?.[1] ?? '페이지';

  const isQuick = pathname === '/' || pathname.startsWith('/main');
  const isWallet = pathname.startsWith('/wallet');

  // 보관함에서 CirclePlus 클릭 시 모달 관련 로직
  const open = useOverlayStore((s) => s.openWalletRegist);

    useEffect(() => {
      console.log('[Header] useAlertStore.getState ===', useAlertStore.getState);
    }, []);

  // 보관함에서 CirclePlus 클릭 시 모달 관련 로직 끝

  // 알림 뱃지
  const Badge = ({ count }: { count: number }) =>
    count > 0 ? (
      <span className="absolute top-3 right-4.5 min-w-4 h-4 px-1 rounded-full bg-red-500 text-white text-[10px] leading-4 text-center">
        {count > 9 ? '9+' : count}
      </span>
    ) : null;

  useEffect(() => {
    if (isQuick) return; // 홈 헤더는 유저 아이콘이라 배지 필요 없음
    (async () => {
      try {
        const me = await ensureMe();
        await refreshUnread(me.user_id);
      } catch {
        // 무시(비로그인 등)
      }
    })();
  }, [isQuick]);

  return (
    <header
      className={[
        'fixed top-0 left-1/2 -translate-x-1/2 z-50 bg-white h-14 flex items-center justify-between px-4 w-full max-w-[430px]',
        className,
      ]
        .filter(Boolean)
        .join(' ')}
    >
      {/* 왼쪽 */}
      {isQuick ? (
        <button
          onClick={() => nav('/wallet')}
          className="w-8 h-8 flex items-center justify-center"
        >
          <Wallet size={22} />
        </button>
      ) : (
        <button
          // onClick={() => nav(-1)}
          onClick={() => pathname === '/alert' ? nav('/trade') : nav(-1)}
          className="w-8 h-8 flex items-center justify-center"
        >
          <ChevronLeft size={22} />
        </button>
      )}

      {/* 중앙 (동적으로 변경된 제목) */}
      <div className="text-m font-semibold text-zinc-700 truncate">{title}</div>

      {/* 오른쪽 */}
      {isWallet ? (
        <button onClick={open}>
          <CirclePlus size={22} />
        </button>
      ) : (
        <button
          onClick={() => (isQuick ? nav('/mypage') : nav('/alert'))}
          className="w-8 h-8 flex items-center justify-center"
        >
          {isQuick ? <UserRound size={22} /> : <Bell size={22} />}
          {!isQuick && <Badge count={unread} />} {/* 벨에만 뱃지 표시 */}
        </button>
      )}
    </header>
  );
}
