import React from 'react';

type Props = {
  selected?: 'gifticon' | 'affiliate';
  onSelect?: (value: 'gifticon' | 'affiliate') => void;
};

const MapLabel: React.FC<Props> = ({ selected, onSelect }) => {
  const items: { key: 'gifticon' | 'affiliate'; label: string }[] = [
    { key: 'gifticon', label: '내가 가진 기프티콘' },
    { key: 'affiliate', label: '싸피 제휴' },
  ];

  return (
    <div className="flex gap-3">
      {items.map((item) => {
        const isSelected = selected === item.key;
        return (
          <button
            key={item.key}
            type="button"
            onClick={() => onSelect?.(item.key)}
            className={
              'px-4 h-9 rounded-full border label-m transition-colors ' +
              (isSelected
                ? 'bg-[var(--cta-secondary)] text-[var(--cta-secondary-text)] border-[var(--cta-secondary-text)]'
                : 'bg-1 text-2 border-[var(--divider-1)]')
            }
          >
            {item.label}
          </button>
        );
      })}
    </div>
  );
};

export default MapLabel;
