import React, { useEffect, useMemo, useRef, useState } from "react";
import Button from "../common/Button";

type Props = {
  open: boolean;
  title: string;
  listPrice: number;
  defaultValue?: number;
  onClose: () => void;
  onSubmit: (p: { offeredPrice: number }) => Promise<void> | void;
  placement?: "center" | "bottom";
};

const fmt = (n: number | string) =>
  new Intl.NumberFormat("ko-KR").format(
    Number(String(n).replace(/[^\d]/g, ""))
  );

const toNum = (s: string) => {
  const d = s.replace(/[^\d]/g, "");
  return d ? Number(d) : null;
};

const TradePriceModal: React.FC<Props> = ({
  open,
  title,
  listPrice,
  defaultValue,
  onClose,
  onSubmit,
  placement = "center",
}) => {
  const [raw, setRaw] = useState("");
  const [val, setVal] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [touched, setTouched] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);

  // 초기화 + 포커스
  useEffect(() => {
    if (!open) return;
    if (defaultValue != null) {
      setRaw(String(defaultValue));
      setVal(defaultValue);
    } else {
      setRaw("");
      setVal(null);
    }
    setTouched(false);
    setLoading(false);
    const t = setTimeout(() => inputRef.current?.focus(), 50);
    return () => clearTimeout(t);
  }, [open, defaultValue]);

  // 바디 스크롤 잠금 
  useEffect(() => {
    if (!open) return;
    const prev = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = prev;
    };
  }, [open]);

  const onChange: React.ChangeEventHandler<HTMLInputElement> = (e) => {
    setRaw(e.target.value);
    setTouched(true);
    setVal(toNum(e.target.value));
  };

  const onKeyDown: React.KeyboardEventHandler<HTMLInputElement> = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      if (canSubmit) submit();
    }
    if (e.key === "Escape") {
      e.preventDefault();
      onClose();
    }
  };

  const error = useMemo(() => {
    if (!touched) return null;
    if (val == null) return "금액을 입력해주세요.";
    if (val > listPrice) return `판매가(₩${fmt(listPrice)})를 초과할 수 없어요.`;
    return null;
  }, [touched, val, listPrice]);

  const canSubmit = val != null && !error && !loading;

  const submit = async () => {
    if (!canSubmit || val == null) return;
    setLoading(true);
    try {
      await onSubmit({ offeredPrice: val });
      onClose();
    } finally {
      setLoading(false);
    }
  };

  if (!open) return null;

  const containerAlign =
    placement === "bottom"
      ? "items-end justify-center"
      : "items-center justify-center";

  const boxShape =
    placement === "bottom"
      ? "rounded-t-2xl mb-4 pb-[env(safe-area-inset-bottom)]"
      : "rounded-2xl";

  return (
    <div
      role="dialog"
      aria-modal
      aria-labelledby="price-modal-title"
      className={`fixed inset-0 z-[1200] flex ${containerAlign} bg-black/40 backdrop-brightness-75 backdrop-saturate-75`}
      onClick={onClose}
    >
      <section
        className={`
          bg-white shadow-lg ${boxShape}
          p-4
          w-[min(90vw,300px)]
          sm:w-[340px] md:w-[380px]
          max-h-[80vh] overflow-y-auto
        `}
        onClick={(e) => e.stopPropagation()}
      >
        {/* 헤더 */}
        <div className="flex items-center justify-between mb-2">
          <h2
            id="price-modal-title"
            className="text-[15px] font-semibold text-zinc-700 truncate"
          >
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

        {/* 입력 */}
        <label className="block">
          <div className="rounded-full border border-zinc-200 h-11 px-4 flex items-center">
            <input
              ref={inputRef}
              inputMode="numeric"
              pattern="\d*"
              type="tel"
              value={raw ? fmt(raw) : ""}
              onChange={onChange}
              onKeyDown={onKeyDown}
              className="w-full outline-none text-[15px] text-right"
              aria-label="제안 가격"
              placeholder="금액 입력"
            />
            <span className="ml-1 text-zinc-500">원</span>
          </div>
        </label>

        {/* 에러 */}
        {error && (
          <div className="mt-2 text-[12px] text-red-500 text-right">
            {error}
          </div>
        )}

        {/* 버튼 */}
        <div className="mt-3 flex gap-2">
          <Button
            variant="tertiary"
            size="m"
            className="flex-1 min-w-0"
            onClick={onClose}
            disabled={loading}
          >
            취소
          </Button>
          <Button
            variant="primary"
            size="m"
            className="flex-1 min-w-0"
            onClick={submit}
            disabled={!canSubmit}
          >
            {loading ? "전송 중..." : "찔러보기"}
          </Button>
        </div>

        {/* 가이드 */}
        <div className="mt-2 text-[11px] text-zinc-400 text-right">
          판매가 상한: ₩{fmt(listPrice)}
        </div>
      </section>
    </div>
  );
};

export default TradePriceModal;
