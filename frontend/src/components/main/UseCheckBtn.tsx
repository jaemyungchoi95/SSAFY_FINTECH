import React from 'react';
import usedIcon from '@/assets/quick/check-Photoroom-Photoroom 1.png';

type Props = { onClick?: () => void; className?: string; floating?: boolean };

const UseCheckBtn: React.FC<Props> = ({
  onClick,
  className = '',
  floating = true,
}) => {
  return (
    <button
      onClick={onClick}
      className={`${floating ? 'absolute right-3 top-3' : ''} flex justify-center w-[140px] h-[36px] px-[5px] py-[5px] z-20 radius-xs bg-[var(--green-50)] text-[var(--text-2)] ${className}`}
      aria-label="사용완료 처리"
    >
      <div className="flex items-center">
        <img src={usedIcon} alt="" />
        <span className="fs-md font-semibold">사용하기</span>
      </div>
    </button>
  );
};

export default UseCheckBtn;
