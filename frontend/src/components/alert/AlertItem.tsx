// AlertItem.tsx
import React, { useState } from 'react';
import Button from '../common/Button';
import type { Alert } from '@/api/alert'

const fmt = (n: number) => new Intl.NumberFormat('ko-KR').format(n);

const AlertItem: React.FC<{ alert: Alert; imageSrc?: string }> = ({ alert, imageSrc }) => {
  const [busy, setBusy] = useState<'accept' | 'reject' | null>(null);
  const [imgSrc, setImgSrc] = useState<string | undefined>(
    (alert as any).imageUrl ?? undefined    // ★ Alert 공통 필드 사용
  );
  const dim = alert.isRead ? 'opacity-60' : '';

  let onAccept: (() => Promise<void>) | undefined;
  let onReject: (() => Promise<void>) | undefined;

  if (alert.kind === 'deal') {
    onAccept = alert.onAccept;
    onReject = alert.onReject;
  }

  const run = 
    (which: 'accept' | 'reject', fn?: () => Promise<void>) => 
    async (e: React.MouseEvent) => {
      e.stopPropagation(); // 리스트 아이템과 읽음처리 분리
      if (!fn || busy) return;
      setBusy(which);
      try {
        await fn();
      } catch (e: any) {
        window.alert(e?.message ?? '요청 처리에 실패했습니다.');
      } finally {
        setBusy(null);
      }
  };

  return (
    <section className={`flex flex-col w-full p-l gap-2 ${dim}`}>
      <div className="flex gap-2">
        <div className="h-[70px] w-[70px] rounded-full flex items-center justify-center">
          <img
            src={imgSrc}
            alt="상품이미지"
            className="h-[54px] w-[54px] object-contain"
          />
        </div>

        <div className="flex flex-col px-2 py-1.5 gap-1 justify-center">
          <p className="title-3">{alert.productName ?? '아이스 아메리카노'}</p>
          {alert.kind === 'expiry' && (
            <p className="body-2 text-3">
              상품 유효기간이{' '}
              <span className={'text-[var(--cta)] font-bold'}>
                {alert.daysLeft}일
              </span>{' '}
              남았어요 🤔
            </p>
          )}

          {alert.kind === 'status' && (
            <p className="body-2 text-3">
              {alert.role === 'SELLER'
                ? (alert.status === 'completed'
                    ? <>성공적으로 <span className="text-[var(--cta)] font-bold">판매 완료</span> 되었어요 😊</>
                    : <>가격 제안을 <span className="text-[var(--cta)] font-bold">거절</span> 처리했어요</>)
                : alert.role === 'BUYER'
                ? (alert.status === 'completed'
                    ? <>성공적으로 <span className="text-[var(--cta)] font-bold">구매 완료</span> 되었어요 😊</>
                    : <>가격 제안이 <span className="text-[var(--cta)] font-bold">거절</span> 되었어요 😭</>)
                : // ORDER_COMPLETED etc.
                  <>거래가 <span className="text-[var(--cta)] font-bold">완료</span> 되었어요 😊</>}
            </p>
          )}

          {/* {alert.kind === 'status' && (
            <p className="body-2 text-3">
              {alert.status === 'completed' ? (
                <>
                  성공적으로{' '}
                  <span className="text-[var(--cta)] font-bold">구매 완료</span>{' '}
                  되었어요 😊
                </>
              ) : (
                <>
                  가격 제안이{' '}
                  <span className="text-[var(--cta)] font-bold">거절</span>{' '}
                  되었어요 😭
                </>
              )}
            </p>
          )} */}
        </div>
      </div>

      {alert.kind === 'deal' && (
        <p className="body-2 text-3">
            <span className="text-1 font-bold">{fmt(alert.registPrice)}원</span>에 등록한 상품에{' '}
            <span className="text-[var(--cta)] font-bold">{fmt(alert.dealPrice)}원</span> 제안 도착
        </p>
      )}
      {alert.kind === 'deal' && (
        <div className="flex justify-between gap-2">
          <Button
            variant="tertiary"
            size="m"
            className="w-[160px]"
            onClick={run('reject', onReject)}
            disabled={!onReject || busy !== null}
          >
            {busy === 'reject' ? '거절중…' : '거절하기'}
          </Button>

          <Button
            variant="primary"
            size="m"
            className="w-[160px]"
            onClick={run('accept', onAccept)}
            disabled={!onAccept || busy !== null}
          >
            {busy === 'accept' ? '수락중…' : '수락하기'}
          </Button>

        </div>
      )}
    </section>
  );
};

export default AlertItem;
