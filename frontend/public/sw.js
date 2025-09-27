// ===== 버전 태깅(업데이트 강제 반영용) =====
const SW_VERSION = "v5"; // ← 새 버전으로 변경

// ===== 설치 / 활성화 =====
self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", (e) =>
  e.waitUntil(
    (async () => {
      await clients.claim();
    })()
  )
);

// ===== fetch: Share Target + 공유 이미지 서빙 =====
self.addEventListener("fetch", (event) => {
  const url = new URL(event.request.url);

  // 1) Web Share Target (POST /share-target)
  if (url.pathname === "/share-target" && event.request.method === "POST") {
    event.respondWith(
      (async () => {
        const form = await event.request.formData();

        // 파일 찾기 (필드명이 image가 아닐 수도 있음 → 첫 번째 File 탐색)
        let imageFile = form.get("image");
        if (!(imageFile instanceof File)) {
          for (const [, val] of form.entries()) {
            if (val instanceof File) {
              imageFile = val;
              break;
            }
          }
        }

        // 텍스트 합치기 (title/text/url)
        const title = (form.get("title") || "").toString();
        const text = (form.get("text") || "").toString();
        const link = (form.get("url") || "").toString();
        const mergedText = [title, text, link].filter(Boolean).join("\n");

        // 이미지 캐시에 저장
        let imageId = "";
        if (imageFile instanceof File) {
          imageId = `${Date.now()}_${Math.random().toString(16).slice(2)}`;
          const cache = await caches.open("shared-media-v1");
          await cache.put(`/__shared__/image/${imageId}`, new Response(imageFile, {
            headers: { "content-type": imageFile.type || "application/octet-stream" },
          }));
        }

        // /wallet 리다이렉트
        const qs = new URLSearchParams({
          open: "regist",
          imageId,
          title,
          text: mergedText,
          swv: SW_VERSION,
        }).toString();

        const target = new URL(`/wallet?${qs}`, self.location.origin).toString();
        return Response.redirect(target, 303);
      })()
    );
    return;
  }

  // 2) 캐시에 저장한 공유 이미지 서빙
  if (event.request.method === "GET" && url.pathname.startsWith("/__shared__/image/")) {
    event.respondWith(
      (async () => {
        const cache = await caches.open("shared-media-v1");
        const hit = await cache.match(url.pathname);
        return hit || new Response("Not Found", { status: 404 });
      })()
    );
    return;
  }
});

// ====== 백엔드 NotificationType에 맞춘 타입별 제목/본문 템플릿 ======
const NOTIFICATION_CONFIG = {
  fork_created: {
    title: "새로운 찔러보기",
    getBody: (data) => `새로운 가격 제안이 도착했습니다.`,
    getUrl: (data) => data.post_id ? `/posts/${data.post_id}` : "/alert"
  },
  fork_accepted: {
    title: "찔러보기 수락",
    getBody: (data) => `찔러보기 제안이 수락되었습니다!`,
    getUrl: (data) => "/orders"
  },
  fork_rejected: {
    title: "찔러보기 거절",
    getBody: (data) => `찔러보기 제안이 거절되었습니다.`,
    getUrl: (data) => "/orders"
  },
  gifticon_expire_soon: {
    title: "기프티콘 만료 임박",
    getBody: (data) => `기프티콘 사용기한이 임박했습니다.`,
    getUrl: (data) => data.gifticon_id ? `/gifticons/${data.gifticon_id}` : "/wallet"
  },
  order_completed: {
    title: "거래 완료",
    getBody: (data) => `거래가 성공적으로 완료되었습니다.`,
    getUrl: (data) => data.post_id ? `/posts/${data.post_id}` : "/orders"
  },
  default: {
    title: "새 알림",
    getBody: (data) => "새로운 알림이 도착했습니다.",
    getUrl: (data) => "/alert"
  }
};

