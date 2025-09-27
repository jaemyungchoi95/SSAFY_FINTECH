// import { create } from 'zustand';
// import { fetchUnreadCount, markNotificationRead } from '@/api/alert';

// function sleep(ms: number) { return new Promise(res => setTimeout(res, ms)); }

// export type AlertState = {
//   unread: number;
//   _reqId: number;
//   setUnread: (n: number) => void;
//   refresh: (userId: number) => Promise<void>;
//   markReadAndDec: (notificationId: number, userId: number) => Promise<boolean>;
// };

// const globalKey = '__alertStore__' as const;

// export const useAlertStore = 
// (window as any)[globalKey] ??
//   ((window as any)[globalKey] = create<AlertState>((set, get) => ({
//   unread: 0,
//   _reqId: 0,

//   setUnread: (n) => set({ unread: n }),
  
//   refresh: async (userId) => {
//     if (!Number.isFinite(userId)) return; // 안전 가드
//     const my = get()._reqId + 1;
//     set({ _reqId: my });                 // ★ 시작할 때 고정
//     const n = await fetchUnreadCount(userId);
//     if (get()._reqId === my) set({ unread: n });
//   },
  
//   markReadAndDec: async (notificationId, userId) => {
//     if (!Number.isFinite(userId)) return false;
  
//     // 낙관적 감소
//     set(s => ({ unread: Math.max(0, s.unread - 1) }));

//     try {
//       await markNotificationRead(notificationId, userId);

//       // 2) 서버 지연 흡수용 재시도 (150ms, 300ms, 600ms)
//       const my = get()._reqId + 1;
//       set({ _reqId: my });
      
//       const delays = [150, 300, 600];
//       let chosen = get().unread;  // 현재 낙관값을 기준선으로

//       for (const d of delays) {
//         await sleep(d);
//         const n = await fetchUnreadCount(userId);
//         if (get()._reqId !== my) return true; // 최신 요청 우선

//         // 서버 값이 현재보다 크면(뒤늦게 반영) 무시하고 계속 대기
//         if (n > get().unread) continue;

//         chosen = n;           // 서버 값이 같거나 더 작아졌으면 채택
//         break;              // 조기 종료
//       }

//       // if (get()._reqId === my) set({ unread: last });
//       if (get()._reqId === my) {
//         set(s => ({ unread: Math.min(s.unread, chosen) }));
//       }

//       return true; 
//     } catch {
//       // 실패시 롤백
//       set(s => ({ unread: s.unread + 1 }));
//       return false;
//     }
//   },
// })));

import { create } from 'zustand';
import { fetchUnreadCount, markNotificationRead } from '@/api/alert';

const sleep = (ms: number) => new Promise(res => setTimeout(res, ms));

export type AlertState = {
  unread: number;
  _reqId: number;
  setUnread: (n: number) => void;
  refresh: (userId: number) => Promise<void>;
  markReadAndDec: (notificationId: number, userId: number) => Promise<boolean>;

  // 디버깅용: 인스턴스 식별자
  __storeId: number;
};

function createAlertStore() {
  return create<AlertState>((set, get) => ({
    unread: 0,
    _reqId: 0,
    __storeId: Date.now(), // 인스턴스가 2개면 값이 다르게 찍힘

    setUnread: (n) => set({ unread: n }),

    refresh: async (userId) => {
      if (!Number.isFinite(userId)) return;
      const my = get()._reqId + 1;
      set({ _reqId: my });
      const n = await fetchUnreadCount(userId);
      if (get()._reqId === my) set({ unread: n });
    },

    markReadAndDec: async (notificationId, userId) => {
      if (!Number.isFinite(userId)) return false;

      // ✅ 옵티미스틱 1회만 (중복 호출 금지)
      set(s => ({ unread: Math.max(0, s.unread - 1) }));

      try {
        await markNotificationRead(notificationId, userId);

        // 서버 반영 지연 흡수
        const my = get()._reqId + 1;
        set({ _reqId: my });

        const delays = [150, 300, 600];
        let chosen = get().unread; // 현재(낙관) 값 기준

        for (const d of delays) {
          await sleep(d);
          const n = await fetchUnreadCount(userId);
          if (get()._reqId !== my) return true; // 최신 요청이 있으면 중단

          if (n > get().unread) continue; // 서버 값이 더 크면(뒤늦음) 스킵
          chosen = n; // 같거나 더 작아지면 채택
          break;
        }

        if (get()._reqId === my) {
          set(s => ({ unread: Math.min(s.unread, chosen) }));
        }
        return true;
      } catch {
        // 실패 롤백
        set(s => ({ unread: s.unread + 1 }));
        return false;
      }
    },
  }));
}

// 🔒 전역 싱글톤 보장
export const useAlertStore =
  (globalThis as any).__alertStore__ ?? ((globalThis as any).__alertStore__ = createAlertStore());
