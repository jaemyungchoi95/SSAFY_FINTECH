import MyGifticonItem from '@/components/common/MyGifticonItem';
import React, { useEffect, useRef, useState } from 'react';
import WalletStatus from '@/components/wallet/WalletStatus';
import {
  fetchMyGifticonCounts,
  fetchMyGifticons,
  type GifticonStatus,
  type MyGifticonsWire,
} from '@/api/wallet';
import { useLocation, useNavigate } from 'react-router-dom';
import { useOverlayStore } from '@/stores/useOverlayStore';
import WalletRegistModal from '@/components/wallet/WalletRegistModal';
import { isLoggedIn } from '@/lib/auth';
import PleaseLogin from '@/components/auth/PleaseLogin';

const STATUS_LIST = ['available', 'for_sale', 'used'] as const;
type Status = (typeof STATUS_LIST)[number];

const WalletMainPage = () => {
  const loggedIn = isLoggedIn();

  const [selected, setSelected] = useState<Status>('available');
  const [items, setItems] = useState<MyGifticonsWire[]>([]);
  const [cursor, setCursor] = useState<string | null>(null);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);

  const [canUse, setCanUse] = useState(0);
  const [forSale, setForSale] = useState(0);
  const [usedAlready, setUsedAlready] = useState(0);

  const { walletRegistOpen, setWalletRegistOpen } = useOverlayStore();
  const nav = useNavigate();

  // 문자 공유 기능으로 인한 추가 state
  const { search } = useLocation();
  const [initialBlob, setInitialBlob] = useState<Blob | null>(null);
  const [initialText, setInitialText] = useState<string>('');
  const [shareImagePath, setShareImagePath] = useState<string | null>(null);
  const onceRef = useRef(false);

  // 스크롤 박스 & 센티널
  const scrollRef = useRef<HTMLDivElement | null>(null);
  const sentinelRef = useRef<HTMLDivElement | null>(null);

  // StrictMode 요청 경쟁 방지용
  const reqIdRef = useRef(0); // 마지막으로 시작한 요청 id

  // 최신 상태를 IO 콜백에서 볼 수 있게 보조 ref
  const loadingRef = useRef(loading);
  const hasMoreRef = useRef(hasMore);
  useEffect(() => {
    loadingRef.current = loading;
  }, [loading]);
  useEffect(() => {
    hasMoreRef.current = hasMore;
  }, [hasMore]);

  // 초기 로딩 동안 IO를 막기 위한 플래그
  const firstLoadingRef = useRef(false);

  // 실제 데이터 로더
  const loadMore = async (first = false) => {
    if (!loggedIn) return;
    // 공통 가드
    if (loadingRef.current || !hasMoreRef.current) return;

    setLoading(true);
    if (first) firstLoadingRef.current = true;

    const myReqId = ++reqIdRef.current;
    try {
      const {
        items: page,
        nextCursor,
        hasMore: more,
      } = await fetchMyGifticons({
        status: selected as GifticonStatus,
        cursor: first ? null : cursor,
        limit: 10,
      });
      if (myReqId !== reqIdRef.current) return;

      setItems((prev) => [...prev, ...page]);
      setCursor(nextCursor);
      setHasMore(more);
    } finally {
      if (myReqId === reqIdRef.current) setLoading(false);
      if (first) firstLoadingRef.current = false;
    }
  };

  useEffect(() => {
    if (!loggedIn) return;
    (async () => {
      try {
        const counts = await fetchMyGifticonCounts();
        setCanUse(counts.available);
        setForSale(counts.for_sale);
        setUsedAlready(counts.used);
      } catch (e) {
        console.error('[counts] failed:', e);
      }
    })();
  }, [loggedIn]);

  // 탭이 바뀌면 "그 탭의 첫 페이지"부터
  useEffect(() => {
    // 탭 전환 useEffect 안에서, 상태 초기화 직전에:
    reqIdRef.current++; // 이전 요청 무효화

    // 상태 초기화
    setItems([]);
    setCursor(null);
    setHasMore(true);
    setLoading(false);
    if (scrollRef.current) scrollRef.current.scrollTop = 0;
    if (loggedIn) void loadMore(true);

    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selected, loggedIn]);

  // 무한 스크롤 (스크롤 컨테이너 기준)
  useEffect(() => {
    if (!scrollRef.current || !sentinelRef.current) return;
    const root = scrollRef.current;
    const io = new IntersectionObserver(
      (entries) => {
        // 첫 페이지 로딩 중엔 무시 (중복 호출 방지)
        if (firstLoadingRef.current || loading || !hasMore) return;
        entries.forEach((e) => {
          if (e.isIntersecting) void loadMore();
        });
      },
      { root, rootMargin: '140px 0px' }, // 여유롭게 당겨서 로드
    );
    io.observe(sentinelRef.current);
    return () => io.disconnect();
  }, [cursor, hasMore, loading, selected]);

  // 1) 카운트 재조회 함수
  const refreshCounts = async () => {
    try {
      const counts = await fetchMyGifticonCounts();
      setCanUse(counts.available);
      setForSale(counts.for_sale);
      setUsedAlready(counts.used);
    } catch (e) {
      console.error('[counts] failed:', e);
    }
  };

  // 2) 목록 첫 페이지부터 다시 불러오기
  const reloadFirstPage = async () => {
    // 진행 중인 요청 무효화
    reqIdRef.current++;

    // 상태 초기화
    setItems([]);
    setCursor(null);
    setHasMore(true);
    setLoading(false);

    // 스크롤 맨 위로
    if (scrollRef.current) scrollRef.current.scrollTop = 0;

    // 첫 페이지 로딩
    await loadMore(true);
  };

  // 3) 모달 성공 콜백
  // const handleModalSuccess = async () => {
  //   // 새로 등록된 기프티콘은 AVAILABLE로 들어오므로 UX상 이 탭으로 맞추는 게 자연스러움
  //   if (selected !== 'available') {
  //     setSelected('available');
  //   } else {
  //     await reloadFirstPage();
  //   }
  //     await refreshCounts();
  // };
  // 3) 모달 성공 콜백 (목록/카운트 갱신 + 임시 캐시 정리 + 쿼리 제거)
  const handleModalSuccess = async () => {
    // 새 등록은 AVAILABLE 탭에 들어옴
    if (selected !== 'available') {
      setSelected('available');
    } else {
      await reloadFirstPage();
    }
    await refreshCounts();

    // 공유 이미지 임시 캐시 삭제
    try {
      if ('caches' in window && shareImagePath) {
        const cache = await caches.open('shared-media-v1');
        await cache.delete(shareImagePath);
      }
    } catch (e) {
      console.warn('cache cleanup failed', e);
    } finally {
      handleModalOpenChange(false); // 닫으면서 쿼리 제거까지
    }
  };

  // 메세지 공유
  useEffect(() => {
    const sp = new URLSearchParams(search);
    const shouldOpen = sp.get('open') === 'regist';
    if (!shouldOpen) return;

    // 개발 모드 StrictMode로 useEffect 2번 실행 방지
    if (onceRef.current) return;
    onceRef.current = true;

    const imageId = sp.get('imageId') || '';
    const text = sp.get('text') || '';
    const title = sp.get('title') || '';
    const merged = [title, text].filter(Boolean).join('\n');

    setInitialText(merged);
    setWalletRegistOpen(true);

    (async () => {
      if (!imageId) return;
      const path = `/__shared__/image/${imageId}`;
      try {
        const res = await fetch(path, { cache: 'no-store' });
        if (res.ok) {
          setInitialBlob(await res.blob());
          setShareImagePath(path); // 성공 후 캐시 정리에 사용
        }
      } catch (e) {
        console.warn('shared image fetch failed', e);
      }
    })();
  }, [search, setWalletRegistOpen]);

  // 모달 열림/닫힘 핸들러 (닫히면 쿼리 제거 + 공유 상태 초기화)
  const handleModalOpenChange = (open: boolean) => {
    setWalletRegistOpen(open);
    if (!open) {
      nav('/wallet', { replace: true }); // ← 쿼리 제거!
      setInitialBlob(null);
      setInitialText('');
      setShareImagePath(null);
      onceRef.current = false;
    }
  };

  if (!loggedIn) {
    return (
      <PleaseLogin
        title="보관함은 로그인 후 이용 가능해요"
        message="내 기프티콘 목록과 판매/사용 이력을 확인하려면 로그인해 주세요."
        cta="로그인하기"
      />
    );
  }

  return (
    <section className="p-2 px-8">
      {/* 상단 상태 요약 */}
      <p className="body-1 text-2 mb-4 bg-[var(--green-50)] text-[var(--primary)] radius-m px-4 py-2 text-center truncate">
        사용 가능한 기프티콘{' '}
        <span className="text-[var(--primary)] fw-bold text-lg truncate">{canUse}</span>
        개
      </p>

      {/* 상태 탭 */}
      <div className="flex justify-between gap-2 h-[30px] mb-6">
        <WalletStatus
          children={`사용가능 ${canUse}`}
          selected={selected === 'available'}
          onClick={() => setSelected('available')}
        />
        <WalletStatus
          children={`판매중 ${forSale}`}
          selected={selected === 'for_sale'}
          onClick={() => setSelected('for_sale')}
        />
        <WalletStatus
          children={`사용완료 ${usedAlready}`}
          selected={selected === 'used'}
          onClick={() => setSelected('used')}
        />
      </div>

      {/* 기프티콘 목록 */}
      <div className="h-[640px] overflow-y-auto no-scrollbar" ref={scrollRef}>
        <div className="grid grid-cols-2 gap-4">
          {items.map((g) => (
            <MyGifticonItem
              key={g.gifticon_id}
              {...g}
              selected={selected}
              actionType={selected === 'available' ? 'sell' : 'edit'}
              onClick={() => {
                if (selected === 'available') {
                  nav('/trade/regist', {
                    state: { gifticon: g, from: selected },
                  });
                } else {
                  nav(`/trade/regist/${g.post_id}`, {
                    state: { gifticon: g, from: selected },
                  });
                }
              }}
            />
          ))}

          {/* 상태 표시 & 센티널 */}
          <div className="col-span-2 flex flex-col items-center justify-center py-4">
            <div ref={sentinelRef} />
            {loading && <div className="body-2 text-3">불러오는 중…</div>}
            {!hasMore && items.length > 0 && (
              <div className="body-2 text-3">마지막 기프티콘 입니다</div>
            )}
            {!loading && items.length === 0 && (
              <div className="body-2 text-3">보유중인 기프티콘이 없습니다</div>
            )}
          </div>
        </div>
      </div>

      {/* 등록 모달 */}
      <WalletRegistModal
        open={walletRegistOpen}
        onOpenChange={handleModalOpenChange}
        onSuccess={handleModalSuccess}
        initialBlob={initialBlob}
        initialText={initialText}
      />
    </section>
  );
};

export default WalletMainPage;
