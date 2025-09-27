import React, { useEffect, useMemo, useState } from 'react';
import Button from '@/components/common/Button';
import Accordion from '@/components/trade/Accordion';
import PriceChart from '@/components/trade/PriceChart';
import GifticonDialog from '@/components/trade/GifticonDialog';
import TradePostModal from '@/components/trade/TradePostModal';
import { useLocation, useParams, useNavigate } from 'react-router-dom';
import { type MyGifticonsWire, type GifticonStatus } from '@/api/wallet';
import {
  createPost,
  fetchAIRecommend,
  fetchMenuPriceHistory,
  toChartSeries,
} from '@/api/post';
import { fetchPostDetail, updatePostPrice, deletePost } from '@/api/trade';

type LocationState = {
  gifticon?: MyGifticonsWire;
  from?: GifticonStatus; // 'available' | 'for_sale' | 'used'
};

const TradeRegistPage: React.FC = () => {
  const [aiHelp, setAiHelp] = useState(false);
  const [title, setTitle] = useState('');
  const [price, setPrice] = useState('');
  const [open, setOpen] = useState(false);
  const [imageUrl, setImageUrl] = useState('');
  const [gifticonId, setGifticonId] = useState<number | null>(null);

  const [submitting, setSubmitting] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [chartData, setChartData] = useState<{ date: string; value: number }[]>(
    [],
  );
  const [todayPrice, setTodayPrice] = useState<number | null>(null);
  const [chartLoading, setChartLoading] = useState(false);
  const [aiRecommend, setAiRecommend] = useState<number | null>(null);
  const [aiLoading, setAiLoading] = useState(false);

  const [modalOpen, setModalOpen] = useState(false);
  const [deleteOpen, setDeleteOpen] = useState(false);

  const nav = useNavigate();
  const { state } = useLocation() as { state?: LocationState };
  const { postId } = useParams();

  const mode: 'create' | 'edit' = postId ? 'edit' : 'create';
  const gifticon = state?.gifticon;

  const hasTarget = !!gifticonId;

  // 수정: 서버에서 상세 조회
  useEffect(() => {
    let cancelled = false;
    const boot = async () => {
      try {
        if (mode === 'edit') {
          setLoading(true);

          if (state?.gifticon?.image_url) {
            setImageUrl(state.gifticon.image_url);
            setTitle(state.gifticon.title ?? '');
          }

          const idNum = Number(postId);
          if (Number.isNaN(idNum)) {
            setError('잘못된 게시글 ID입니다.');
            return;
          }
          const detail = await fetchPostDetail(idNum);
          if (cancelled) return;

          setTitle(detail.menu_name ?? '');
          setPrice(detail.post_price != null ? String(detail.post_price) : '');
          setImageUrl(detail.menu_image_url ?? imageUrl);
          setGifticonId(null);
        } else {
          // 등록: 보관함에서 넘어온 state가 있으면 기본값 세팅
          if (gifticon) {
            setTitle(gifticon.title ?? '');
            setPrice('');
            setImageUrl(gifticon.image_url ?? '');
            setGifticonId(gifticon.gifticon_id);
          } else {
            setTitle('');
            setPrice('');
            setImageUrl('');
            setGifticonId(null);
          }
        }
      } catch (e: any) {
        setError(e?.message ?? '로딩 중 오류가 발생했습니다.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    void boot();
    return () => {
      cancelled = true;
    };
  }, [mode, postId, gifticon]);

  // gifticonId 바뀔 때 시세 불러오기
  useEffect(() => {
    if (!gifticonId) return;
    setChartLoading(true);

    fetchMenuPriceHistory(gifticonId)
      .then((res) => {
        setChartData(toChartSeries(res.history));
        setTodayPrice(res.today_average_price);
      })
      .catch((e) => {
        console.error(e);
        setChartData([]);
        setTodayPrice(null);
      })
      .finally(() => setChartLoading(false));
  }, [gifticonId]);

  // 토글에 따른 ai 가격 추천
  useEffect(() => {
    if (!gifticonId) return;

    setAiLoading(true);
    fetchAIRecommend(gifticonId)
      .then((res) => {
        setAiRecommend(res.recommend_price);
        console.log('res');
        console.log(res);
      })
      .catch(() => setAiRecommend(null))
      .finally(() => setAiLoading(false));
  }, [gifticonId]);

  // 토글을 켜면 가격이 나옴
  useEffect(() => {
    if (aiHelp && aiRecommend != null) {
      setPrice(String(aiRecommend));
    }
  }, [aiHelp, aiRecommend]);

  const handleSelect = (g: MyGifticonsWire) => {
    setTitle(g.title);
    setImageUrl(g.image_url);
    setGifticonId(g.gifticon_id);
    setOpen(false);
  };

  // 숫자만 허용(소수점 X)
  const handlePriceChange = (v: string) => {
    const digits = v.replace(/[^\d]/g, '');
    setPrice(digits);
  };

  const canSubmit = useMemo(() => {
    const n = Number(price);
    const priceOk = Number.isInteger(n) && n > 0;

    if (mode === 'edit') {
      return priceOk; // 수정: 가격만 검증
    }
    if (!title.trim()) return false;
    if (!imageUrl.trim()) return false;
    if (!gifticonId) return false;
    if (!Number.isInteger(n) || n <= 0) return false;
    // return true;
    return priceOk;
  }, [mode, title, price, imageUrl, gifticonId]);

  // 모달에서 확인 누르면 실행
  const handleConfirm = async (): Promise<void> => {
    if (!canSubmit) return;

    try {
      setSubmitting(true);

      if (mode === 'edit') {
        await updatePostPrice(Number(postId), Number(price));
        // 보관함에서 수정 들어왔다고 하셨으니 돌아가며 목록/카운트 새로고침 원하면 state로 신호 전달
        nav('/wallet', { replace: true, state: { reload: true } });
      } else {
        await createPost({ gifticon_id: gifticonId!, price: Number(price) });
        nav('/trade', { replace: true });
      }
    } catch (e: any) {
      alert(e?.message ?? '처리 중 오류가 발생했습니다.');
    } finally {
      setSubmitting(false);
    }
  };
  const handleDelete = async () => {
    if (!postId) return;
    try {
      setSubmitting(true);
      await deletePost(Number(postId)); // ← 실제 삭제 호출
      nav('/wallet', { replace: true, state: { reload: true } }); // 돌아가며 목록 갱신 신호
    } catch (e: any) {
      alert(e?.message ?? '삭제 중 오류가 발생했습니다.');
    } finally {
      setSubmitting(false);
      setDeleteOpen(false);
    }
  };

  if (loading) {
    return <div className="p-4">로딩 중…</div>;
  }
  if (error) {
    return (
      <div className="p-4 text-red-500">
        오류: {error}
        <Button variant="tertiary" onClick={() => nav(-1)}>
          돌아가기
        </Button>
      </div>
    );
  }

  return (
    <div className="mx-auto min-h-screen w-full max-w-[390px] bg-white px-2">
      <main className="space-y-6 p-4">
        {/* AI 도움 받기 */}
        <div className="flex items-center justify-between radius-l border border-[var(--primary)] px-4 py-2">
          <span className="text-1">AI 도움 받기</span>
          <button
            type="button"
            role="switch"
            aria-checked={aiHelp}
            onClick={() => setAiHelp((v) => !v)}
            className={`relative h-[30px] w-[50px] rounded-full transition-colors ${
              aiHelp ? 'bg-[var(--primary)]' : 'bg-gray-400'
            }`}
          >
            <span
              className={`absolute top-1/2 h-[26px] w-[26px] -translate-y-1/2 rounded-full border border-[#E8EEF2] bg-white transition-all ${
                aiHelp ? 'left-[22px]' : 'left-[2px]'
              }`}
            />
          </button>
        </div>

        {/* 판매  정보 */}
        <section className="space-y-2 flex flex-col">
          <label className="text-[12px] text-2">판매 물건</label>

          {/* 기프티콘 다이얼로그 */}
          <GifticonDialog
            open={open}
            onOpenChange={setOpen}
            onSelect={handleSelect}
          />

          {imageUrl ? (
            <div className="radius-s border border-[var(--divider-1)] bg-1 flex items-center gap-3 p-3">
              {/* 이미지 */}
              <img
                src={imageUrl}
                alt={title}
                className="w-16 h-16 object-cover radius-s shrink-0"
              />
              {/* 정보 */}
              <div className="flex-1 min-w-0">
                <p className="text-sm text-2 font-semibold truncate">
                  {state?.gifticon?.brand}
                </p>
                <p className="body-2 text-1 truncate">{title}</p>
                <p className="text-xs text-3 mt-1">
                  유효기간{' '}
                  {state?.gifticon?.expires_at
                    ? new Date(state.gifticon.expires_at).toLocaleDateString()
                    : '-'}
                </p>
              </div>
            </div>
          ) : (
            <button
              type="button"
              onClick={() => setOpen(true)}
              className="grid h-[80px] w-[80px] place-content-center radius-s border border-[var(--divider-1)] bg-2"
            >
              <svg width="24" height="24" viewBox="0 0 24 24">
                <path
                  d="M12 5v14M5 12h14"
                  stroke="currentColor"
                  strokeWidth="2"
                  strokeLinecap="round"
                />
              </svg>
            </button>
          )}
        </section>

        {/* 제목 입력 */}
        <section className="space-y-2">
          <label className="block text-[12px] text-black/90">제목</label>
          <div className="radius-l border border-[var(--divider-2)] px-3 py-2">
            {/* input 영역에 대해 selected === 'available' 일 경우 prop로 넘겨받은 title:string or selected === 'for_sale'일 경우 호출해서 받은 menu_name: string을 value값으로 넣어줌 */}
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="제목을 입력해주세요"
              className="w-full bg-transparent text-[16px] leading-6 placeholder:text-[#757B80] focus:outline-none"
            />
          </div>
        </section>

        {/* 가격 입력 */}
        <section className="space-y-2">
          <label className="block text-xs text-2">가격</label>
          <div className="radius-l border border-[var(--divider-2)] px-3 py-2">
            {aiHelp && aiLoading ? (
              <div className="w-full flex items-center text-[16px] text-3 italic">
                AI가 가격을 생각하고 있어요!
                <span className="animate-bounce ml-1">.</span>
                <span className="animate-bounce ml-1 delay-150">.</span>
                <span className="animate-bounce ml-1 delay-300">.</span>
              </div>
            ) : (
              <input
                inputMode="numeric"
                value={price}
                onChange={(e) => handlePriceChange(e.target.value)}
                placeholder="가격을 입력해주세요"
                className="w-full bg-transparent text-[16px] placeholder:text-[var(--text-3)] focus:outline-none"
              />
            )}
          </div>
        </section>

        {/* 시세보기 */}
        {hasTarget && (
          <section className="mt-10">
            <Accordion
              defaultOpen={false}
              className="mt-2"
              renderSummary={(open) => {
                // 오늘 날짜 YYYY.MM.DD
                const today = new Date();
                const todayLabel = `${today.getFullYear()}.${String(today.getMonth() + 1).padStart(2, '0')}.${String(today.getDate()).padStart(2, '0')}`;

                return todayPrice != null ? (
                  open ? (
                    <div className="flex items-baseline gap-2">
                      <div className="text-[14px] text-[var(--text-3)]">
                        {todayLabel}
                      </div>
                      <div className="title-3 text-[var(--primary)]">
                        {todayPrice.toLocaleString()}
                      </div>
                    </div>
                  ) : (
                    <span>
                      {todayLabel} ·{' '}
                      <span className="title-3 text-[var(--primary)]">
                        {todayPrice.toLocaleString()}
                      </span>
                    </span>
                  )
                ) : null;
              }}
            >
              <>
                <div className="my-3 h-px w-full bg-[var(--divider-1)]" />
                {chartLoading ? (
                  <div className="text-3">시세 불러오는 중…</div>
                ) : chartData.length > 0 ? (
                  <PriceChart data={chartData} />
                ) : null}
              </>
            </Accordion>
          </section>
        )}
      </main>

      {/* 하단 버튼 */}
      <div className="flex gap-6 justify-center mt-6">
        {mode === 'edit' ? (
          <Button
            variant="tertiary"
            size="l"
            className="w-[160px]"
            onClick={() => setDeleteOpen(true)} // ← 모달 열기
            disabled={submitting}
          >
            삭제하기
          </Button>
        ) : (
          <Button
            variant="tertiary"
            size="l"
            className="w-[160px]"
            onClick={() => nav(-1)}
            disabled={submitting}
          >
            취소하기
          </Button>
        )}
        <Button
          variant="primary"
          size="l"
          className="flex-1"
          disabled={!canSubmit || submitting}
          onClick={() => setModalOpen(true)}
        >
          {submitting
            ? '처리 중...'
            : mode === 'edit'
              ? '수정하기'
              : '등록하기'}
        </Button>
      </div>

      {/* 등록 확인 모달 */}
      <TradePostModal
        open={modalOpen}
        title={mode === 'edit' ? '수정 확인' : '등록 확인'}
        onClose={() => setModalOpen(false)}
        onConfirm={handleConfirm}
      />
      {/* 삭제 확인 모달 (edit 전용) */}
      <TradePostModal
        open={deleteOpen}
        title="삭제 확인"
        message="이 거래글을 정말 삭제하시겠어요? 되돌릴 수 없습니다."
        confirmLabel="삭제"
        cancelLabel="취소"
        onClose={() => setDeleteOpen(false)}
        onConfirm={handleDelete}
      />
    </div>
  );
};

export default TradeRegistPage;
