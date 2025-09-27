// // src/pages/trade/SearchResultPage.tsx
// import React, { useEffect, useMemo, useState } from "react";
// import { useNavigate, useSearchParams } from "react-router-dom";
// import DropdownFilter from "@/components/common/DropdownFilter";
// import TradeGifticonItem from "@/components/trade/TradeGifticonItem";
// import { fetchPosts, /* 권장: fetchSearchPosts */ } from "@/api/trade";
// import type { PostSummaryWire } from "@/api/trade";

// const OPTIONS = ["최신순","추천순","가격순","임박순"] as const;

// const queryToIndex = (s: string | null) =>
//   s === "recommended" ? 1 : s === "price" ? 2 : s === "expire" ? 3 : 0;
// const indexToQuery = (i: number) =>
//   i === 1 ? "recommended" : i === 2 ? "price" : i === 3 ? "expire" : "latest";

// export default function SearchResultPage() {
//   const nav = useNavigate();
//   const [sp, setSp] = useSearchParams();
//   const q = sp.get("q") ?? "";

//   const [selectedIdx, setSelectedIdx] = useState<number>(queryToIndex(sp.get("sort")));
//   const [raw, setRaw] = useState<PostSummaryWire[]>([]);
//   const [loading, setLoading] = useState(false);
//   const [err, setErr] = useState<string | null>(null);

//   /** 결과 로드 */
//   useEffect(() => {
//     if (!q) return;
//     let alive = true;
//     (async () => {
//       try {
//         setLoading(true);
//         setErr(null);

//         // ✅ 실제로는 fetchSearchPosts(q) 같은 API를 쓰는 걸 추천
//         const all = await fetchPosts();
//         const filtered = all.filter(
//           (p) => p.menu_name.includes(q) || p.brand_name?.includes(q)
//         );
//         if (alive) setRaw(filtered as PostSummaryWire[]);
//       } catch (e: any) {
//         if (alive) setErr(e?.message ?? "검색 결과를 불러오지 못했습니다.");
//       } finally {
//         if (alive) setLoading(false);
//       }
//     })();
//     return () => { alive = false; };
//   }, [q]);

//   /** sort 파라미터 동기화 */
//   useEffect(() => {
//     setSp(prev => {
//       const next = new URLSearchParams(prev);
//       next.set("sort", indexToQuery(selectedIdx));
//       return next;
//     }, { replace: true });
//   }, [selectedIdx, setSp]);

//   /** 정렬 */
//   const sorted = useMemo(() => {
//     const arr = [...raw];
//     switch (selectedIdx) {
//       case 0: // 최신순
//         return arr.sort((a,b) => +new Date(b.created_at) - +new Date(a.created_at));
//       case 1: { // 추천순(할인율 높은 순)
//         const disc = (x: PostSummaryWire) =>
//           x.discount_rate ?? (x.menu_price > 0 ? (x.menu_price - x.post_price) / x.menu_price : 0);
//         return arr.sort((a,b) => {
//           const d = disc(b) - disc(a);
//           if (d) return d;
//           return +new Date(b.created_at) - +new Date(a.created_at);
//         });
//       }
//       case 2: // 가격순(낮은 가격)
//         return arr.sort((a,b) => (a.post_price ?? 0) - (b.post_price ?? 0));
//       case 3: // 임박순(유효기간 이른 순)
//         return arr.sort(
//           (a,b) => +(new Date(a.expire_at ?? a.created_at)) - +(new Date(b.expire_at ?? b.created_at))
//         );
//       default:
//         return arr;
//     }
//   }, [raw, selectedIdx]);

//   return (
//     <div className="bg-white">
//       {/* 상단바: 제목 + 정렬 */}
//       <div className="sticky top-0 z-10 bg-white">
//         <div className="h-12 px-4 flex items-center justify-between">
//           <h1 className="text-base font-semibold">
//             “{q}” 검색 결과 {sorted.length ? `(${sorted.length})` : ""}
//           </h1>
//           <DropdownFilter
//             placement="right"
//             options={OPTIONS}
//             defaultValue={OPTIONS[selectedIdx]}
//             onChangeIndex={setSelectedIdx}
//           />
//         </div>
//       </div>

//       <section className="px-4 pb-24">
//         {loading && (
//           <div className="space-y-3 py-3">
//             {Array.from({ length: 6 }).map((_, i) => (
//               <div key={i} className="h-24 rounded-2xl bg-zinc-50 animate-pulse" />
//             ))}
//           </div>
//         )}

//         {err && !loading && <p className="text-sm text-red-500 py-4">{err}</p>}

