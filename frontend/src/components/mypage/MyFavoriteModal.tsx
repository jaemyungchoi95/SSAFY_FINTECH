import React, { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import MyGifticonItem from '../common/MyGifticonItem';

export type Gifticon = {
  id: number;
  image_url: string;
  brand: string;
  title: string;
  offer_price: number;
};

type MyFavoriteModalProps = {
  open: boolean;
  setOpen: (v: boolean) => void;
  items: Gifticon[];
  title?: string;
  onItemClick?: (g: Gifticon) => void;

  // 무한스크롤용
  hasMore?: boolean;
  onLoadMore?: () => void | Promise<void>;
  loadingMore?: boolean;
};

const CLOSE_DRAG_PX = 50;

const MyFavoriteModal: React.FC<MyFavoriteModalProps> = ({
  open,
  setOpen,
  items,
  title = '내 즐겨찾기',
  hasMore = false,
  onLoadMore,
  loadingMore = false,
}) => {
  const [startY, setStartY] = useState(0);
  const [currentY, setCurrentY] = useState(0);
  const [isDragging, setIsDragging] = useState(false);

  // 스크롤 컨테이너 & 센티넬
  const listRef = useRef<HTMLDivElement>(null);
  const sentinelRef = useRef<HTMLDivElement>(null);
  const containerRef = useRef<HTMLDivElement>(null); // 모달 컨테이너

  // 바깥(백드롭) 드래그용
  const backDragging = useRef(false);
  const backStartY = useRef(0);

  const nav = useNavigate();

  useEffect(() => {
    if (!open) return;
    if (!hasMore) return;
    if (!onLoadMore) return;
    if (!listRef.current || !sentinelRef.current) return;

    const observer = new IntersectionObserver(
      (entries) => {
        const entry = entries[0];
        if (entry.isIntersecting) {
          onLoadMore();
        }
      },
      {
        root: listRef.current,
        rootMargin: '200px',
        threshold: 0,
      },
    );

    observer.observe(sentinelRef.current);
    return () => observer.disconnect();
  }, [open, hasMore, onLoadMore]);

  // 터치 시작: 시작 Y 기록 + 드래깅 시작
  const handleTouchStart = (e: React.TouchEvent) => {
    setStartY(e.touches[0].clientY);
    setIsDragging(true);
  };

  // 터치 이동: 현재 Y 갱신
  const handleTouchMove = (e: React.TouchEvent) => {
    if (!isDragging) return;
    setCurrentY(e.touches[0].clientY);
  };

  // 터치 종료: 이동 거리에 따라 열기/닫기 결정
  const handleTouchEnd = () => {
    if (!isDragging) return;
    const deltaY = startY - currentY;

    if (deltaY > 50) {
      // 위로 드래그하면 모달 열기
      setOpen(true);
    } else if (deltaY < -50) {
      // 아래로 드래그하면 모달 닫기
      setOpen(false);
    }
    setIsDragging(false);
  };

  // 마우스 다운: 시작 Y 기록 + 드래깅 시작
  const handleMouseDown = (e: React.MouseEvent) => {
    setStartY(e.clientY);
    setIsDragging(true);
  };

  // 마우스 이동: 현재 Y 갱신
  const handleMouseMove = (e: React.MouseEvent) => {
    if (!isDragging) return;
    setCurrentY(e.clientY);
  };

  // 마우스 업: 이동 거리에 따라 열기/닫기 결정
  // const handleMouseUp = () => {
  //   if (!isDragging) return;
  //   const deltaY = startY - currentY;

  //   if (deltaY > 50) {
  //     setOpen(true);
  //   } else if (deltaY < -50) {
  //     setOpen(false);
  //   }
  //   setIsDragging(false);
  // };

  const handleMouseUp = () => {
    if (!isDragging) return;
    const deltaY = startY - currentY;
    if (deltaY < -CLOSE_DRAG_PX) setOpen(false);
    setIsDragging(false);
  };

  // ---- 백드롭 없이 “바깥” 클릭/드래그로 닫기 ----
  useEffect(() => {
    if (!open) return;

    const backActiveRef = { current: false };
    const startYRef = { current: 0 };
    const movedRef = { current: false };

    const isOutside = (target: EventTarget | null) => {
      const el = containerRef.current;
      return el && target instanceof Node ? !el.contains(target) : false;
    };

    const onDown = (ev: MouseEvent | TouchEvent) => {
      const t = ev instanceof TouchEvent ? ev.touches[0] : (ev as MouseEvent);
      const y = t.clientY;
      const target = (ev.target as Node) || null;
      if (isOutside(target)) {
        backActiveRef.current = true;
        startYRef.current = y;
        movedRef.current = false;
      } else {
        backActiveRef.current = false;
      }
    };

       const onMove = (ev: MouseEvent | TouchEvent) => {
      if (!backActiveRef.current) return;
      const t = ev instanceof TouchEvent ? ev.touches[0] : (ev as MouseEvent);
      const dy = t.clientY - startYRef.current;
      if (Math.abs(dy) > 4) movedRef.current = true; // 클릭/드래그 구분
      if (dy > CLOSE_DRAG_PX) {
        backActiveRef.current = false;
        setOpen(false);
      }
    };

    const onUp = () => {
      // 드래그 없이 바깥 클릭만으로도 닫기
      if (backActiveRef.current && !movedRef.current) setOpen(false);
      backActiveRef.current = false;
    };

    document.addEventListener('mousedown', onDown, true);
    document.addEventListener('mousemove', onMove, true);
    document.addEventListener('mouseup', onUp, true);
    document.addEventListener('touchstart', onDown, { passive: true, capture: true });
    document.addEventListener('touchmove', onMove, { passive: true, capture: true });
    document.addEventListener('touchend', onUp, { capture: true });

    return () => {
      document.removeEventListener('mousedown', onDown, true);
      document.removeEventListener('mousemove', onMove, true);
      document.removeEventListener('mouseup', onUp, true);
      document.removeEventListener('touchstart', onDown, true as any);
      document.removeEventListener('touchmove', onMove, true as any);
      document.removeEventListener('touchend', onUp, true as any);
    };
  }, [open, setOpen]);

  return (
    <>
      <div
        ref={containerRef}
        className={`fixed bottom-0 left-1/2 transform -translate-x-1/2 bg-white rounded-t-3xl px-6 pt-8 pb-6 transition-all duration-500 ease-out ${
          open ? 'translate-y-0 shadow-2xl' : 'translate-y-[30vh]'
        }`}
        style={{
          height: 'calc(100vh - 20vh)',
          maxHeight: '90vh',
          width: '100%',
          maxWidth: '430px',
        }}
        onTouchStart={handleTouchStart}
        onTouchMove={handleTouchMove}
        onTouchEnd={handleTouchEnd}
        onMouseDown={handleMouseDown}
        onMouseMove={handleMouseMove}
        onMouseUp={handleMouseUp}
        onMouseLeave={handleMouseUp}
        role="dialog"
        aria-modal="true"
        aria-labelledby="favorite-modal-title"
      >
        {/* 손잡이 */}
        <div className="flex justify-center mb-4 cursor-pointer">
          <div className="w-12 h-1 bg-gray-300 rounded-full" />
        </div>

        {/* 헤더 */}
        <h2
          id="favorite-modal-title"
          className="text-gray-700 text-lg font-medium mb-6"
        >
          {title}
        </h2>

        {/* 찔러보기한 상품들 */}
        <div ref={listRef} className="overflow-y-auto h-[calc(100%-80px)]">
          {items.length === 0 ? (
            <div className="text-2 body-2 text-center py-10">
              찔러보기한 기프티콘이 없어요
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-4 pb-6">
              {items.map((g) => (
                <MyGifticonItem
                  key={g.id}
                  gifticon_id={g.id}
                  image_url={g.image_url}
                  brand={g.brand}
                  title={g.title}
                  offer_price={g.offer_price}
                  context="mypage"
                  onClick={() => nav(`/trade/post/${g.id}`)}
                />
              ))}

              {/* 무한스크롤 */}
              {(hasMore || loadingMore) && (
                <div
                  ref={sentinelRef}
                  className="col-span-2 flex justify-center py-4"
                >
                  {loadingMore ? (
                    <span className="text-3 body-2">불러오는 중…</span>
                  ) : (
                    <span className="text-3 body-2">
                      더 불러올 항목이 있어요
                    </span>
                  )}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </>
  );
};

export default MyFavoriteModal;
