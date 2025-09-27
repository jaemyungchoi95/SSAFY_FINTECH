import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import './index.css';
import App from './App.tsx';
import { BrowserRouter } from 'react-router-dom';

// ==== Firebase ====
import { initializeApp, getApps /* ✅ 추가 */ } from 'firebase/app'; // ✅
import { getMessaging, getToken, onMessage } from 'firebase/messaging';

// ✅ 서버 등록 함수 임포트 (이미 있다면 위치만 맞추면 됨)
import { registerFcmToken } from '@/lib/pushRegister'; // ✅ 추가

// ===== env 변수 읽기 =====
const firebaseConfig = {
  apiKey: import.meta.env.VITE_FB_API_KEY,
  authDomain: import.meta.env.VITE_FB_AUTH_DOMAIN,
  projectId: import.meta.env.VITE_FB_PROJECT_ID,
  storageBucket: import.meta.env.VITE_FB_STORAGE_BUCKET,
  messagingSenderId: import.meta.env.VITE_FB_SENDER_ID,
  appId: import.meta.env.VITE_FB_APP_ID,
  measurementId: import.meta.env.VITE_FB_MEASUREMENT_ID,
};

const VAPID_PUBLIC_KEY = import.meta.env.VITE_FB_VAPID_PUBLIC_KEY;

// 이중 초기화 방지: 이미 앱 있으면 재사용
const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig); 

async function setupFCMWithSW() {
  if (!('serviceWorker' in navigator) || !('Notification' in window)) return null;

  // VAPID 키 최소 검증 (없거나 짧으면 중단)
  if (!VAPID_PUBLIC_KEY || typeof VAPID_PUBLIC_KEY !== 'string' || VAPID_PUBLIC_KEY.length < 20) { 
    console.error('[FCM] Invalid VAPID key. Check VITE_FB_VAPID_PUBLIC_KEY');  
    return null;
  }

  // 알림 권한 요청
  const permission = await Notification.requestPermission();
  if (permission !== 'granted') return null;

  // 하나의 서비스워커(sw.js)만 사용
  const reg = await navigator.serviceWorker.register('/sw.js');

  // SW 활성 보장 후 진행(안정성↑)
  const swReady = await navigator.serviceWorker.ready;                 // 추가
  const messaging = getMessaging(app);

  // 반드시 serviceWorkerRegistration 전달
  const token = await getToken(messaging, {
    vapidKey: VAPID_PUBLIC_KEY,
    serviceWorkerRegistration: swReady, // reg 대신 ready 사용 (이미 active 보장)
  });

  if (token) {
    console.log('[FCM] token:', token);
    // 서버에 즉시 등록 (이 줄이 핵심!)
    await registerFcmToken(token);
  }

  // 포그라운드 메시지 수신
  onMessage(messaging, (payload) => {
    console.log('[FCM] foreground message:', payload);
    // 앱이 열려 있을 때는 토스트/배지 등 직접 UI 처리
  });

  // SW → 클라이언트 postMessage 수신 (알림 클릭 시 라우팅용)
  navigator.serviceWorker.addEventListener('message', (e) => {
    const data = e.data;
    if (data?.type === 'NAVIGATE' && typeof data.url === 'string') {
      window.location.assign(data.url);
    }
  });

  return token;
}

const root = createRoot(document.getElementById('root')!);

// React 앱 렌더링
root.render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);

// FCM + ServiceWorker 설정
setupFCMWithSW().catch((err) => {
  console.error('[FCM] setup failed:', err);
});


// import { StrictMode } from 'react';
// import { createRoot } from 'react-dom/client';
// import './index.css';
// import App from './App.tsx';
// import { BrowserRouter } from 'react-router-dom';

// // MSW 활성화 함수
// // async function enableMocking() {
// //   if (!import.meta.env.DEV) {
// //     return;
// //   }
// //   // MSW 브라우저 워커를 가져온다.
// //   const { worker } = await import('./mocks/browser.ts');

// //   return worker.start({
// //     // 처리되지 않은 요청은 실제 네트워크로 보내도록 허용
// //     onUnhandledRequest: 'bypass',
// //   });
// // }

// const root = createRoot(document.getElementById('root')!);

// if ('serviceWorker' in navigator) {
//   // FCM 푸시용
//   navigator.serviceWorker
//     .register('/firebase-messaging-sw.js')
//     .then(() => console.log('FCM Service Worker registered'))
//     .catch(console.error);

//   // PWA 기능용
//   window.addEventListener('load', () => {
//     navigator.serviceWorker
//       .register('/sw.js')
//       .then(() => console.log('PWA Service Worker registered'))
//       .catch(console.error);
//   });
// }

// // npm run dev 환경에서 msw 적용 / 실제 빌드시에는 자동으로 적용되지 않음.
// // enableMocking().then(() => {
// //   root.render(
// //     <StrictMode>
// //       <BrowserRouter>
// //         <App />
// //       </BrowserRouter>
// //     </StrictMode>,
// //   );
// // });

// // 만약 npm rin dev 환경에서 실제 서버데이터 호출이 필요할 경우 아래의 코드 주석해제 및 윗부분 코드 주석
// root.render(
//   <StrictMode>
//     <BrowserRouter>
//       <App />
//     </BrowserRouter>
//   </StrictMode>,
// );
