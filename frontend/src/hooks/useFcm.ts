// useFcm.ts
import { useEffect, useState } from "react";
import { obtainFcmToken, onForegroundMessage, setupMessaging } from "@/firebase/firebase";

export function useFcm() {
  const [permission, setPermission] = useState<NotificationPermission>(Notification.permission);
  const [token, setToken] = useState<string | null>(null);
  const [lastPayload, setLastPayload] = useState<any>(null);

  useEffect(() => {
    (async () => {
      await setupMessaging();
      // ✅ 이미 허용된 상태라면 자동 발급 (→ SW 등록도 여기서 수행)
      if (Notification.permission === "granted" && !token) {
        const t = await obtainFcmToken();
        setToken(t);
        console.log("FCM Token (auto):", t);
      }
    })();
  }, []);

  const requestPermission = async () => {
    const p = await Notification.requestPermission();
    setPermission(p);
    if (p === "granted") {
      const t = await obtainFcmToken();
      setToken(t);
      console.log("FCM Token:", t);
    }
    return p === "granted";
  };

  useEffect(() => {
    onForegroundMessage((payload) => setLastPayload(payload));
  }, []);

  return { permission, token, lastPayload, requestPermission };
}
