import React, { useEffect, useRef, useState } from 'react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import MyGifticonItem from '@/components/common/MyGifticonItem';
import { fetchMyGifticons, type MyGifticonsWire } from '@/api/wallet';
import { useNavigate } from 'react-router-dom';

type Props = {
  open: boolean;
  onOpenChange: (v: boolean) => void;
  onSelect: (g: MyGifticonsWire) => void;
};

const GifticonDialog: React.FC<Props> = ({ open, onOpenChange, onSelect }) => {
  const [items, setItems] = useState<MyGifticonsWire[]>([]);
  const [cursor, setCursor] = useState<string | null>(null);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);

  const nav = useNavigate();

  // 스크롤 박스 & 센티널
  const scrollRef = useRef<HTMLDivElement | null>(null);
  const sentinelRef = useRef<HTMLDivElement | null>(null);

  // StrictMode 요청 경쟁 방지용
  const reqIdRef = useRef(0); // 마지막으로 시작한 요청 id

  const firstLoadingRef = useRef(false);

  // 최신 상태를 IO 콜백에서 볼 수 있게 보조 ref
  const loadingRef = useRef(loading);
  const hasMoreRef = useRef(hasMore);
  useEffect(() => {
    loadingRef.current = loading;
  }, [loading]);
  useEffect(() => {
    hasMoreRef.current = hasMore;
  }, [hasMore]);

  const loadMore = async (first = false) => {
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
        status: 'available',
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
    if (open) {
      reqIdRef.current++;
      setItems([]);
      setCursor(null);
      setHasMore(true);
      setLoading(false);

      if (scrollRef.current) scrollRef.current.scrollTop = 0;

      void loadMore(true);
    }
  }, [open]);

  // 무한 스크롤
  useEffect(() => {
    if (!scrollRef.current || !sentinelRef.current) return;
    const root = scrollRef.current;

    const io = new IntersectionObserver(
      (entries) => {
        if (firstLoadingRef.current || loading || !hasMore) return;
        entries.forEach((e) => {
          if (e.isIntersecting) void loadMore();
        });
      },
      { root, rootMargin: '140px 0px' },
    );

    io.observe(sentinelRef.current);
    return () => io.disconnect();
  }, [cursor, hasMore, loading]);

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="radius-l bg-[var(--bg-1)] text-1 border border-[var(--divider-1)] p-0 pt-2 pb-6 w-[360px]">
        <DialogHeader>
          <DialogTitle className="flex justify-center label-l text-1 my-4">
            사용 가능한 기프티콘
          </DialogTitle>
        </DialogHeader>

        {/* 리스트 */}
        <div
          className="h-[500px] overflow-y-scroll scrollbar-hide"
          ref={scrollRef}
        >
          <div className="px-[12px] grid grid-cols-2 gap-[16px]">
            {items.map((g) => (
              <MyGifticonItem
                key={g.gifticon_id}
                {...g}
                selected="available"
                onClick={() => {
                  onSelect(g);
                  nav('/trade/regist', {
                    state: { gifticon: g, from: 'available' },
                  });
                  onOpenChange(false);
                }}
              />
            ))}

            {/* 안내 문구 */}
            <div className="col-span-2 flex flex-col items-center justify-center py-4">
              <div ref={sentinelRef} />
              {loading && <div className="text-3">불러오는 중…</div>}
              {!hasMore && items.length > 0 && (
                <div className="text-3">마지막 페이지 입니다</div>
              )}
              {!loading && items.length === 0 && (
                <div className="text-3">보유중인 기프티콘이 없습니다</div>
              )}
            </div>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default GifticonDialog;
