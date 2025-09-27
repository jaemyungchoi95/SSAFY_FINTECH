import React, { useEffect, useId, useMemo, useRef, useState } from 'react';
import Button from './Button';

type Props = {
  options?: readonly string[];
  defaultValue?: string;
  onChange?: (v: string) => void;
  onChangeIndex?: (i: number) => void; // 부모에 넘겨주는 콜백
  placement?: 'left' | 'right';
  className?: string;
  placeholder?: string;
};

// 필터 옵션 선택안할 시 기본으로 적용될 옵션
const DEFAULT_OPTIONS = ['최신순', '추천순', '가격순', '임박순'] as const;

const DropdownFilter: React.FC<Props> = ({
  options = DEFAULT_OPTIONS,
  defaultValue,
  onChange,
  onChangeIndex,
  placement = 'left',
  className,
  placeholder = '필터',
}) => {
  const [open, setOpen] = useState(false);
  const [value, setValue] = useState<string | null>(defaultValue ?? null);
  useEffect(() => setValue(defaultValue ?? null), [defaultValue]);

  const wrapRef = useRef<HTMLDivElement>(null);

  // 바깥 터치/클릭 닫기
  useEffect(() => {
    const onPointerDown = (e: PointerEvent) => {
      if (!wrapRef.current) return;
      if (!wrapRef.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener('pointerdown', onPointerDown, { passive: true });
    return () => document.removeEventListener('pointerdown', onPointerDown);
  }, []);

  // ESC 닫기
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && setOpen(false);
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, []);

  // 스크롤/리사이즈/회전 시 닫기
  useEffect(() => {
    if (!open) return;
    const close = () => setOpen(false);
    window.addEventListener('scroll', close, true);
    window.addEventListener('resize', close);
    window.addEventListener('orientationchange', close);
    return () => {
      window.removeEventListener('scroll', close, true);
      window.removeEventListener('resize', close);
      window.removeEventListener('orientationchange', close);
    };
  }, [open]);

  const id = useId();
  const alignClass = useMemo(
    () => (placement === 'right' ? 'right-0' : 'left-0'),
    [placement],
  );

  const toggle = () => setOpen((v) => !v);

  const select = (v: string, i: number) => {
    setValue(v);
    onChange?.(v);
    onChangeIndex?.(i);
    setOpen(false);
  };

  return (
    <div
      ref={wrapRef}
      className={['relative inline-block', className].filter(Boolean).join(' ')}
    >
      {/* 트리거 버튼 */}
      <Button
        type="button"
        variant="tertiary"
        size="m"
        className={[
          'gap-1 [touch-action:manipulation]',
          // 닫힌 상태 hover 무효화하고 싶으면 아래 한 줄 유지
          !open && 'hover:!bg-[var(--cta-tertiary)]',
        ]
          .filter(Boolean)
          .join(' ')}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-controls={`${id}-listbox`}
        onClick={toggle}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            toggle();
          }
        }}
      >
        {value ?? placeholder}
        <svg
          width="16"
          height="16"
          viewBox="0 0 24 24"
          className={
            open ? 'transition-transform rotate-180' : 'transition-transform'
          }
          aria-hidden
        >
          <path
            d="M7 10l5 5 5-5"
            stroke="currentColor"
            strokeWidth="2"
            fill="none"
          />
        </svg>
      </Button>

      {open && (
        <div
          id={`${id}-listbox`}
          role="listbox"
          className={[
            'absolute top-[calc(100%+8px)] z-50',
            alignClass,
            'bg-1 radius-l shadow border divider-1 p-xs',
            'min-w-[90px] max-h-[20vh] overflow-y-auto overscroll-contain',
            '[-webkit-overflow-scrolling:touch]',
          ].join(' ')}
        >
          {options.map((item, i) => {
            const selected = item === value;
            return (
              <Button
                key={item}
                variant="filter"
                size="s"
                role="option"
                aria-selected={selected}
                selected={selected}
                onClick={() => select(item, i)}
              >
                {item}
              </Button>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default DropdownFilter;
