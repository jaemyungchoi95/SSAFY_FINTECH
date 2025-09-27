import { initializeApp } from "firebase/app";
import { getMessaging, isSupported, getToken, deleteToken, onMessage } from "firebase/messaging";
import type { Messaging } from "firebase/messaging";

const firebaseConfig = {
  apiKey: import.meta.env.VITE_FB_API_KEY,
  authDomain: import.meta.env.VITE_FB_AUTH_DOMAIN,
  projectId: import.meta.env.VITE_FB_PROJECT_ID,
  storageBucket: import.meta.env.VITE_FB_STORAGE_BUCKET,
  messagingSenderId: import.meta.env.VITE_FB_SENDER_ID,
  appId: import.meta.env.VITE_FB_APP_ID,
  measurementId: import.meta.env.VITE_FB_MEASUREMENT_ID,
};

console.log("[FCM] firebaseConfig.projectId =", firebaseConfig.projectId);

const app = initializeApp(firebaseConfig);

let messaging: Messaging | undefined;

/** 브라우저가 FCM(Web Push)을 지원하는지 확인 후 messaging 인스턴스 준비 */
export async function setupMessaging() {
  const supported = await isSupported().catch((err) => {
    console.error("[FCM] isSupported check error:", err);
    return false;
  });
  console.log("[FCM] isSupported =", supported);

  if (!supported) return undefined;

  if (!messaging) {
    messaging = getMessaging(app);
    console.log("[FCM] messaging instance created");
  }
  return messaging;
}

/**
 * FCM Registration Token 발급
 * - Service Worker는 main.tsx 등에서 "한 번만" register하고,
 *   여기서는 이미 등록된 SW를 navigator.serviceWorker.ready로 받아 사용.
 */
export async function obtainFcmToken(): Promise<string | null> {
  const msg = await setupMessaging();
  if (!msg) {
    console.warn("[FCM] messaging not available");
    return null;
  }

  // (1) 권한
  if (Notification.permission !== 'granted') {
    const perm = await Notification.requestPermission();
    console.log('[FCM] permission after request =', perm);
    if (perm !== 'granted') return null;
  }

  // (2) VAPID 키 점검
  const vapid = import.meta.env.VITE_FB_VAPID_PUBLIC_KEY;
  if (!vapid || typeof vapid !== 'string' || vapid.length < 20) {
    console.error('[FCM] VAPID key seems invalid:', vapid);
    return null;
  }
  
  try {
    // (3) 등록된 SW 보장
    console.log("[FCM] waiting for serviceWorker.ready…");
    const swReg = await navigator.serviceWorker.ready;
    console.log("[FCM] serviceWorker.ready:", swReg.active?.scriptURL);
    console.log("[FCM] controller:", navigator.serviceWorker.controller);

    // (4) 토큰 발급
    const token = await getToken(msg, {
      vapidKey: vapid,
      serviceWorkerRegistration: swReg,
    });

    console.log("[FCM] getToken result:", token);
    return token ?? null;
  } catch (e: any) {
    console.error("[FCM] getToken error:", e?.name, e?.message || e);
    return null;
  }

  // try {
  //   console.log("[FCM] waiting for serviceWorker.ready…");
  //   const swReg = await navigator.serviceWorker.ready;
  //   console.log("[FCM] serviceWorker.ready:", swReg.active?.scriptURL);

  //   console.log("[FCM] vapidKey =", import.meta.env.VITE_FB_VAPID_PUBLIC_KEY);

  //   const token = await getToken(msg, {
  //     vapidKey: import.meta.env.VITE_FB_VAPID_PUBLIC_KEY,
  //     serviceWorkerRegistration: swReg,
  //   });

  //   console.log("[FCM] getToken result:", token);
  //   return token ?? null;
  // } catch (e: any) {
  //   console.error("[FCM] getToken error:", e?.name, e?.message || e);
  //   return null;
  // }
}

export async function issueFcmToken(): Promise<string | null> {
  return obtainFcmToken();
}

/** FCM 토큰 삭제 함수 */
export async function dropFcmToken(): Promise<void> {
  const msg = await setupMessaging();
  if (!msg) return;
  try { await deleteToken(msg); } catch (e) { console.warn("[FCM] deleteToken failed:", e); }
}

/** 포그라운드 메시지 수신 (탭이 열려 있을 때) */
export async function onForegroundMessage(cb: (payload: any) => void) {
  const msg = await setupMessaging();
  if (!msg) {
    console.warn("[FCM] onForegroundMessage: messaging not ready");
    return;
  }
  console.log("[FCM] onForegroundMessage: listener attached");
  onMessage(msg, (payload) => {
    console.log("[FCM] foreground message received:", payload);
    cb(payload);
  });
}