// src/stores/useUserStore.ts
import { create } from 'zustand';
import { fetchUserData, type UserDataWire } from '@/api/mypage';

type UserState = {
  me: UserDataWire | null;
  error: string | null;
  inflight: Promise<UserDataWire> | null;
  ensureMe: () => Promise<UserDataWire>; // 이미 있으면 재호출 안 함
  clear: () => void;
};

export const useUserStore = create<UserState>((set, get) => ({
  me: null,
  error: null,
  inflight: null,

  ensureMe: async () => {
    const { me, inflight } = get();

    if (me) return me!;
    if (inflight) return inflight;
    const p = (async () => {
      try {
        const data = await fetchUserData();
        set({ me: data, error: null });
        return data;
      } catch (e: any) {
        set({ error: e?.message ?? '내 정보 조회 실패' });
        throw e;
      } finally {
        set({ inflight: null });
      }
    })();
    set({inflight: p});
    return p;
  },

  clear: () => set({ me: null, error: null, inflight: null }),
}));
