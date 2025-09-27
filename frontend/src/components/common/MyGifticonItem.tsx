import UsedMark from '../wallet/UsedMark';
import Button from './Button';

type MyGifticonItemProps = {
  gifticon_id: number;
  brand: string;
  title: string;
  expires_at?: string;
  offer_price?: number;
  image_url: string;
  onClick?: () => void;
  selected?: string;
  context?: 'default' | 'mypage';
  actionType?: 'detail' | 'use' | 'edit' | 'sell';
  /** 옵션: 부모에서 내려주는 카드 높이(px). 없으면 기존처럼 auto */
  height?: number;
};

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-';
  const date = new Date(dateStr);
  const y = date.getFullYear();
  const m = `${date.getMonth() + 1}`.padStart(2, '0');
  const d = `${date.getDate()}`.padStart(2, '0');
  return `${y}. ${m}. ${d}`;
};

const buttonLabelMap = {
  detail: '상세보기',
  use: '사용하기',
  edit: '가격수정',
  sell: '판매하기',
} as const;

const MyGifticonItem = ({
  brand,
  title,
  expires_at,
  offer_price,
  image_url,
  onClick,
  selected,
  actionType,
  height,
}: MyGifticonItemProps) => {
  return (
    <div
      className="relative w-full bg-3 radius-s p-s"
      style={{
        // 카드 전체 높이를 고정(전달되면), 스크롤 없이 버튼이 보이도록 내부가 줄어듦
        height: height ? `${height}px` : undefined,
        display: 'grid',
        gridTemplateRows: 'auto auto 1fr auto', // 이미지 / 브랜드 / (제목+부가) / 버튼
        rowGap: '0.5rem',
        // minHeight: '230px', // 너무 작아지는 것 방지 (원하면 조절)
      }}
    >
    <div className="relative w-full">
    {/* <div className="relative w-full overflow-hidden radius-s" style={{ aspectRatio: '16 / 9' }}> */}
    {/* <div className="flex flex-col items-start p-s gap-s bg-3 radius-s w-full relative min-h-[230px]"> */}
      {/* 이미지 */}
      <img
        src={image_url}
        alt={title}
        className="w-full h-[100px] object-cover radius-s mb-2"
        />
      {selected === 'used' && (
        <div className="absolute top-4 right-4 z-10 pointer-events-none">
          <UsedMark />
        </div>
      )}
      </div>
      {/* 브랜드명 */}
      <div className="label-s text-1 truncate">{brand}</div>

      {/* 상품명 */}
      <div className="label-m text-1 fw-700 w-full truncate">{title}</div>

      {/* 유효기간 / 제안가 */}
      {offer_price !== undefined ? (
        <div className="label-s text-1  truncate">
          제안가{' '}
          <span className="ml-1 text-green-600">
            {offer_price.toLocaleString()}원
          </span>
        </div>
      ) : (
        <div className="label-s text-1  truncate">
          유효기간{' '}
          <span className="ml-1 text-3 fs-xs">{formatDate(expires_at)}</span>
        </div>
      )}

      <div className="w-full flex justify-center pt-2">
        {selected !== 'used' && (
          <Button
          variant="primary"
          size="s"
          className="w-full font-light"
          onClick={onClick}
          >
            {actionType ? buttonLabelMap[actionType] : '상세보기'}
          </Button>
        )}
      </div>
    </div>
  );
};

export default MyGifticonItem;
