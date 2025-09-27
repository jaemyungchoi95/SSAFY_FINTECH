import { useMemo } from "react";
import Fuse from "fuse.js";
import { chosung, norm } from "@/lib/korean";
import type { SearchPostWire } from "@/api/search";

type FuseItem = SearchPostWire & {
  _brand_norm: string;
  _menu_norm: string;
  _brand_cho: string;
  _menu_cho: string;
};

export function useFuseIndex(items: SearchPostWire[]) {
  const prepared = useMemo<FuseItem[]>(
    () =>
      items.map((x) => ({
        ...x,
        _brand_norm: norm(x.brand),
        _menu_norm: norm(x.menu),
        _brand_cho: chosung(x.brand),
        _menu_cho: chosung(x.menu),
      })),
    [items]
  );

  const fuse = useMemo(
    () =>
      new Fuse(prepared, {
        includeScore: true,
        threshold: 0.38,         // 0(엄격) ~ 1(느슨). 0.35~0.45 권장
        ignoreLocation: true,
        distance: 100,
        minMatchCharLength: 2,
        keys: [
          { name: "brand", weight: 0.6 },
          { name: "menu", weight: 0.8 },
          { name: "_brand_norm", weight: 0.6 },
          { name: "_menu_norm", weight: 0.8 },
          { name: "_brand_cho", weight: 0.45 },  // 초성 매칭
          { name: "_menu_cho", weight: 0.7 },
        ],
      }),
    [prepared]
  );

  function search(q: string, limit = 10) {
    if (!q.trim()) return [];
    const query = norm(q);

    // 초성 키워드도 같이 시도
    const cho = chosung(q);

    // 1) 일반 검색
    const base = fuse.search(query, { limit });
    // 2) 초성 검색 
    const add = cho.length >= 2 ? fuse.search(cho, { limit }) : [];

    // 결과 합치고 중복 제거 (최고 점수 우선)
    const merged = [...base, ...add]
      .sort((a, b) => (a.score ?? 1) - (b.score ?? 1));
    const uniq = new Map<number, typeof merged[number]>();
    for (const r of merged) uniq.set(r.item.id, r);
    return Array.from(uniq.values()).slice(0, limit).map((r) => r.item);
  }

  return { search };
}
