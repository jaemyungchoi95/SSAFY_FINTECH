import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Button from '@/components/common/Button';
import TradePriceModal from '@/components/trade/TradePriceModal';
import TradeDecisionModal from '@/components/trade/TradeDecisionModal';
import {
  fetchPostDetail,
  createFork,
  createOrder,
  type PostDetailWire,
} from '@/api/trade';

const TradeDetailPage: React.FC = () => {
  const params = useParams();
  const nav = useNavigate();

  const postId = Number(params.gifticonNo ?? params.postId ?? params.post_id);

  const [detail, setDetail] = useState<PostDetailWire | null>(null);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  const [openPriceModal, setOpenPriceModal] = useState(false);
  const [openDecisionModal, setOpenDecisionModal] = useState(false);
  const [successMsg, setSuccessMsg] = useState('');
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        setLoading(true);
        const d = await fetchPostDetail(postId);
        setDetail(d);
      } catch (e: any) {
        setErr(e?.message ?? '상세 조회 실패');
      } finally {
        setLoading(false);
      }
    })();
  }, [postId]);

  useEffect(() => {
    if (!successMsg) return;
    setVisible(true);
    const t = setTimeout(() => setVisible(false), 3000);
    return () => clearTimeout(t);
  }, [successMsg]);

  const { saveRate, expireDateStr, dday } = useMemo(() => {
    if (!detail) return { saveRate: 0, expireDateStr: '', dday: 0 };
    const rate =
      detail.menu_price > 0
        ? Math.round((1 - detail.post_price / detail.menu_price) * 100)
        : 0;
    const exp = new Date(detail.expires_at);
    const daysLeft = Math.max(0, Math.ceil((+exp - Date.now()) / 86400000));
    return {
      saveRate: rate,
      expireDateStr: exp.toISOString().slice(0, 10),
      dday: daysLeft,
    };
  }, [detail]);

  if (loading) return <div className="p-5">로딩...</div>;
  if (err || !detail) {
    return (
      <div className="p-5">
        <p className="text-error">{err ?? '데이터가 없습니다.'}</p>
        <Button className="mt-4" onClick={() => nav(-1)}>
          뒤로가기
        </Button>
      </div>
    );
  }

  return (
    <>
      <div className="px-5 pt-6">
        {/* 이미지 */}
        <div className="relative w-full aspect-[4/3] radius-l bg-1">
          <img
            src={detail.menu_image_url}
            alt={detail.menu_name}
            className="absolute inset-0 w-full h-full object-contain"
          />
        </div>

        {/* 판매자 배지 */}
        <div className="mt-4 px-2">
          <div className="radius-s bg-[var(--cta-secondary)] px-4 py-2">
            <div className="label-s text-3 mb-1">판매자</div>
            <div className="text-1 font-semibold">{detail.seller_name}</div>
          </div>
        </div>

        <div className="px-4">
          {/* 제목/설명 */}
          <h1 className="mt-6 title-2 text-1">{detail.menu_name}</h1>
          <p className="mt-1 body-2 text-3">{detail.menu_description}</p>

          {/* 가격 정보 */}
          <div className="mt-6 space-y-2">
            <div className="flex items-center justify-between">
              <span className="text-1">정가</span>
              <span className="text-1">
                {detail.menu_price.toLocaleString()}원
              </span>
            </div>

            <div className="flex items-baseline justify-between">
              <span className="text-1">총 결제금액</span>
              <div className="text-right">
                <span className="text-[var(--primary)] font-semibold mr-3">
                  {saveRate}% SAVE
                </span>
                <span className="text-2xl font-bold text-1">
                  {detail.post_price.toLocaleString()}원
                </span>
              </div>
            </div>

            <div className="body-2 text-4 flex items-center justify-between">
              <span className="text-3">* 유효기간: {expireDateStr}</span>
              <span className="text-[var(--primary)]">{dday}일 남음</span>
            </div>
          </div>
        </div>

        {/* 액션 버튼 */}
        <div
          className="fixed bottom-[90px] left-0 right-0 
                     px-5 pb-3 bg-1  
                     max-w-[390px] mx-auto z-40"
        >
          <div className="grid grid-cols-2 gap-3">
            <Button
              size="l"
              variant="tertiary"
              onClick={() => setOpenPriceModal(true)}
            >
              가격 찔러보기
            </Button>
            <Button size="l" onClick={() => setOpenDecisionModal(true)}>
              즉시구매
            </Button>
          </div>
        </div>
      </div>

      {/* 가격 찔러보기 모달 */}
      <TradePriceModal
        open={openPriceModal}
        title={detail.menu_name}
        listPrice={detail.menu_price}
        onClose={() => setOpenPriceModal(false)}
        onSubmit={async ({ offeredPrice }) => {
          if (offeredPrice == null) return;
          try {
            await createFork(detail.post_id, offeredPrice);
            setOpenPriceModal(false);
            setSuccessMsg('가격 찔러보기가 완료되었습니다.');
          } catch (e: any) {
            if (e.response?.status === 400) {
              setOpenPriceModal(false);
              setSuccessMsg('이미 찔러보기한 기프티콘입니다.');
            } else {
              setOpenPriceModal(false);
              setSuccessMsg('가격 찔러보기에 실패했습니다.');
            }
          }
        }}
      />

      {/* 구매 확정 모달 */}
      <TradeDecisionModal
        open={openDecisionModal}
        title={detail.menu_name}
        message="구매하시겠습니까?"
        onClose={() => setOpenDecisionModal(false)}
        onConfirm={async () => {
          await createOrder(detail.post_id);
          setSuccessMsg('구매가 완료되었습니다.');
        }}
      />

      {/* 토스트 */}
      {successMsg && (
        <div
          className={`
            fixed left-1/2 -translate-x-1/2
            px-4 py-2 radius-s bg-[var(--cta-secondary)] text-[var(--cta-secondary-text)]
            font-medium shadow-md
            transition-opacity duration-700
            ${visible ? 'opacity-100' : 'opacity-0'}
            z-[1200] pointer-events-none
            whitespace-nowrap overflow-hidden text-ellipsis
            max-w-[calc(100vw-32px)]
          `}
          style={{
            bottom: `calc(env(safe-area-inset-bottom, 0px) + 106px)`,
          }}
        >
          {successMsg}
        </div>
      )}
    </>
  );
};

export default TradeDetailPage;
