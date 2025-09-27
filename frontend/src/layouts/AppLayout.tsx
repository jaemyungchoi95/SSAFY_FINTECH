import { Outlet } from 'react-router-dom';
import Header from '@/components/common/Header';
import Footer from '@/components/common/Footer';

const APP_MAX_W = 'max-w-[430px]';

export default function AppLayout() {
  return (
    // 바깥 배경 (좌우 여백)
    <div className="min-h-dvh bg-[var(--bg-2)]">
      {/* 앱 프레임 (중앙정렬 + 상대좌표계) */}
      <div className={`relative mx-auto w-full ${APP_MAX_W} min-h-dvh bg-1`}>
        {/* 헤더 */}
        <Header />

        {/* 본문 */}
        <main className="pt-[56px] pb-[76px]">
          <Outlet />
        </main>

        {/* 푸터 */}
        <Footer />
      </div>
    </div>
  );
}
