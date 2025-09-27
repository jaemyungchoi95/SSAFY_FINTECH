// src/stores/useSearchStore.ts
import { create } from "zustand";

const LS_KEY = "recent_searches";

// localStorage 관련 함수들은 스토어 내부에서만 사용하도록 캡슐화합니다.
function loadRecentFromStorage(): string[] {
  try {
    const s = localStorage.getItem(LS_KEY);
    return s ? (JSON.parse(s) as string[]) : [];
  } catch {
    return [];
  }
}

function saveRecentToStorage(list: string[]) {
  // 최대 20개까지만 저장
  localStorage.setItem(LS_KEY, JSON.stringify(list.slice(0, 20)));
}

// 스토어의 상태(State)와 액션(Actions) 타입을 정의합니다.
interface SearchState {
  recent: string[];
  addRecent: (query: string) => void;
  removeRecent: (query: string) => void;
  clearAllRecent: () => void;
}

const useSearchStore = create<SearchState>((set) => ({
  // 1. 초기 상태: localStorage에서 데이터를 불러와 초기화합니다.
  recent: loadRecentFromStorage(),

  // 2. 액션: 상태를 변경하는 함수들
  addRecent: (query) => {
    const s = query.trim();
    if (!s) return;

    set((state) => {
      // 기존에 있던 검색어는 필터링으로 제거 (최신으로 올리기 위함)
      const nextRecent = [s, ...state.recent.filter((x) => x !== s)];
      saveRecentToStorage(nextRecent); // 변경된 목록을 localStorage에 저장
      return { recent: nextRecent };
    });
  },

  removeRecent: (query) => {
    set((state) => {
      const nextRecent = state.recent.filter((x) => x !== query);
      saveRecentToStorage(nextRecent);
      return { recent: nextRecent };
    });
  },

  clearAllRecent: () => {
    set(() => {
      saveRecentToStorage([]);
      return { recent: [] };
    });
  },
}));

export default useSearchStore;