// src/pages/trade/SearchPage.tsx
import React, { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Clock, Search, X } from 'lucide-react';
import useSearchStore from '@/stores/useSearchStore'; // 1. 스토어 import

export default function SearchPage() {
  const nav = useNavigate();
  const [q, setQ] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  // 2. Zustand 스토어에서 상태와 액션을 가져옵니다.
  const { recent, addRecent, removeRecent, clearAllRecent } = useSearchStore();

  // 3. 로컬 상태(useState) 및 관련 로직(useEffect, localStorage 함수들)은 모두 제거합니다.
  useEffect(() => {
    // 첫 진입 시 자동 포커스
    setTimeout(() => inputRef.current?.focus(), 0);
  }, []);

  function submitSearch(value = q) {
    const s = value.trim();
    if (!s) return;

    // 4. 스토어의 액션을 호출합니다. 상태 업데이트와 localStorage 저장이 한번에 처리됩니다.
    addRecent(s);

    nav(`/trade/search/results?q=${encodeURIComponent(s)}`);
  }

  // removeOne, clearAll 함수는 이제 스토어 액션을 호출하기만 하면 됩니다.
  function removeOne(word: string) {
    removeRecent(word);
  }
  function clearAll() {
    clearAllRecent();
  }

  return (
    <div className="bg-white min-h-dvh px-6">
      {/* 상단 검색 입력 (수정 없음) */}
      <div className="py-2 pt-5 bg-white sticky top-14 z-40">
        <label className="relative block">
          <Search
            className="absolute left-3 top-1/2 -translate-y-1/2"
            size={18}
          />
          <input
            type="search"
            placeholder="검색어를 입력해주세요"
            className="w-full h-10 pl-10 pr-3 radius-s border border-zinc-200 text-sm placeholder:text-zinc-400 focus:ring-2"
            value={q}
            onChange={(e) => setQ(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && submitSearch()}
          />
        </label>
      </div>

      {/* 최근 검색 (수정 없음, 스토어의 'recent' 상태를 사용하므로 자동으로 업데이트됨) */}
      <section className="p-2">
        <div className="flex items-center justify-between py-3">
          <h3 className="text-sm text-zinc-500">최근 검색</h3>
          {recent.length > 0 && (
            <button className="text-xs text-zinc-400" onClick={clearAll}>
              전체 기록 삭제
            </button>
          )}
        </div>

        {recent.length === 0 ? (
          <p className="text-sm text-zinc-400">최근 검색어가 없습니다.</p>
        ) : (
          <ul>
            {recent.map((word) => (
              <li key={word} className="flex items-center justify-between py-3">
                <button
                  className="flex items-center gap-2 flex-1 text-left"
                  onClick={() => submitSearch(word)}
                >
                  <Clock size={16} className="text-zinc-400" />
                  <span className="text-[15px]">{word}</span>
                </button>
                <button
                  aria-label="삭제"
                  className="p-1 text-zinc-400"
                  onClick={() => removeOne(word)}
                >
                  <X size={16} />
                </button>
              </li>
            ))}
          </ul>
        )}
      </section>

      {/* 키보드 안전 영역 (수정 없음) */}
      <div className="h-6 pb-[env(safe-area-inset-bottom)]" />
    </div>
  );
}
