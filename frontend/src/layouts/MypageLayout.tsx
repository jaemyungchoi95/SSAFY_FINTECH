import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from '@/components/common/Header';

const MypageLayout: React.FC = () => {
  return (
    <div className="min-h-dvh bg-[var(--bg-2)]">
      <div className="relative mx-auto w-full max-w-[430px] min-h-dvh bg-1">
        <Header />
        <main className="pt-[56px]">
          <Outlet />
        </main>
      </div>
    </div>
  );
};

export default MypageLayout;
