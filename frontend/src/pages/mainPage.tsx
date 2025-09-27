// MainPage.tsx
import React, { useEffect, useState } from 'react';
import GiftCarousel from '@/components/main/GiftCarousel';
import {
  fetchMyGifticonCounts,
  fetchMyGifticons,
  markGifticonUsed,
} from '@/api/wallet';
import type { MyGifticonsWire } from '@/api/wallet';
import { useNavigate } from 'react-router-dom';
import { parseKRWFromTitle } from '@/utils/money';
import {
  getBalance,
  upsertBalance,
  removeBalance,
  deduct,
} from '@/utils/balanceStore';
import QuickGiftModal from '@/components/main/QuickGiftModal';
import { useOverlayStore } from '@/stores/useOverlayStore';
import { isLoggedIn, isUnauthorized } from '@/lib/auth';
import PleaseLogin from '@/components/auth/PleaseLogin';
import WalletRegistModal from '@/components/wallet/WalletRegistModal';
import { Plus } from 'lucide-react';

type CarouselItem = {
  id: number; // ← 캐러셀이 쓰는 표준 키
  name: string;
  price?: number; // face value(금액권일 때만)
  remain?: number; // 저장된 잔액(있으면 표시)
  imageUrl?: string;
  barcode?: string;
};

const MainPage = () => {
  const loggedIn = isLoggedIn();
  const [countAvailable, setCountAvailable] = useState(0);
  const [cards, setCards] = useState<CarouselItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);
  const nav = useNavigate();

  const [modalOpen, setModalOpen] = useState(false);
  const [target, setTarget] = useState<CarouselItem | null>(null); // 모달 창이 뜰 선택된 아이템

  const walletRegistOpen = useOverlayStore((s) => s.walletRegistOpen);
  const setWalletRegistOpen = useOverlayStore((s) => s.setWalletRegistOpen);

  const openUse = (card: CarouselItem) => {
    setTarget(card);
    setModalOpen(true);
  };

  const handleUpdated = async (nextRemain: number) => {
    if (nextRemain > 0) {
      // 부분 사용 → 잔액만 갱신
      setCards((prev) =>
        prev.map((c) =>
          c.id === target!.id ? { ...c, remain: nextRemain } : c,
        ),
      );
    } else {
      // 전액/일반 사용 → 서버와 동기화
      await load(); // 또는 리스트에서 제거 + 카운트-1
    }
  };

  // API → 캐러셀 아이템으로 정규화
  const toCarouselItem = (g: MyGifticonsWire): CarouselItem => {
    const id = g.gifticon_id;
    const imageUrl = g.image_url;

    const face = parseKRWFromTitle(g.title); // 성공 시 금액권
    const saved = getBalance(id);
    if (!saved && face) upsertBalance(id, face); // 초기화(잔액=face)

    const remain = saved?.remain ?? face ?? undefined; // 표시용 잔액
    const price = face ?? undefined; // 표시/초기화용 face

    return {
      id,
      name: g.title,
      price,
      remain,
      imageUrl,
      barcode: `GH-${String(id).padStart(8, '0')}`,
    };
  };

  const load = async () => {
    if (!loggedIn) {
      // ★ 게스트면 API 호출 금지
      setLoading(false);
      setErr(null);
      setCards([]); // 게스트용 빈 화면/가이드
      setCountAvailable(0);
      return;
    }

    setLoading(true);
    setErr(null);
    try {
      const [counts, list] = await Promise.all([
        fetchMyGifticonCounts(),
        fetchMyGifticons({ status: 'available', limit: 10 }),
      ]);
      console.log(list);
      setCountAvailable(counts.available);
      setCards(list.items.map(toCarouselItem));
    } catch (e: any) {
      setErr(e?.message ?? '로딩 실패');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) return <div className="p-4">로딩 중…</div>;
  if (!loggedIn) {
    return (
      <PleaseLogin
        title="로그인하고 내 기프티콘을 확인하세요"
        message="둘러보기는 가능하지만, 기프티콘 조회/사용은 로그인 후 이용할 수 있어요."
        cta="로그인하기"
      />
    );
  }
  if (err) return <div className="p-4 text-red-500">{err}</div>;

  return (
    <>
      <section className="label-l p-m ">
        <p>
          내 기프티콘{'  '}
          <span className="text-[#25a36a] fw-700"> {countAvailable}장</span>
        </p>
      </section>

      <div className="mx-auto w-full max-w-[420px]">
        <GiftCarousel
          items={cards}
          onUse={openUse}
          onEndReach={() => nav('/wallet')}
        />

        {target && (
          <QuickGiftModal
            open={modalOpen}
            onOpenChange={setModalOpen}
            gift={{
              id: target.id,
              title: target.name,
              imageUrl: target.imageUrl,
              face: target.price,
              remain: target.remain,
            }}
            onUpdated={handleUpdated}
          />
        )}
      </div>
      <WalletRegistModal
        open={walletRegistOpen}
        onOpenChange={setWalletRegistOpen}
        onSuccess={async () => {
          setWalletRegistOpen(false);
          await load();
        }}
      />

      {/* 플로팅 버튼 */}
      <button
        type="button"
        onClick={() => setWalletRegistOpen(true)}
        className="fixed bottom-[100px] right-6 z-50
             flex items-center justify-center
             w-14 h-14
             bg-[var(--primary)]
             radius-m"
      >
        <Plus size={24} className="text-white" />
      </button>
    </>
  );
};

export default MainPage;
