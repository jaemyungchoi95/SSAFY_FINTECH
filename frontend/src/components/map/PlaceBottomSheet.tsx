import React, { useEffect, useState } from 'react';
import { Navigation, Phone } from 'lucide-react';
import GifticonHorizontalList, {
  type Gifticon,
} from '@/components/map/GifticonHorizontalList';

export type PlaceDetail = {
  id: string;
  name: string;
  address: string;
  phone?: string;
};

type Props = {
  open: boolean;
  setOpen: (v: boolean) => void;
  place: PlaceDetail | null;
  gifticons?: Gifticon[];
  onGifticonClick?: (g: Gifticon) => void;
  dismissible?: boolean; // ← (옵션) 바깥 클릭/ESC로 닫기 허용
};

const PlaceBottomSheet: React.FC<Props> = ({
  open,
  setOpen,
  place,
  gifticons = [],
  onGifticonClick,
  dismissible = true,
}) => {
  const [startY, setStartY] = useState(0);
  const [deltaY, setDeltaY] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  
  useEffect(() => {
    if (!open || !dismissible) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setOpen(false);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, dismissible, setOpen]);

  if (!place) return null;

  // 드래그(아래로 내리면 닫기)
  const handleTouchStart = (e: React.TouchEvent) => {
    setStartY(e.touches[0].clientY);
    setIsDragging(true);
  };
  const handleTouchMove = (e: React.TouchEvent) => {
    if (!isDragging) return;
    const dy = e.touches[0].clientY - startY;
    setDeltaY(dy > 0 ? dy : 0);
  };
  const handleTouchEnd = () => {
    if (!isDragging) return;
    if (deltaY > 80) setOpen(false);
    setDeltaY(0);
    setIsDragging(false);
  };

  const translateY = open ? `translateY(${deltaY}px)` : 'translateY(100%)';

  return (
    <div
      className={`
        fixed bottom-0 left-1/2 -translate-x-1/2 z-30 w-full max-w-[430px]
        transition-transform duration-300 ease-out
        ${open ? 'pointer-events-auto' : 'pointer-events-none'}
      `}
      style={{
        transform: translateY,
      }}
    >
      {/* 시트 */}
      <div
        className="bg-white rounded-t-3xl px-5 pt-3 pb-6 shadow-2xl"
        style={{
          height: '60vh',
          maxHeight: '64vh',
          touchAction: 'none',
        }}
        onTouchStart={handleTouchStart}
        onTouchMove={handleTouchMove}
        onTouchEnd={handleTouchEnd}
        role="dialog"
        aria-modal="true"
      >
        {/* 손잡이 */}
        <div
          className="flex justify-center mb-3 cursor-pointer"
          onClick={() => setOpen(false)}
        >
          <div className="w-12 h-1 bg-[var(--divider-1)] rounded-full" />
        </div>

        {/* 타이틀 */}
        <h2 className="title-2 text-center text-1 mb-4">{place.name}</h2>

        {/* 상세정보 */}
        <div className="space-y-2 mb-4">
          <div className="flex gap-2 items-center">
            <Navigation className="w-4 h-4 text-2 shrink-0" />
            <div className="body-2 text-1 leading-none truncate">
              {place.address || '정보 없음'}
            </div>
          </div>
          <div className="flex gap-2 items-center">
            <Phone className="w-4 h-4 text-2 shrink-0" />
            <div className="body-2 text-1 leading-none">
              {place.phone || '정보 없음'}
            </div>
          </div>
        </div>

        {/* Divider */}
        <div className="my-3 h-px bg-[var(--divider-1)]" />

        {/* 사용 가능한 기프티콘 */}
        <div className="mt-3">
          <div className="label-l text-1 mt-4 mb-2">사용 가능한 기프티콘</div>
          <GifticonHorizontalList
            items={gifticons}
            onItemClick={onGifticonClick}
          />
        </div>
      </div>
    </div>
  );
};

export default PlaceBottomSheet;
