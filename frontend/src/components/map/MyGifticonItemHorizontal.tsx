// src/components/common/MyGifticonItemHorizontal.tsx
import Button from '@/components/common/Button';
import UsedMark from '../wallet/UsedMark';

type Props = {
  gifticon_id: number;
  brand: string;
  title: string;
  expires_at?: string;
  offer_price?: number;
  image_url: string;
  onClick?: () => void;
  selected?: string;
  actionType?: 'detail' | 'use' | 'edit' | 'sell';
  /** 카드 바깥에서 내려주는 전체 카드 높이(px) */
  height: number;
  /** (선택) 이미지 영역이 차지할 비율: 0~1 (기본 0.55) */
  imageAreaRatio?: number;
};

const buttonLabelMap = {
  detail: '상세보기',
  use: '사용하기',
  edit: '가격수정',
  sell: '판매하기',
} as const;

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-';
  const date = new Date(dateStr);
  const y = date.getFullYear();
  const m = `${date.getMonth() + 1}`.padStart(2, '0');
  const d = `${date.getDate()}`.padStart(2, '0');
  return `${y}. ${m}. ${d}`;
};

export default function MyGifticonItemHorizontal({
  brand,
  title,
  expires_at,
  offer_price,
  image_url,
  onClick,
  selected,
  actionType = 'detail',
  height,
  imageAreaRatio = 0.55,
}: Props) {
  // 이미지 영역 높이(카드 높이 비율 기반, 최소/최대 클램프)
  const imageArea = Math.max(80, Math.min(height * imageAreaRatio, height - 90));

  return (
    <div
      className="relative w-full bg-3 radius-s p-s"
      style={{
        height,               // 부모가 정한 카드 전체 높이
        display: 'grid',
        gridTemplateRows: 'auto auto 1fr auto', // 이미지 / 브랜드 / 제품명+부가 / 버튼
        rowGap: '0.5rem',
      }}
    >
      {/* 이미지 영역 */}
      <div className="relative w-full overflow-hidden radius-s" style={{ height: imageArea }}>
        <img
          src={image_url}
          alt={title}
          className="w-full h-full object-contain"  // 잘림 없이 화면 크기에 맞춤
          loading="lazy"
          decoding="async"
        />
        {selected === 'used' && (
          <div className="absolute top-2 right-2 z-10 pointer-events-none">
            <UsedMark />
          </div>
        )}
      </div>

      {/* 브랜드 */}
      <div className="label-s text-1 truncate">{brand}</div>

      {/* 제목 / 부가 */}
      <div className="min-h-0 flex flex-col gap-1">
        <div className="label-m text-1 fw-700 w-full truncate">{title}</div>
        {offer_price !== undefined ? (
          <div className="label-s text-1">
            제안가 <span className="ml-1 text-green-600">{offer_price.toLocaleString()}원</span>
          </div>
        ) : (
          <div className="label-s text-1">
            유효기간 <span className="ml-1 text-3 fs-xs">{formatDate(expires_at)}</span>
          </div>
        )}
      </div>

      {/* 버튼 */}
      <div className="w-full flex justify-center pt-2">
        {selected !== 'used' && (
          <Button
            variant="primary"
            size="s"
            className="w-[150px] font-light"
            onClick={onClick}
          >
            {buttonLabelMap[actionType]}
          </Button>
        )}
      </div>
    </div>
  );
}
