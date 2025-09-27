import React, {
  useEffect,
  useRef,
  useState,
  useCallback,
  useLayoutEffect,
} from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchPosts, type PostListItem, type SortMode } from '@/api/trade';
import Brands from '@/components/trade/Brands';
import TradeGifticonItem from '@/components/trade/TradeGifticonItem';
import { Plus } from 'lucide-react';

const PAGE_LIMIT = 10;
const HEADER_H = 56; // 고정 헤더 높이(px)

export default function TradeMainPage() {
  const [cursor, setCursor] = useState<string | null>(null);
  const [posts, setPosts] = useState<PostListItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  // 무한 스크롤
  const [isLoadingMore, setIsLoadingMore] = useState(false);
  const [hasMore, setHasMore] = useState(true);

  const nav = useNavigate();

  const brandsRef = useRef<HTMLDivElement | null>(null);
  const feedRef = useRef<HTMLDivElement | null>(null);
  const sentinelRef = useRef<HTMLDivElement | null>(null);

  const [brandsHeight, setBrandsHeight] = useState(0);

  useEffect(() => {
    let alive = true;
    (async () => {
      try {
        setLoading(true);
        setErr(null);
        const res = await fetchPosts({
          sortMode: 'LATEST' as SortMode,
          limit: PAGE_LIMIT,
        });
        if (!alive) return;
        setPosts(res.items);
        setCursor(res.cursor ?? null);
        setHasMore(Boolean(res.cursor));
      } catch (e: any) {
        if (alive) setErr(e?.message ?? '목록을 불러오지 못했습니다.');
      } finally {
        if (alive) setLoading(false);
      }
    })();
    return () => {
      alive = false;
    };
  }, []);

  const loadMore = useCallback(async () => {
    if (isLoadingMore || !hasMore) return;
    setIsLoadingMore(true);
    try {
      const res = await fetchPosts({
        sortMode: 'LATEST',
        limit: PAGE_LIMIT,
        cursor,
      });
      setPosts((prev) => prev.concat(res.items));
      setCursor(res.cursor ?? null);
      setHasMore(Boolean(res.cursor));
    } catch (e) {
      console.warn('loadMore error:', e);
    } finally {
      setIsLoadingMore(false);
    }
  }, [cursor, hasMore, isLoadingMore]);

  useEffect(() => {
    const rootEl = feedRef.current;
    const sentEl = sentinelRef.current;
    if (!rootEl || !sentEl) return;

    const io = new IntersectionObserver(
      (entries) => entries[0].isIntersecting && loadMore(),
      { root: rootEl, rootMargin: '300px', threshold: 0 },
    );
    io.observe(sentEl);
    return () => io.disconnect();
  }, [loadMore]);

  useLayoutEffect(() => {
    const measure = () => {
      setBrandsHeight(brandsRef.current?.offsetHeight ?? 0);
    };
    measure();
    window.addEventListener('resize', measure);
    return () => window.removeEventListener('resize', measure);
  }, []);

  const handleClick = (item: PostListItem) => {
    if (item.postId) nav(`/trade/post/${item.postId}`);
    else alert('해당 항목은 상세 이동을 지원하지 않습니다.');
  };

  /** ---------- 렌더링 블록 ---------- */
  const renderContent = () => {
    if (loading) {
      return (
        <div className="space-y-3 py-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <div
              key={i}
              className="h-24 radius-m border divider-1 bg-2 animate-pulse"
            />
          ))}
        </div>
      );
    }
    if (err) return <p className="text-sm text-red-500 py-4">{err}</p>;
    if (posts.length === 0)
      return <p className="text-sm text-3 py-4">표시할 상품이 없습니다.</p>;

    return (
      <>
        <div className="space-y-3 mt-4">
          {posts.map((item, idx) => (
            <TradeGifticonItem
              key={
                item.postId ?? `${item.menuImageUrl}-${item.menuName}-${idx}`
              }
              item={item}
              subInfoMode="brand"
              onClick={() => handleClick(item)}
              className={!item.postId ? 'opacity-90' : ''}
            />
          ))}
        </div>
        {(hasMore || isLoadingMore) && (
          <div ref={sentinelRef} className="py-6 text-center text-xs text-3">
            {isLoadingMore ? '불러오는 중...' : '아래로 당기면 더 보기'}
          </div>
        )}
      </>
    );
  };

  return (
    <div className="bg-1 h-screen overflow-hidden relative">
      {/* 브랜드 바 (헤더 높이 고려해서 fixed) */}
      <section
        aria-label="브랜드 선택 바"
        ref={brandsRef}
        className="fixed left-0 right-0 z-10 bg-1"
        style={{ top: HEADER_H }}
      >
        <Brands />
      </section>

      {/* 피드 (브랜드바 + 헤더 높이만큼 아래 시작) */}
      <section
        ref={feedRef}
        className="absolute left-0 right-0 overflow-auto no-scrollbar px-6"
        style={{
          top: '4px',
          bottom: 'var(--footer-h, 0px)',
          paddingTop: brandsHeight, // 브랜드 바 높이만큼 여백 확보
          WebkitOverflowScrolling: 'touch',
        }}
      >
        {renderContent()}
      </section>

      {/* 플로팅 버튼 */}
      <button
        type="button"
        onClick={() => nav('/trade/regist')}
        className="fixed bottom-[100px] right-6 z-50
             flex items-center justify-center
             w-14 h-14
             bg-[var(--primary)]
             radius-m"
      >
        <Plus size={24} className="text-white" />
      </button>
    </div>
  );
}
