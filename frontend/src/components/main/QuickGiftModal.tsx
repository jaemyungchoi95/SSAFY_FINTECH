import React, { useEffect, useMemo, useState } from 'react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import Button from '../common/Button';
import { markGifticonUsed } from '@/api/wallet';

import {
  getBalance,
  upsertBalance,
  deduct,
  removeBalance,
} from '@/utils/balanceStore';
import {
  getOriginalObjectURLByGifticonId,
  deleteOriginalByGifticonId,
} from '@/lib/db';

type QuickGiftModalProps = {
  open: boolean;
  onOpenChange: (v: boolean) => void;
  gift: {
    id: number;
    title: string;
    imageUrl?: string;
    originalImageUrl?: string;
    face?: number; // 금액권 face value
    remain?: number; // 저장된 잔액
  };
  onUpdated?: (nextRemain: number) => void;
};

const KRW = (n: number) => n.toLocaleString();
const parseIntAmount = (s: string) =>
  Number(String(s).replace(/[^\d]/g, '')) || 0;

const QuickGiftModal: React.FC<QuickGiftModalProps> = ({
  open,
  onOpenChange,
  gift,
  onUpdated,
}: QuickGiftModalProps) => {
  const isAmount = typeof gift.face === 'number' && gift.face > 0;

  const currentRemain = useMemo(() => {
    if (!isAmount) return undefined;
    const store = getBalance(gift.id);
    return store?.remain ?? gift.remain ?? gift.face!;
  }, [gift]);

  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [amountText, setAmountText] = useState('');
  const amountNum = parseIntAmount(amountText);

  const [localOriginalUrl, setLocalOriginalUrl] = useState<string | null>(null);

  useEffect(() => {
    let alive = true;
    (async () => {
      if (!open) return;
      // prop으로 originalImageUrl가 들어오면 그걸 쓰고, 아니면 IndexedDB 조회
      if (!gift.originalImageUrl) {
        const url = await getOriginalObjectURLByGifticonId(gift.id);
        console.log('[IDB] original url for', gift.id, '=>', url);

        if (!alive) return;
        setLocalOriginalUrl(url);
      } else {
        setLocalOriginalUrl(null);
      }
    })();
    return () => {
      alive = false;
      if (localOriginalUrl) {
        URL.revokeObjectURL(localOriginalUrl);
        setLocalOriginalUrl(null);
      }
    };
  }, [open, gift.id, gift.originalImageUrl]);

  // 표시용 이미지 URL(원본이 있으면 우선)
  const imgUrl =
    gift.originalImageUrl || localOriginalUrl || gift.imageUrl || '';

  // 전체 사용
  const submitFullUse = async () => {
    setBusy(true);
    setError(null);
    try {
      if (isAmount) removeBalance(gift.id);
      // 서버 사용완료
      await markGifticonUsed(gift.id);
      await deleteOriginalByGifticonId(gift.id); // ★ 원본 삭제(선택)
      onUpdated?.(0);
      onOpenChange(false);
    } catch (e: any) {
      setError(e?.message ?? '사용 처리 중 오류가 발생했습니다.');
    } finally {
      setBusy(false);
    }
  };

  // 부분 사용
  const submitPartialUse = async () => {
    if (!isAmount) return;
    if (!amountNum || amountNum <= 0) {
      setError('올바른 사용 금액을 입력해 주세요.');
      return;
    }
    if (amountNum > (currentRemain ?? 0)) {
      setError('입력 금액이 잔액을 초과합니다.');
      return;
    }
    if (amountNum === currentRemain) {
      const ok = window.confirm('전액 사용으로 처리됩니다. 계속하시겠어요?');
      if (!ok) return;
    }

    setBusy(true);
    setError(null);
    try {
      upsertBalance(gift.id, gift.face!, currentRemain);
      const next = deduct(gift.id, amountNum);
      if (!next) throw new Error('잔액 저장에 실패했습니다.');

      if (next.remain <= 0) {
        await markGifticonUsed(gift.id);
        removeBalance(gift.id);
        onUpdated?.(0);
      } else {
        onUpdated?.(next.remain);
      }
      onOpenChange(false);
    } catch (e: any) {
      setError(e?.message ?? '금액 차감 중 오류가 발생했습니다.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="radius-l bg-[var(--bg-1)] text-1 border border-[var(--divider-1)] w-[360px] flex flex-col">
        <DialogHeader>
          <DialogTitle className="flex justify-center label-l text-1 my-m">
            {gift.title}
          </DialogTitle>
        </DialogHeader>

        {/* 이미지 */}
        <div className="flex justify-center items-center flex-1 px-l">
          {imgUrl ? (
            <img
              src={imgUrl}
              alt={gift.title}
              className="max-w-[280px] max-h-[340px] object-contain"
              draggable={false}
            />
          ) : (
            <div className="h-[240px] w-[280px] grid place-items-center text-3">
              이미지가 없습니다
            </div>
          )}
        </div>

        {/* 입력 & 버튼 */}
        <div className="px-l py-l flex flex-col gap-m">
          {isAmount && (
            <>
              <div className="body-1 text-2 text-center">
                잔액: <span className="fw-600"> {KRW(currentRemain!)}원</span>
              </div>

              <div className="flex justify-between gap-4 py-4">
                <input
                  type="tel"
                  inputMode="numeric"
                  className="radius-m border border-[var(--divider-2)] p-1 body-2 pl-4 w-[70%]"
                  placeholder="사용 금액"
                  value={amountText}
                  onChange={(e) => {
                    const onlyNum = e.target.value.replace(/[^\d]/g, '');
                    const formatted = onlyNum.replace(
                      /\B(?=(\d{3})+(?!\d))/g,
                      ',',
                    );
                    setAmountText(formatted);
                    setError(null);
                  }}
                />
                <Button
                  variant="primary"
                  size="m"
                  className="w=[30%]"
                  onClick={() => setAmountText('')}
                >
                  초기화
                </Button>
              </div>

              <div className="grid grid-cols-4 gap-2">
                {[1000, 3000, 5000, 10000].map((v) => (
                  <button
                    key={v}
                    type="button"
                    className="label-s text-2 radius-m border border-[var(--divider-2)] p-1"
                    onClick={() => {
                      const next = parseIntAmount(amountText) + v;
                      setAmountText(KRW(next));
                      setError(null);
                    }}
                  >
                    +{KRW(v)}
                  </button>
                ))}
              </div>
            </>
          )}

          {error && <p className="body-2 text-red-500">{error}</p>}

          <div className="flex gap-4 items-center mt-8 justify-center">
            {isAmount ? (
              <>
                <Button
                  variant="tertiary"
                  size="l"
                  className="w-[280px]"
                  onClick={submitPartialUse}
                  disabled={busy || amountNum <= 0}
                >
                  {busy ? '처리 중…' : '차감하기'}
                </Button>
                <Button
                  size="l"
                  className="w-[280px]"
                  onClick={submitFullUse}
                  disabled={busy}
                >
                  {busy ? '처리 중…' : '전액 사용'}
                </Button>
              </>
            ) : (
              <Button
                size="l"
                className="w-[280px]"
                onClick={submitFullUse}
                disabled={busy}
              >
                {busy ? '처리 중…' : '사용완료'}
              </Button>
            )}
          </div>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default QuickGiftModal;
