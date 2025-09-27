import React from 'react';
import type { PostListItem } from '@/api/trade';

type Props = {
  item: PostListItem;
  /**
   * 메인: "brand"  → 브랜드명 노출
   * 브랜드 상세 등: "expiry" → 유효기간 노출
   */
  subInfoMode?: 'brand' | 'expiry';
  onClick?: () => void;
  disabled?: boolean;
  className?: string;
};

function TradeGifticonItem({
  item,
  subInfoMode = 'brand',
  onClick,
  disabled,
  className = '',
}: Props) {
  const { menuImageUrl, menuName, brandName, menuPrice, postPrice, expiresAt } =
    item;

  const pct =
    menuPrice > 0
      ? Math.max(0, Math.round(((menuPrice - postPrice) / menuPrice) * 100))
      : undefined;

  // 하위 텍스트
  const subText =
    subInfoMode === 'expiry'
      ? expiresAt
        ? `유효기간 ${formatDate(expiresAt)}`
        : '유효기간 정보 없음'
      : (brandName ?? '');

  const handleKeyDown: React.KeyboardEventHandler<HTMLDivElement> = (e) => {
    if (disabled) return;
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault();
      onClick?.();
    }
  };

  return (
    <div
      role="button"
      tabIndex={disabled ? -1 : 0}
      aria-disabled={disabled}
      onClick={disabled ? undefined : onClick}
      onKeyDown={handleKeyDown}
      className={[
        'flex items-center gap-4 p-3 radius-m bg-1',
        'transition-transform duration-200 [touch-action:manipulation]',
        disabled
          ? 'opacity-60 pointer-events-none'
          : 'active:scale-[0.99] hover:scale-[1.02]',
        className,
      ].join(' ')}
    >
      {/* 썸네일 */}
      <div className="w-18 h-18 mr-8 radius-s ring-1 ring-[var(--cta-secondary-hover)] overflow-hidden grid place-items-center shrink-0">
        <img
          src={menuImageUrl}
          alt={menuName}
          className="w-full h-full object-cover"
          draggable={false}
        />
      </div>

      {/* 본문 */}
      <div className="">
        <p className="body-1 text-1 leading-[1] truncate">{menuName}</p>
        <p className="body-2 text-3 leading-[1] truncate">{subText}</p>
        <div className="mt-[2px] flex items-center gap-1.5 leading-none">
          {typeof pct === 'number' && (
            <span className="label-s text-[var(--primary)]">{pct}%</span>
          )}
          <span className="label-m font-semibold leading-none">
            {formatWon(postPrice)}
          </span>
          {menuPrice ? (
            <span className="label-s text-[var(--text-4)] line-through leading-none">
              {formatWon(menuPrice)}
            </span>
          ) : null}
        </div>
      </div>
    </div>
  );
}

/* ---------- utils ---------- */
function formatWon(n?: number) {
  if (typeof n !== 'number' || isNaN(n)) return '-';
  return `${n.toLocaleString()}원`;
}

function formatDate(s: string) {
  const d = new Date(s);
  if (!isNaN(d.getTime())) {
    const yy = d.getFullYear();
    const mm = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    return `${yy}.${mm}.${dd}`;
  }
  return s;
}

export default TradeGifticonItem;
