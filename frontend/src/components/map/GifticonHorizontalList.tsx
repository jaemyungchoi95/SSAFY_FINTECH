import React, { useEffect, useLayoutEffect, useRef, useState } from 'react';
import QuickGiftModal from '@/components/main/QuickGiftModal';
import { parseKRWFromTitle } from '@/utils/money';
import MyGifticonItemHorizontal from './MyGifticonItemHorizontal';

export type Gifticon = {
  gifticon_id: number;
  image_url: string;
  brand: string;
  title: string;
  expires_at: string;
};

type Props = {
  items: Gifticon[];
  onItemClick?: (g: Gifticon) => void;
  emptyText?: string;
  /** 옵션: 최소/최대 카드 높이 (px) */
  minItemHeight?: number;
  maxItemHeight?: number;
  /** (선택) 이미지 영역 비율 0~1, 기본 0.55 */
  imageAreaRatio?: number;
};

const GifticonHorizontalList: React.FC<Props> = ({
  items,
  onItemClick,
  emptyText = '사용 가능한 기프티콘이 없어요',
  minItemHeight = 200,
  maxItemHeight = 320,
  imageAreaRatio = 0.55,
}) => {
  const [modalOpen, setModalOpen] = useState(false);
  const [target, setTarget] = useState<Gifticon | null>(null);

  const wrapRef = useRef<HTMLDivElement | null>(null);
  const [itemHeight, setItemHeight] = useState<number | null>(null);

  // useEffect(() => {
  //   if (!wrapRef.current) return;

  //   const el = wrapRef.current;
  //   const ro = new ResizeObserver(() => {
  //     // 사용 가능한 높이 = 컨테이너 실제 높이 - 상하 패딩/마진 여유
  //     const h = el.clientHeight - 16; // 여유치
  //     const clamped = Math.max(minItemHeight, Math.min(h, maxItemHeight));
  //     setItemHeight(clamped);
  //   });

  //   ro.observe(el);
  //   // 초기 계산
  //   const h = el.clientHeight - 16;
  //   setItemHeight(Math.max(minItemHeight, Math.min(h, maxItemHeight)));

  //   return () => ro.disconnect();
  // }, [minItemHeight, maxItemHeight]);

    const compute = () => {
      const el = wrapRef.current;
      if (!el) return;

      // 부모 컨테이너 실제 높이 측정 (없으면 0)
      const h = el.clientHeight || el.getBoundingClientRect().height || 0;

      // 컨테이너 높이가 0이면(초기) 일단 최소값으로
      const usable = h > 0 ? h - 16 : minItemHeight;
      const clamped = Math.max(minItemHeight, Math.min(usable, maxItemHeight));
      setItemHeight(clamped);
    };
  
    useLayoutEffect(() => {
      compute(); // 첫 계산

      const el = wrapRef.current;
      if (!el) return;

      const ro = new ResizeObserver(() => compute());
      ro.observe(el);

      // 뷰포트 리사이즈도 반영(상위 레이아웃 변동 케이스 커버)
      const onWin = () => compute();
      window.addEventListener('resize', onWin);

      return () => {
        ro.disconnect();
        window.removeEventListener('resize', onWin);
      };
    }, [minItemHeight, maxItemHeight]);

  const handleClick = (g: Gifticon) => {
    setTarget(g);
    setModalOpen(true);
    onItemClick?.(g);
  };

  if (!items.length) {
    return <div className="text-2 body-2 py-4">{emptyText}</div>;
  }

  return (
    <div className="overflow-x-auto no-scrollbar" ref={wrapRef}>
      <div className="flex gap-5 px-1 py-2 snap-x snap-mandatory">
        {items.map((g) => (
          <div key={g.gifticon_id} className="snap-start shrink-0 w-[180px]">
            <MyGifticonItemHorizontal
                gifticon_id={g.gifticon_id}
                image_url={g.image_url}
                brand={g.brand}
                title={g.title}
                expires_at={g.expires_at}
                onClick={() => handleClick(g)}
                actionType="use"
                height={itemHeight}
                imageAreaRatio={imageAreaRatio}
            />
          </div>
        ))}
      </div>

      {target && (
        <QuickGiftModal
          open={modalOpen}
          onOpenChange={setModalOpen}
          gift={{
            id: target.gifticon_id,
            title: target.title,
            imageUrl: target.image_url,
            face: parseKRWFromTitle(target.title),
          }}
        />
      )}
    </div>
  );
};

export default GifticonHorizontalList;
