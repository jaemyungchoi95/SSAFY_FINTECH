import React, { useEffect, useRef, useState } from 'react';
import AlertItem from '@/components/alert/AlertItem';
import { fetchNotifications, type Alert } from '@/api/alert';
import { useUserStore } from '@/stores/useUserStore';
import { useAlertStore } from '@/stores/useAlertStore';
import PleaseLogin from '@/components/auth/PleaseLogin';
import { isLoggedIn } from '@/lib/auth';
import type { AlertState } from '@/stores/useAlertStore';

const AlertPage = () => {
  const loggedIn = isLoggedIn();
  const [items, setItems] = useState<Alert[]>([]);
  const [cursor, setCursor] = useState<string | null>(null);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

const unread = useAlertStore((s: AlertState) => s.unread);
const refreshUnread = useAlertStore((s: AlertState) => s.refresh);
  const markReadAndDec = useAlertStore((s: AlertState) => s.markReadAndDec);
  // 로컬 읽음/중복가드
  const [readLocal, setReadLocal] = useState<Set<number>>(new Set());
  const readInflightRef = useRef<Set<number>>(new Set());

  const ensureMe = useUserStore(s => s.ensureMe);

  useEffect(() => {
    console.log('[AlertPage] useAlertStore.getState ===', useAlertStore.getState);
  }, []);

  const load = async (first = false) => {
    if (loading) return;
    setLoading(true);
    setErr(null);
    try {
      const me = await ensureMe();
      const { items: page, nextCursor, hasMore } = await fetchNotifications({
        userId: me.user_id,
        cursor: first ? null : cursor,
        limit: 10,
      });

      // setItems(prev => (first ? page : [...prev, ...page]));
      // 병합: '읽음'은 항상 유지 (prev/로컬/서버 중 하나라도 true면 true)
      setItems(prev => {
        const prevMap = new Map(prev.map(p => [p.id, p]));
        const nextArr = first ? page : [...prev, ...page];
        const clean = nextArr.filter(Boolean) as Alert[];
        const merged: Alert[] = [];
        for (const it of clean) {
          const old = prevMap.get(it.id);
          const forcedRead = (old?.isRead ?? false) || readLocal.has(it.id);
          merged.push({ ...(old ?? ({} as Alert)), ...it, isRead: forcedRead || it.isRead });
        }
        return merged;
      });


      setCursor(nextCursor);
      setHasMore(hasMore);
    } catch (e: any) {
      setErr(e?.message ?? '알림을 불러오지 못했습니다');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    (async () => {
      await load(true);
      try {
        const me = await ensureMe();
        await refreshUnread(me.user_id);
      } catch {/* 무시 */}
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);
  useEffect(() => {
    (window as any).__dec = () => useAlertStore.setState(s => ({ unread: Math.max(0, s.unread - 1) }));
  }, []);
  
  const onItemClick = async (a: Alert) => {
  // 이미 읽음이거나(in UI), 로컬로 처리했거나, in-flight면 무시

    console.log('[click] item', a.id, 'isRead?', a.isRead, 'local?', readLocal.has(a.id), 'inflight?', readInflightRef.current.has(a.id));
    if (a.isRead || readLocal.has(a.id) || readInflightRef.current.has(a.id)) {
      console.log('[click] blocked by guard');
      return;
    }
    console.log('[click] proceed, call markReadAndDec');

    readInflightRef.current.add(a.id);

    setItems(prev => prev.map(it => it.id === a.id ? { ...it, isRead: true } as Alert : it));
    // setReadLocal(prev => {
    //   const s = new Set(prev);
    //   s.add(a.id);
    //   return s;
    // });
    setReadLocal(prev => new Set(prev).add(a.id));

    try {
      const me = await ensureMe();
      const ok = await markReadAndDec(a.id, me.user_id);
      if (ok) {
        await Promise.all([
          load(true),                 // 목록 재로드
          refreshUnread(me.user_id),  // 배지 서버값 동기화
        ]);
      }
    } catch {
      setItems(prev => prev.map(it => it.id === a.id ? { ...it, isRead: false } as Alert : it));
      setReadLocal(prev => {
        const s = new Set(prev);
        s.delete(a.id);
        return s;
      });
    } finally {
      readInflightRef.current.delete(a.id);
    }
  };

  // 수락/거절 후 목록 & 배지 새로고침 + 낙관적 변경
  const wrapWithReload = (a: Alert): Alert => {
    if (a.kind !== 'deal') return a;
    const wrap = (fn?: () => Promise<void>, kind: 'accept' | 'reject' = 'accept') =>
      fn
        ? async () => {
            // 1) 낙관적: 이 카드 자체를 status로 전환 + 읽음처리
            setItems(prev => prev.map(it => it.id === a.id
              ? ({ ...it, kind: 'status', status: kind === 'accept' ? 'completed' : 'rejected', isRead: true } as Alert)
              : it,
            ));
            try {
              const me = await ensureMe();
              await markReadAndDec(a.id, me.user_id); // 배지 동기화
            } catch { /* 실패해도 뒤에 전체 리로드로 수습 */ }

            // 2) 서버 요청
            try {
              await fn();
            } finally {
              // 3) 전체 리로드(서버 정답으로 재정렬) + 배지 새로고침
              await load(true);
              try {
                const me = await ensureMe();
                await refreshUnread(me.user_id);
              } catch {}
            }
          }
        : undefined;

    return { ...a, onAccept: wrap(a.onAccept, 'accept'), onReject: wrap(a.onReject, 'reject') };
  };

  if (!loggedIn) {
    return (
      <PleaseLogin
        title="알림함은 로그인 후 이용 가능해요"
        message="내 기프티콘 목록과 판매/사용 이력을 확인하려면 로그인해 주세요."
        cta="로그인하기"
      />
    );
  }

  return (
    <section className="p-4 space-y-3">
      <div className="flex items-center justify-between">
        <h1 className="text-lg font-semibold">알림</h1>
        <span className="text-sm text-gray-600">미확인 {unread}개</span>
      </div>

      {err && <div className="text-red-500">{err}</div>}
      {items.map((a) => {
        const read = a.isRead === true || readLocal.has(a.id);

        const actionable = a.kind === 'deal' && (a.role === 'SELLER' || a.onAccept || a.onReject);
        const attachOnClick = !read && !actionable;

        return (
          <div 
            key={a.id}
            // 읽은 항목은 onClick을 아예 걸지 않기
            onClick={attachOnClick ? () => onItemClick(a) : undefined}
            aria-disabled={read}
            className={read ? '' : ''}
          >
            <AlertItem alert={wrapWithReload({...a, isRead: read})} />
          </div>
        );
      })}
      

      <div className="pt-2">
        {hasMore ? (
          <button
            className="w-full h-10 rounded-md border"
            onClick={() => load()}
            disabled={loading}
          >
            {loading ? '불러오는 중…' : '더 보기'}
          </button>
        ) : (
          <div className="text-center text-sm text-gray-500">더 이상 알림이 없습니다</div>
        )}
      </div>
    </section>
  );
};

export default AlertPage;