// ====== Push 이벤트 처리 (콘솔 + 서비스 템플릿 하이브리드) ======
self.addEventListener("push", (event) => {
  let rawData = {};
  
  try {
    rawData = event?.data?.json?.() || {};
  } catch (e) {
    console.warn("[SW] Push event JSON parse failed:", e);
  }

  const notif = rawData.notification ?? {};
  const fcmData = rawData.data || rawData;

  // 우선순위: 콘솔(notification) → 백엔드 data → 서비스 템플릿
  const notificationType = fcmData.type || "default";
  const config = NOTIFICATION_CONFIG[notificationType] || NOTIFICATION_CONFIG.default;

  const title = notif.title || fcmData.title || config.title;
  const body = notif.body || fcmData.body || config.getBody(fcmData);
  const targetUrl =
    fcmData.url ||
    rawData.fcmOptions?.link ||
    rawData.fcm_options?.link ||
    notif.click_action ||
    config.getUrl(fcmData);

  const notificationOptions = {
    body,
    icon: notif.icon || "/icon-192.png",
    badge: "/icon-192.png",
    image: notif.image,
    data: {
      ...fcmData,
      url: targetUrl,
      __fcm: { notif, fcmOptions: rawData.fcmOptions || rawData.fcm_options || null },
      timestamp: Date.now()
    },
    tag: `${notificationType}:${fcmData.post_id || fcmData.fork_id || fcmData.gifticon_id || "unknown"}`,
    renotify: true,
    requireInteraction: false,
    actions: getNotificationActions(notificationType, fcmData)
  };

  event.waitUntil(self.registration.showNotification(title, notificationOptions));
});

// ====== 알림 타입별 액션 버튼 정의 ======
function getNotificationActions(type, data) {
  switch (type) {
    case "fork_created":
      return [
        { action: "view", title: "자세히 보기" },
        { action: "dismiss", title: "나중에" }
      ];
    case "fork_accepted":
    case "fork_rejected":
      return [{ action: "view", title: "확인하기" }];
    case "gifticon_expire_soon":
      return [
        { action: "view", title: "기프티콘 보기" },
        { action: "dismiss", title: "나중에" }
      ];
    case "order_completed":
      return [{ action: "view", title: "주문 확인" }];
    default:
      return [{ action: "view", title: "확인" }];
  }
}

// ====== 알림 클릭 이벤트 처리 ======
self.addEventListener("notificationclick", (event) => {
  const notification = event.notification;
  const data = notification.data || {};
  const action = event.action;
  
  notification.close();
  
  if (action === "dismiss") return;
  
  const targetUrl =
    data.url ||
    data.__fcm?.fcmOptions?.link ||
    data.__fcm?.notif?.click_action ||
    "/alert";
  
  event.waitUntil(handleNotificationClick(targetUrl, data));
});

// ====== 알림 클릭 시 페이지 네비게이션 처리 ======
async function handleNotificationClick(targetUrl, notificationData) {
  try {
    const allClients = await clients.matchAll({ type: "window", includeUncontrolled: true });
    const matchingClient = allClients.find(client => 
      client.url && new URL(client.url).origin === self.location.origin
    );
    
    if (matchingClient) {
      await matchingClient.focus();
      matchingClient.postMessage({
        type: "NOTIFICATION_CLICK",
        url: targetUrl,
        data: notificationData
      });
    } else {
      await clients.openWindow(targetUrl);
    }
  } catch (error) {
    console.error("[SW] Navigation failed:", error);
    try {
      await clients.openWindow(targetUrl);
    } catch (fallbackError) {
      console.error("[SW] Fallback navigation failed:", fallbackError);
    }
  }
}

// ====== 알림 닫기 이벤트 처리 ======
self.addEventListener("notificationclose", (event) => {
  const data = event.notification.data || {};
  console.log("[SW] Notification closed:", {
    tag: event.notification.tag,
    data
  });
});

// ====== 메시지 이벤트 처리 (웹앱과의 통신) ======
self.addEventListener("message", (event) => {
  const { type, data } = event.data || {};
  switch (type) {
    case "SKIP_WAITING":
      self.skipWaiting();
      break;
    case "GET_VERSION":
      event.ports[0]?.postMessage({ version: SW_VERSION });
      break;
    case "CLEAR_NOTIFICATIONS":
      if (data?.tag) {
        self.registration.getNotifications({ tag: data.tag })
          .then(notifications => notifications.forEach(n => n.close()));
      }
      break;
    default:
      console.log("[SW] Received message:", event.data);
  }
});

// ====== 에러 처리 ======
self.addEventListener("error", (event) => {
  console.error("[SW] Service Worker error:", event.error);
});
self.addEventListener("unhandledrejection", (event) => {
  console.error("[SW] Unhandled promise rejection:", event.reason);
  event.preventDefault();
});

console.log(`[SW] Service Worker v${SW_VERSION} loaded`);
