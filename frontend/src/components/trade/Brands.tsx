import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search } from 'lucide-react';
import { fetchBrands, type BrandWire } from '@/api/trade';

type Props = {
  className?: string;
  /** 상단 고정 on/off (기본 true) */
  sticky?: boolean;
  /** 헤더 높이 + 노치 반영해서 오프셋(px or calc) */
  stickyTop?: string;
};

function Brands({
  className = '',
  sticky = true,
  stickyTop = 'calc(env(safe-area-inset-top) + 56px)',
}: Props) {
  const nav = useNavigate();
  const [brands, setBrands] = useState<BrandWire[]>([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);
  const [q, setQ] = useState('');

  useEffect(() => {
    (async () => {
      try {
        const data = await fetchBrands();
        setBrands(data);
      } catch (e: any) {
        setErr(e?.message ?? '브랜드를 불러오지 못했습니다.');
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const filtered = useMemo(() => {
    if (!q.trim()) return brands;
    const s = q.trim().toLowerCase();
    return brands.filter((b) => b.name.toLowerCase().includes(s));
  }, [brands, q]);

  return (
    <section
      className={[
        sticky ? 'sticky z-40 bg-white' : '',
        'px-4 py-5 w-full max-w-[430px] mx-auto',
        className,
      ].join(' ')}
      style={sticky ? { top: stickyTop } : undefined}
    >
      {/* 검색 */}
      <label className="relative block mb-6">
        <Search
          className="absolute left-3 top-1/2 -translate-y-1/2"
          size={18}
        />
        <input
          type="search"
          placeholder="검색어를 입력해주세요"
          className="w-full h-10 pl-10 pr-3 radius-s border border-zinc-200 text-sm placeholder:text-zinc-400 focus:ring-2 focus:ring-emerald-300"
          value={q}
          onChange={(e) => setQ(e.target.value)}
          readOnly
          onFocus={() => nav('/trade/search')}
          onClick={() => nav('/trade/search')}
        />
      </label>

      {/* 로딩 */}
      {loading && (
        <div className="grid grid-cols-4 gap-y-5 gap-x-4 w-full max-w-[430px] mx-auto">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="flex flex-col items-center">
              <div className="w-14 h-14 rounded-md bg-zinc-100 animate-pulse" />
              <div className="w-10 h-3 mt-2 rounded bg-zinc-100 animate-pulse" />
            </div>
          ))}
        </div>
      )}

      {/* 에러 */}
      {err && !loading && <p className="text-sm text-red-500">{err}</p>}

      {/* 목록 */}
      {!loading && !err && (
        <div className="grid grid-cols-4 gap-y-5 gap-x-4 w-full max-w-[430px] mx-auto">
          {filtered.map((b) => (
            <button
              key={b.id}
              type="button"
              onClick={() =>
                nav(`/trade/brand/${b.id}`, {
                  state: { brandId: b.id, brandName: b.name },
                })
              }
              className="flex flex-col items-center w-full"
              aria-label={`${b.name}로 이동`}
              title={b.name}
            >
              <div className="w-14 h-14 radius-s bg-[var(--green-50)] grid place-items-center overflow-hidden">
                <img
                  src={b.logo_url}
                  alt={b.name}
                  className="w-8 h-8 object-contain"
                />
              </div>
              <p className="mt-1 text-[12px] text-1 text-center truncate w-full">
                {b.name}
              </p>
            </button>
          ))}
          {filtered.length === 0 && (
            <p className="text-sm text-zinc-400 col-span-full text-center">
              검색 결과가 없습니다.
            </p>
          )}
        </div>
      )}
    </section>
  );
}

export default Brands;