//         {!loading && !err && sorted.length === 0 && (
//           <p className="text-sm text-zinc-400 py-4">“{q}”에 대한 결과가 없습니다.</p>
//         )}

//         {!loading && !err && (
//           <div className="space-y-3">
//             {sorted.map((item) => (
//               <TradeGifticonItem
//                 key={item.post_id}
//                 item={item}
//                 subInfoMode="brand" // 검색 페이지는 브랜드 노출이 자연스럽습니다
//                 onClick={() => nav(`/trade/post/${item.post_id}`)} // ✅ 상세 이동
//               />
//             ))}
//           </div>
//         )}
//       </section>
//     </div>
//   );
// }

// src/pages/trade/SearchResultPage.tsx
import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import DropdownFilter from "@/components/common/DropdownFilter";
import TradeGifticonItem from "@/components/trade/TradeGifticonItem";
import { fetchPosts, type PostListItem, type SortMode } from "@/api/trade";

const OPTIONS = ["최신순", "추천순", "가격순", "임박순"] as const;

const queryToIndex = (s: string | null) =>
  s === "recommended" ? 1 : s === "price" ? 2 : s === "expire" ? 3 : 0;
const indexToQuery = (i: number) =>
  i === 1 ? "recommended" : i === 2 ? "price" : i === 3 ? "expire" : "latest";
const indexToSortMode = (i: number): SortMode =>
  i === 2 ? "PRICE_ASC" : i === 3 ? "EXPIRY_ASC" : "LATEST";

export default function SearchResultPage() {
  const nav = useNavigate();
  const [sp, setSp] = useSearchParams();
  const q = sp.get("q") ?? "";

  const [selectedIdx, setSelectedIdx] = useState<number>(queryToIndex(sp.get("sort")));
  const [items, setItems] = useState<PostListItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  // 서버 정렬 → 클라 필터
  useEffect(() => {
    if (!q) return;
    let alive = true;
    (async () => {
      try {
        setLoading(true);
        setErr(null);
        const res = await fetchPosts({ sortMode: indexToSortMode(selectedIdx), limit: 50 });
        if (!alive) return;
        const needle = q.trim().toLowerCase();
        const filtered = res.items.filter(
          (p) =>
            p.menuName.toLowerCase().includes(needle) ||
            p.brandName.toLowerCase().includes(needle)
        );
        setItems(filtered);
      } catch (e: any) {
        if (alive) setErr(e?.message ?? "검색 결과를 불러오지 못했습니다.");
      } finally {
        if (alive) setLoading(false);
      }
    })();
    return () => {
      alive = false;
    };
  }, [q, selectedIdx]);

  // sort 쿼리 동기화
  useEffect(() => {
    setSp(
      (prev) => {
        const next = new URLSearchParams(prev);
        next.set("sort", indexToQuery(selectedIdx));
        return next;
      },
      { replace: true }
    );
  }, [selectedIdx, setSp]);

  // 추천순은 서버가 아직 미구현 → LATEST로 동작 중. 필요하면 안내 문구 추가 가능
  const titleCount = useMemo(() => (items.length ? `(${items.length})` : ""), [items.length]);

  const handleClick = (item: PostListItem) => {
    if (item.postId) {
      nav(`/trade/post/${item.postId}`);
    } else {
      alert("상세 이동이 지원되지 않습니다. (목록 응답에 post_id 없음)");
    }
  };

  return (
    <div className="bg-white">
      {/* 상단바: 제목 + 정렬 */}
      <div className="sticky top-0 z-10 bg-white">
        <div className="h-12 px-4 flex items-center justify-between">
          <h1 className="text-base font-semibold">“{q}” 검색 결과 {titleCount}</h1>
          <DropdownFilter
            placement="right"
            options={OPTIONS}
            defaultValue={OPTIONS[selectedIdx]}
            onChangeIndex={setSelectedIdx}
          />
        </div>
      </div>

      <section className="px-4 pb-24">
        {loading && (
          <div className="space-y-3 py-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="h-24 rounded-2xl bg-zinc-50 animate-pulse" />
            ))}
          </div>
        )}

        {err && !loading && <p className="text-sm text-red-500 py-4">{err}</p>}

        {!loading && !err && items.length === 0 && (
          <p className="text-sm text-zinc-400 py-4">“{q}”에 대한 결과가 없습니다.</p>
        )}

        {!loading && !err && (
          <div className="space-y-3">
            {items.map((item, idx) => (
              <TradeGifticonItem
                key={`${item.menuImageUrl}-${item.menuName}-${idx}`}
                item={item}
                subInfoMode="brand"
                onClick={() => handleClick(item)}
              />
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
