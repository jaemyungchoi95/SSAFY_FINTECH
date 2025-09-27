import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Button from '../common/Button';

export type TradePostModalProps = {
  open: boolean;
  title: string;
  message?: string;
  confirmLabel?: string;
  cancelLabel?: string;
  onConfirm: () => Promise<void> | void;
  onClose: () => void;
};

const TradePostModal: React.FC<TradePostModalProps> = ({
  open,
  title,
  message = '글을 등록하시겠습니까?',
  confirmLabel = '확인',
  cancelLabel = '취소',
  onConfirm,
  onClose,
}) => {
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();

  if (!open) return null;

  const handleConfirm = async () => {
    if (loading) return;
    setLoading(true);
    try {
      await onConfirm();
      nav('/trade', { replace: true });
      onClose();
    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      role="dialog"
      aria-modal
      className="fixed inset-0 z-[1000] flex items-center justify-center"
      onClick={onClose}
    >
      {/* 백드롭 */}
      <div className="absolute inset-0 bg-black/50" />

      {/* 패널 */}
      <section
        className="relative z-[1001] bg-white shadow-lg rounded-2xl p-4 w-[min(90vw,300px)] sm:w-[340px] md:w-[380px]"
        onClick={(e) => e.stopPropagation()}
      >
        {/* 헤더 */}
        <div className="flex items-center justify-between mb-2">
          <h2 className="text-[15px] font-semibold text-zinc-700 truncate">
            {title}
          </h2>
          <button
            aria-label="닫기"
            onClick={onClose}
            className="w-6 h-6 -mr-1 text-zinc-400 hover:text-zinc-600"
          >
            ✕
          </button>
        </div>

        {/* 본문 */}
        <p className="text-center text-sm text-zinc-600 py-2">{message}</p>

        {/* 버튼 */}
        <div className="mt-3 flex gap-2">
          <Button
            variant="tertiary"
            size="m"
            className="flex-1 min-w-0"
            onClick={onClose}
            disabled={loading}
          >
            {cancelLabel}
          </Button>
          <Button
            variant="primary"
            size="m"
            className="flex-1 min-w-0"
            onClick={handleConfirm}
            disabled={loading}
          >
            {loading ? '처리 중...' : confirmLabel}
          </Button>
        </div>
      </section>
    </div>
  );
};

export default TradePostModal;
