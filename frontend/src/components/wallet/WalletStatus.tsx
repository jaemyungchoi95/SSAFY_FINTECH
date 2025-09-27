import React from 'react';

type Props = { children: string; selected?: boolean; onClick?: () => void };

const WalletStatus: React.FC<Props> = ({ children, selected, onClick }) => {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-pressed={!!selected}
      className="cursor-pointer w-[120px] truncate"
    >
      <div
        className={[
          'text-center pb-1 border-b',
          selected
            ? 'border-[var(--primary)] text-[var(--primary)] fw-700'
            : 'border-[var(--divider-2)] text-3 fw-400',
        ].join(' ')}
      >
        {children}
      </div>
    </button>
  );
};

export default WalletStatus;
