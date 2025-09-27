import { Routes, Route, Navigate } from 'react-router-dom';

// layouts
import AppLayout from '@/layouts/AppLayout';
import OnboardingLayout from '@/layouts/OnboardingLayout';
import MypageLayout from '@/layouts/MypageLayout';

// page imports
import TradeBrandPage from './pages/trade/TradeBrandPage';
import TradeDetailPage from './pages/trade/TradeDetailPage';
import TradeMainPage from './pages/trade/TradeMainPage';
import TradeRegistPage from './pages/trade/TradeRegistPage';
import AlertPage from './pages/AlertPage';
import MainPage from './pages/mainPage';
import MapMainPage from './pages/MapMainPage';
import MyPage from './pages/MyPage';
import WalletMainPage from './pages/WalletMainPage';
import OnBoarding from './pages/OnBoarding';
import SearchPage from './pages/trade/SearchPage';
import SearchResultPage from './pages/trade/SearchResultPage';

import FcmRegistrar from './utils/FcmRegistrar';
import SsoSniffer from './utils/SsoSniffer';

function App() {
  return (
    <>
      {/* SSO 라우트 감지 */}
      <SsoSniffer />
      <FcmRegistrar />

      <Routes>
        {/* 루트 진입시 한 번만 목적지로 보냄 */}
        {/* <Route path="/" element={<RouteGate />} /> */}

        {/* 초기 진입은 온보딩으로 고정 */}
        <Route path="/" element={<Navigate to="/onboarding" replace />} />

        {/* ===== 온보딩 Header/Footer X ===== */}
        <Route element={<OnboardingLayout />}>
          <Route path="/onboarding" element={<OnBoarding />} />
        </Route>

        <Route element={<MypageLayout />}>
            <Route path="/mypage" element={<MyPage />} />
        </Route>

        {/* Bearer jwt token 저장 및 리다이렉트를 위한 페이지 */}

        {/* ===== 일반 Header/Footer O ===== */}
        <Route element={<AppLayout />}>
          <Route path="/main" element={<MainPage />} />
          <Route path="/wallet" element={<WalletMainPage />} />

          <Route path="/map">
            <Route index element={<MapMainPage />} />
          </Route>

          <Route path="/alert" element={<AlertPage />} />

          <Route path="/trade">
            <Route index element={<TradeMainPage />} />
            <Route path="search" element={<SearchPage />} />
            <Route path="search/results" element={<SearchResultPage />} />
            <Route path="/trade/brand/:brandId" element={<TradeBrandPage />} />
            <Route path="post/:gifticonNo" element={<TradeDetailPage />} />
            <Route path="regist" element={<TradeRegistPage />} />
            {/* 수정하기로 이동할 시 기존 post를 불러오기 위한 페이지 */}
            <Route path="regist/:postId" element={<TradeRegistPage />} />
          </Route>
        </Route>

        {/* 나머지 경로 → 메인으로 */}
        {/* <Route path="*" element={<Navigate to="/" replace />} /> */}
        <Route path="*" element={<Navigate to="/onboarding" replace />} />
      </Routes>
    </>
  );
}

export default App;
